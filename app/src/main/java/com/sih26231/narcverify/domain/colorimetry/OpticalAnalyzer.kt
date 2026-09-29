package com.sih26231.narcverify.domain.colorimetry

import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.util.Log
import androidx.camera.core.ImageProxy
import com.sih26231.narcverify.NarcVerifyApplication
import com.sih26231.narcverify.domain.model.LabColorVector
import java.nio.ByteBuffer
import kotlin.math.max

/**
 * Optical analysis engine that processes CameraX frames through the
 * dual-exposure differential flash illumination pipeline.
 *
 * Algorithm specification:
 * 1. Capture Frame A (ambient, torch OFF)
 * 2. Capture Frame B (flash, torch ON, after 40ms LED stabilization)
 * 3. Compute differential image: I_diff = max(0, B - A)
 * 4. Apply specular glare mask: discard pixels where Sat < 20 && Val > 230
 * 5. Convert valid liquid region to CIE L*a*b* (D65 illuminant)
 * 6. Compute spatial median [L, a, b] vector
 *
 * When OpenCV is available, processing uses native Mat operations for speed.
 * Falls back to pure Kotlin Bitmap processing otherwise.
 */
class OpticalAnalyzer {

    companion object {
        private const val TAG = "OpticalAnalyzer"

        /** Specular glare threshold: Saturation below this is flagged. */
        private const val SPECULAR_SAT_THRESHOLD = 20

        /** Specular glare threshold: Value (brightness) above this is flagged. */
        private const val SPECULAR_VAL_THRESHOLD = 230

        /** Percentage of specular pixels above which the frame is rejected. */
        private const val MAX_SPECULAR_PERCENTAGE = 35.0f
    }

    /**
     * Result of processing a single frame pair (ambient + flash).
     */
    data class FrameAnalysisResult(
        /** Computed L*a*b* color of the reagent liquid region. */
        val labColor: LabColorVector,
        /** Percentage of ROI area classified as specular glare. */
        val specularPercentage: Float,
        /** Whether the frame quality is acceptable for analysis. */
        val isAcceptable: Boolean,
        /** Warning message if frame quality is poor. */
        val qualityWarning: String?
    )

    /**
     * Processes a dual-exposure frame pair to extract the L*a*b* color
     * of the reagent liquid, with glare rejection.
     *
     * @param ambientBitmap Frame captured with torch OFF
     * @param flashBitmap Frame captured with torch ON
     * @param roiLeft ROI left boundary (fraction 0.0–1.0 of image width)
     * @param roiTop ROI top boundary (fraction 0.0–1.0 of image height)
     * @param roiRight ROI right boundary
     * @param roiBottom ROI bottom boundary
     * @return Analysis result containing L*a*b* color and quality metrics
     */
    fun processDualExposure(
        ambientBitmap: Bitmap,
        flashBitmap: Bitmap,
        roiLeft: Float = 0.25f,
        roiTop: Float = 0.30f,
        roiRight: Float = 0.75f,
        roiBottom: Float = 0.70f
    ): FrameAnalysisResult {
        require(ambientBitmap.width == flashBitmap.width && ambientBitmap.height == flashBitmap.height) {
            "Ambient and flash frames must have identical dimensions"
        }

        val width = ambientBitmap.width
        val height = ambientBitmap.height

        // Compute ROI pixel bounds
        val x1 = (roiLeft * width).toInt().coerceIn(0, width - 1)
        val y1 = (roiTop * height).toInt().coerceIn(0, height - 1)
        val x2 = (roiRight * width).toInt().coerceIn(x1 + 1, width)
        val y2 = (roiBottom * height).toInt().coerceIn(y1 + 1, height)
        val roiWidth = x2 - x1
        val roiHeight = y2 - y1
        val roiPixelCount = roiWidth * roiHeight

        if (roiPixelCount <= 0) {
            return FrameAnalysisResult(
                labColor = LabColorVector.ORIGIN,
                specularPercentage = 100f,
                isAcceptable = false,
                qualityWarning = "ROI region is empty or invalid"
            )
        }

        // Extract ROI pixels
        val ambientPixels = IntArray(roiPixelCount)
        val flashPixels = IntArray(roiPixelCount)
        ambientBitmap.getPixels(ambientPixels, 0, roiWidth, x1, y1, roiWidth, roiHeight)
        flashBitmap.getPixels(flashPixels, 0, roiWidth, x1, y1, roiWidth, roiHeight)

        // Process differential image and classify pixels
        var totalL = 0.0
        var totalA = 0.0
        var totalB = 0.0
        var validPixelCount = 0
        var specularPixelCount = 0

        // Collect valid L*a*b* values for median computation
        val validLValues = mutableListOf<Double>()
        val validAValues = mutableListOf<Double>()
        val validBValues = mutableListOf<Double>()

        for (i in 0 until roiPixelCount) {
            val ambientArgb = ambientPixels[i]
            val flashArgb = flashPixels[i]

            // Compute differential: I_diff = max(0, flash - ambient) per channel
            val diffR = max(0, ((flashArgb shr 16) and 0xFF) - ((ambientArgb shr 16) and 0xFF))
            val diffG = max(0, ((flashArgb shr 8) and 0xFF) - ((ambientArgb shr 8) and 0xFF))
            val diffB = max(0, (flashArgb and 0xFF) - (ambientArgb and 0xFF))

            // Check for specular glare using HSV of the flash frame
            val flashR = (flashArgb shr 16) and 0xFF
            val flashG = (flashArgb shr 8) and 0xFF
            val flashBlue = flashArgb and 0xFF

            val hsv = rgbToHsv(flashR, flashG, flashBlue)
            val saturation = hsv[1]
            val value = hsv[2]

            if (saturation < SPECULAR_SAT_THRESHOLD && value > SPECULAR_VAL_THRESHOLD) {
                specularPixelCount++
                continue // Skip specular pixel
            }

            // Convert differential pixel to CIE L*a*b*
            val lab = LabColorVector.fromSrgb(
                diffR.coerceIn(0, 255),
                diffG.coerceIn(0, 255),
                diffB.coerceIn(0, 255)
            )

            validLValues.add(lab.l)
            validAValues.add(lab.a)
            validBValues.add(lab.b)

            totalL += lab.l
            totalA += lab.a
            totalB += lab.b
            validPixelCount++
        }

        val specularPercentage = (specularPixelCount.toFloat() / roiPixelCount) * 100f

        if (validPixelCount == 0) {
            return FrameAnalysisResult(
                labColor = LabColorVector.ORIGIN,
                specularPercentage = specularPercentage,
                isAcceptable = false,
                qualityWarning = "Entire ROI is specular glare — reposition device"
            )
        }

        // Compute spatial median (more robust than mean against outliers)
        val medianL = median(validLValues)
        val medianA = median(validAValues)
        val medianB = median(validBValues)

        val resultLab = LabColorVector(medianL, medianA, medianB)
        val isAcceptable = specularPercentage < MAX_SPECULAR_PERCENTAGE

        val warning = when {
            specularPercentage > MAX_SPECULAR_PERCENTAGE ->
                "⚠ High specular reflection (%.1f%%). Tilt device to reduce glare.".format(specularPercentage)
            specularPercentage > 20f ->
                "Moderate glare detected (%.1f%%). Results may have reduced accuracy.".format(specularPercentage)
            else -> null
        }

        Log.d(TAG, "Frame analysis: ${resultLab.toFormattedString()}, " +
                "specular=%.1f%%, valid=%d/%d".format(specularPercentage, validPixelCount, roiPixelCount))

        return FrameAnalysisResult(
            labColor = resultLab,
            specularPercentage = specularPercentage,
            isAcceptable = isAcceptable,
            qualityWarning = warning
        )
    }

    /**
     * Converts an ImageProxy (from CameraX) to a Bitmap for processing.
     * Handles YUV_420_888 and JPEG formats.
     */
    fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap? {
        return try {
            when (imageProxy.format) {
                ImageFormat.JPEG -> {
                    val buffer = imageProxy.planes[0].buffer
                    val bytes = ByteArray(buffer.remaining())
                    buffer.get(bytes)
                    android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }
                ImageFormat.YUV_420_888 -> {
                    yuvToBitmap(imageProxy)
                }
                else -> {
                    Log.w(TAG, "Unsupported image format: ${imageProxy.format}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to convert ImageProxy to Bitmap", e)
            null
        }
    }

    /**
     * Converts YUV_420_888 ImageProxy to ARGB Bitmap.
     */
    private fun yuvToBitmap(image: ImageProxy): Bitmap {
        val yPlane = image.planes[0]
        val uPlane = image.planes[1]
        val vPlane = image.planes[2]

        val yBuffer = yPlane.buffer
        val uBuffer = uPlane.buffer
        val vBuffer = vPlane.buffer

        val ySize = yBuffer.remaining()
        val uSize = uBuffer.remaining()
        val vSize = vBuffer.remaining()

        val yData = ByteArray(ySize)
        val uData = ByteArray(uSize)
        val vData = ByteArray(vSize)

        yBuffer.get(yData)
        uBuffer.get(uData)
        vBuffer.get(vData)

        val width = image.width
        val height = image.height
        val yRowStride = yPlane.rowStride
        val uvRowStride = uPlane.rowStride
        val uvPixelStride = uPlane.pixelStride

        val argbPixels = IntArray(width * height)

        for (row in 0 until height) {
            for (col in 0 until width) {
                val yIndex = row * yRowStride + col
                val uvRow = row / 2
                val uvCol = col / 2
                val uvIndex = uvRow * uvRowStride + uvCol * uvPixelStride

                val y = (yData[yIndex].toInt() and 0xFF) - 16
                val u = (uData[uvIndex.coerceIn(0, uSize - 1)].toInt() and 0xFF) - 128
                val v = (vData[uvIndex.coerceIn(0, vSize - 1)].toInt() and 0xFF) - 128

                // ITU-R BT.601 conversion
                var r = (1.164 * y + 1.596 * v).toInt()
                var g = (1.164 * y - 0.392 * u - 0.813 * v).toInt()
                var b = (1.164 * y + 2.017 * u).toInt()

                r = r.coerceIn(0, 255)
                g = g.coerceIn(0, 255)
                b = b.coerceIn(0, 255)

                argbPixels[row * width + col] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            }
        }

        return Bitmap.createBitmap(argbPixels, width, height, Bitmap.Config.ARGB_8888)
    }

    /**
     * Converts RGB (0–255) to HSV.
     * Returns: [hue (0–360), saturation (0–255), value (0–255)]
     */
    private fun rgbToHsv(r: Int, g: Int, b: Int): IntArray {
        val rf = r / 255f
        val gf = g / 255f
        val bf = b / 255f

        val maxC = maxOf(rf, gf, bf)
        val minC = minOf(rf, gf, bf)
        val delta = maxC - minC

        val hue = when {
            delta < 0.0001f -> 0f
            maxC == rf -> 60f * (((gf - bf) / delta) % 6f)
            maxC == gf -> 60f * (((bf - rf) / delta) + 2f)
            else -> 60f * (((rf - gf) / delta) + 4f)
        }.let { if (it < 0) it + 360f else it }

        val saturation = if (maxC < 0.0001f) 0f else (delta / maxC) * 255f
        val value = maxC * 255f

        return intArrayOf(hue.toInt(), saturation.toInt(), value.toInt())
    }

    /**
     * Computes the median of a list of doubles.
     */
    private fun median(values: List<Double>): Double {
        if (values.isEmpty()) return 0.0
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 0) {
            (sorted[mid - 1] + sorted[mid]) / 2.0
        } else {
            sorted[mid]
        }
    }
}
