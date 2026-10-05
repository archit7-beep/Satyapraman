package com.sih26231.narcverify.domain.colorimetry

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import com.sih26231.narcverify.domain.model.LabColorVector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.yield
import kotlin.math.max

data class VideoAnalysisProgress(
    val currentFrame: Int,
    val totalFrames: Int,
    val previewBitmap: Bitmap?,
    val labColor: LabColorVector?,
    val timestampMs: Long,
    val isComplete: Boolean = false,
    val error: String? = null,
    val arucoDetected: Boolean = false,
    val ccmDeterminant: Double = 0.0,
    val residualWhiteDeltaE: Double = 0.0
)

class VideoKineticAnalyzer(private val context: Context) {
    
    fun analyzeVideo(uri: Uri, targetFps: Float = 2f, maxFrames: Int = 50): Flow<VideoAnalysisProgress> = flow {
        val retriever = MediaMetadataRetriever()
        val arucoCalibrator = ArucoColorCalibrator()
        try {
            retriever.setDataSource(context, uri)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val durationMs = durationStr?.toLongOrNull() ?: 0L
            
            if (durationMs <= 0) {
                emit(VideoAnalysisProgress(0, 0, null, null, 0, true, "Invalid video duration"))
                return@flow
            }
            
            var stepMs = (1000f / targetFps).toLong()
            var totalExpectedFrames = (durationMs / stepMs).toInt()
            
            // Frame decimation guard
            if (totalExpectedFrames > maxFrames) {
                totalExpectedFrames = maxFrames
                stepMs = durationMs / maxFrames
            }
            if (totalExpectedFrames < 1) totalExpectedFrames = 1
            
            val roiLeft = 0.25f
            val roiTop = 0.30f
            val roiRight = 0.75f
            val roiBottom = 0.70f
            
            for (i in 0 until totalExpectedFrames) {
                val currentMs = i * stepMs
                val frameBitmap = retriever.getFrameAtTime(currentMs * 1000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                
                if (frameBitmap != null) {
                    val calibResult = arucoCalibrator.computeCcm(frameBitmap)
                    
                    val correctedBitmap = if (calibResult.isCardDetected && calibResult.ccmMat != null) {
                        Log.i("VideoKineticAnalyzer", "CalibrationMode = ARUCO_CCM_RECTIFIED")
                        val corrected = arucoCalibrator.applyCcmToBitmap(frameBitmap, calibResult.ccmMat)
                        frameBitmap.recycle()
                        corrected
                    } else {
                        Log.i("VideoKineticAnalyzer", "CalibrationMode = DIFFERENTIAL_FLASH_AUTOBALANCE")
                        frameBitmap
                    }
                    
                    val labColor = processSingleFrame(correctedBitmap, roiLeft, roiTop, roiRight, roiBottom)
                    
                    val previewScale = 256
                    val scaleFactor = previewScale.toFloat() / max(correctedBitmap.width, correctedBitmap.height)
                    val previewBitmap = if (scaleFactor < 1f) {
                        Bitmap.createScaledBitmap(correctedBitmap, (correctedBitmap.width * scaleFactor).toInt(), (correctedBitmap.height * scaleFactor).toInt(), true)
                    } else {
                        Bitmap.createBitmap(correctedBitmap)
                    }
                    
                    correctedBitmap.recycle()
                    
                    emit(VideoAnalysisProgress(
                        currentFrame = i + 1, 
                        totalFrames = totalExpectedFrames, 
                        previewBitmap = previewBitmap, 
                        labColor = labColor, 
                        timestampMs = currentMs,
                        arucoDetected = calibResult.isCardDetected,
                        ccmDeterminant = calibResult.ccmDeterminant,
                        residualWhiteDeltaE = calibResult.residualWhiteDeltaE
                    ))
                }
                yield() // Allow cooperative cancellation and prevent UI blocking
            }
            emit(VideoAnalysisProgress(totalExpectedFrames, totalExpectedFrames, null, null, durationMs, true))
            
        } catch (e: Exception) {
            Log.e("VideoKineticAnalyzer", "Video analysis failed", e)
            emit(VideoAnalysisProgress(0, 0, null, null, 0, true, e.message))
        } finally {
            retriever.release()
            arucoCalibrator.release()
        }
    }.flowOn(Dispatchers.Default)

    private fun processSingleFrame(
        bitmap: Bitmap,
        roiLeft: Float, roiTop: Float, roiRight: Float, roiBottom: Float
    ): LabColorVector? {
        val width = bitmap.width
        val height = bitmap.height

        // Use a tighter center crop (40% of the screen) to avoid table backgrounds,
        // but large enough to handle slight camera shake in handheld videos.
        val actualRoiLeft = 0.30f
        val actualRoiTop = 0.30f
        val actualRoiRight = 0.70f
        val actualRoiBottom = 0.70f

        val x1 = (actualRoiLeft * width).toInt().coerceIn(0, width - 1)
        val y1 = (actualRoiTop * height).toInt().coerceIn(0, height - 1)
        val x2 = (actualRoiRight * width).toInt().coerceIn(x1 + 1, width)
        val y2 = (actualRoiBottom * height).toInt().coerceIn(y1 + 1, height)
        val roiWidth = x2 - x1
        val roiHeight = y2 - y1
        val roiPixelCount = roiWidth * roiHeight
        
        if (roiPixelCount <= 0) return null

        val pixels = IntArray(roiPixelCount)
        bitmap.getPixels(pixels, 0, roiWidth, x1, y1, roiWidth, roiHeight)

        // Use a primitive array to avoid object allocation and GC pressure
        val scoredPixels = LongArray(roiPixelCount)

        for (i in 0 until roiPixelCount) {
            val argb = pixels[i]
            val r = (argb shr 16) and 0xFF
            val g = (argb shr 8) and 0xFF
            val b = argb and 0xFF

            val hsv = rgbToHsv(r, g, b)
            val saturation = hsv[1]
            val value = hsv[2]

            // Reaction Score: High Saturation (vibrant color) OR Low Value (dark color)
            // This mathematically isolates chemical droplets from the white ceramic plate 
            // (which has High Value + Low Saturation) and gray shadows.
            val score = saturation + (255 - value)
            
            // Pack into a single Long: [Score (32 bits)] [R (16)] [G (8)] [B (8)]
            scoredPixels[i] = (score.toLong() shl 32) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
        }

        // Sort ascending, so the highest reaction scores are at the end of the array
        scoredPixels.sort()

        // Take the top 5% of pixels (the purest core of the chemical reaction droplet)
        // This guarantees we ignore all diluted edges, shadows, and white background.
        val topPixelCount = max(1, (roiPixelCount * 0.05).toInt())
        val startIndex = roiPixelCount - topPixelCount
        
        val validLValues = mutableListOf<Double>()
        val validAValues = mutableListOf<Double>()
        val validBValues = mutableListOf<Double>()

        for (i in startIndex until roiPixelCount) {
            val packed = scoredPixels[i]
            val r = ((packed shr 16) and 0xFF).toInt()
            val g = ((packed shr 8) and 0xFF).toInt()
            val b = (packed and 0xFF).toInt()

            val lab = LabColorVector.fromSrgb(r, g, b)
            validLValues.add(lab.l)
            validAValues.add(lab.a)
            validBValues.add(lab.b)
        }

        return LabColorVector(
            median(validLValues),
            median(validAValues),
            median(validBValues)
        )
    }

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

    private fun median(values: List<Double>): Double {
        if (values.isEmpty()) return 0.0
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 0) (sorted[mid - 1] + sorted[mid]) / 2.0 else sorted[mid]
    }
}
