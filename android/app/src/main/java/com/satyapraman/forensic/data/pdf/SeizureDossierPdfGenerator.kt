package com.satyapraman.forensic.data.pdf

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.util.Log
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.satyapraman.forensic.R
import com.satyapraman.forensic.data.local.SeizureEntity
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class SeizureDossierPdfGenerator(private val context: Context) {

    companion object {
        private const val TAG = "PDFGenerator"
        private const val PAGE_WIDTH = 595
        private const val PAGE_HEIGHT = 842
    }

    private val titlePaint11 = Paint().apply {
        color = Color.BLACK
        textSize = 11f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val titlePaint10 = Paint().apply {
        color = Color.BLACK
        textSize = 10f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val titlePaint8_5 = Paint().apply {
        color = Color.BLACK
        textSize = 8.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val monoPaint7_5 = Paint().apply {
        color = Color.DKGRAY
        textSize = 7.5f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val monoPaint7_5Left = Paint(monoPaint7_5).apply {
        textAlign = Paint.Align.LEFT
    }
    
    private val monoPaint6Center = Paint(monoPaint7_5).apply {
        textSize = 6f
        textAlign = Paint.Align.CENTER
    }
    
    private val monoPaintLeft = Paint().apply {
        color = Color.DKGRAY
        textSize = 7.5f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        textAlign = Paint.Align.LEFT
        isAntiAlias = true
    }
    
    private val monoPaintRight = Paint().apply {
        color = Color.DKGRAY
        textSize = 7.5f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        textAlign = Paint.Align.RIGHT
        isAntiAlias = true
    }

    private val cautionBoxPaint = Paint().apply {
        color = Color.parseColor("#FEF2F2")
        style = Paint.Style.FILL
    }
    
    private val cautionStrokePaint = Paint().apply {
        color = Color.parseColor("#F87171")
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }
    
    private val cautionTextPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#991B1B")
        textSize = 7.5f
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    
    private val cautionValuePaint = Paint().apply {
        color = android.graphics.Color.parseColor("#991B1B")
        textSize = 8f
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        textAlign = Paint.Align.LEFT
        isAntiAlias = true
    }
    
    private val headerBoxPaint = Paint().apply {
        color = Color.BLACK
        textSize = 8.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.LEFT
        isAntiAlias = true
    }

    private val headerBoxPaintCenter = Paint(headerBoxPaint).apply {
        textAlign = Paint.Align.CENTER
    }

    private val labelPaint = Paint().apply {
        color = Color.DKGRAY
        textSize = 8f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        isAntiAlias = true
    }

    private val valuePaint = Paint().apply {
        color = Color.BLACK
        textSize = 8f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    
    private val monoValuePaint = Paint().apply {
        color = Color.BLACK
        textSize = 8f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        isAntiAlias = true
    }
    
    private val bold9Paint = Paint().apply {
        color = Color.BLACK
        textSize = 9f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    private val borderPaint = Paint().apply {
        color = Color.BLACK
        strokeWidth = 1f
        style = Paint.Style.STROKE
    }

    private val dividerPaint = Paint().apply {
        color = Color.BLACK
        strokeWidth = 1f
        style = Paint.Style.STROKE
    }

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss 'UTC'", Locale.ENGLISH).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun generateDossier(
        seizure: SeizureEntity,
        reactionImage: Bitmap? = null
    ): String? {
        return try {
            val pdfDocument = PdfDocument()

            // SINGLE A4 PAGE
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            drawPage(page.canvas, seizure, reactionImage)
            pdfDocument.finishPage(page)

            val outputPath = writePdfToDownloads(pdfDocument, seizure.seizureId)
            pdfDocument.close()

            Log.i(TAG, "PDF dossier generated at: $outputPath")
            return outputPath

        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate PDF dossier", e)
            null
        }
    }

    private fun drawPage(canvas: Canvas, seizure: SeizureEntity, reactionImage: Bitmap?) {
        // 1. Bilateral Institutional Header (y = 26 to 74)
        val ncbLogo = BitmapFactory.decodeResource(context.resources, R.drawable.ic_ncb_emblem)
        val satyapramanLogo = BitmapFactory.decodeResource(context.resources, R.drawable.ic_satyapraman_logo)
        
        val ncbRect = RectF(32f, 28f, 32f + 38f, 28f + 38f)
        val satRect = RectF(525f, 28f, 525f + 38f, 28f + 38f)
        
        canvas.drawBitmap(ncbLogo, null, ncbRect, null)
        canvas.drawBitmap(satyapramanLogo, null, satRect, null)
        
        val centerX = 297f
        canvas.drawText("GOVERNMENT OF INDIA — MINISTRY OF HOME AFFAIRS", centerX, 36f, titlePaint11)
        canvas.drawText("NARCOTICS CONTROL BUREAU (NCB)", centerX, 48f, titlePaint10)
        canvas.drawText("CERTIFICATE UNDER SECTION 63(4)(c), BHARATIYA SAKSHYA ADHINIYAM, 2023", centerX, 59f, titlePaint8_5)
        canvas.drawText("[ELECTRONIC EVIDENCE SEIZURE MEMO GENERATED VIA SATYAPRAMAN v1.0]", centerX, 70f, monoPaint7_5)
        
        // Divider: 1pt rule across x = 28 to 567 at y = 76
        canvas.drawLine(28f, 76f, 567f, 76f, dividerPaint)
        
        // 2. Statutory Caution Banner (y = 82 to 108, height = 26pt)
        val cautionRect = RectF(28f, 82f, 567f, 108f)
        canvas.drawRect(cautionRect, cautionBoxPaint)
        canvas.drawRect(cautionRect, cautionStrokePaint)
        canvas.drawText(
            "⚠ STATUTORY NOTICE: Presumptive field screening only.",
            centerX, 93f, cautionTextPaint
        )
        canvas.drawText(
            "Confirmatory forensic laboratory GC-MS analysis is mandatory for conviction under the NDPS Act, 1985.",
            centerX, 103f, cautionTextPaint
        )
        
        // 3. Row 1: Dual Audit Parameter Boxes (y = 114 to 210, height = 96pt)
        // Left Box (x = 28 to 290)
        val box1 = RectF(28f, 114f, 290f, 210f)
        canvas.drawRect(box1, borderPaint)
        
        var leftY = 128f
        canvas.drawText("CASE & OFFICER DETAILS", 36f, leftY, headerBoxPaint)
        leftY += 16f
        
        val lblX1 = 36f
        val valX1 = 108f
        
        canvas.drawText("UUID:", lblX1, leftY, labelPaint)
        val truncUuid = "UUID: ${seizure.seizureId.take(20)}..."
        canvas.drawText(truncUuid, valX1, leftY, monoValuePaint)
        leftY += 14f
        
        canvas.drawText("Officer Badge:", lblX1, leftY, labelPaint)
        canvas.drawText(seizure.officerBadgeId, valX1, leftY, valuePaint)
        leftY += 14f
        
        canvas.drawText("Station Code:", lblX1, leftY, labelPaint)
        canvas.drawText(seizure.stationCode, valX1, leftY, valuePaint)
        leftY += 14f
        
        canvas.drawText("Diary Ref:", lblX1, leftY, labelPaint)
        canvas.drawText(seizure.caseDiaryRef, valX1, leftY, valuePaint)
        
        // Right Box (x = 305 to 567)
        val box2 = RectF(305f, 114f, 567f, 210f)
        canvas.drawRect(box2, borderPaint)
        
        var rightY = 128f
        canvas.drawText("GEOLOCATION & SENSOR TELEMETRY", 313f, rightY, headerBoxPaint)
        rightY += 16f
        
        val lblX2 = 313f
        val valX2 = 385f
        
        canvas.drawText("GNSS Fix:", lblX2, rightY, labelPaint)
        canvas.drawText("%.6f° N, %.6f° E".format(seizure.gnssLatitude, seizure.gnssLongitude), valX2, rightY, monoValuePaint)
        rightY += 14f
        
        canvas.drawText("Accuracy:", lblX2, rightY, labelPaint)
        canvas.drawText("±%.1f m".format(seizure.gnssAccuracy), valX2, rightY, monoValuePaint)
        rightY += 14f
        
        canvas.drawText("Timestamp:", lblX2, rightY, labelPaint)
        canvas.drawText(dateFormatter.format(Date(seizure.networkTimestampUtc)), valX2, rightY, monoValuePaint)
        rightY += 14f
        
        canvas.drawText("Ambient Lux:", lblX2, rightY, labelPaint)
        val luxStr = seizure.ambientLux?.let { "%.0f Lux [DIFFERENTIAL FLASH]".format(it) } ?: "N/A [DIFFERENTIAL FLASH]"
        canvas.drawText(luxStr, valX2, rightY, monoValuePaint)
        
        // 4. Row 2: Optical Analysis & Visual Evidence (y = 218 to 382, height = 164pt)
        val box3 = RectF(28f, 218f, 567f, 382f)
        canvas.drawRect(box3, borderPaint)
        
        canvas.drawText("OPTICAL ANALYSIS & VISUAL EVIDENCE", 36f, 234f, headerBoxPaint)
        
        // Left Evidence Frame (x = 40 to 185)
        // Left Evidence Frame (x = 40 to 185)
        val imgSize = 85f
        if (reactionImage != null) {
            val srcWidth = reactionImage.width
            val srcHeight = reactionImage.height
            val minDim = Math.min(srcWidth, srcHeight)
            val cropX = (srcWidth - minDim) / 2
            val cropY = (srcHeight - minDim) / 2
            
            val srcRect = android.graphics.Rect(cropX, cropY, cropX + minDim, cropY + minDim)
            val dstRect = android.graphics.RectF(40f, 242f, 40f + imgSize, 242f + imgSize)
            
            canvas.drawBitmap(reactionImage, srcRect, dstRect, null)
        } else {
            val placeholderBg = Paint().apply { color = android.graphics.Color.rgb(240, 240, 240); style = Paint.Style.FILL }
            canvas.drawRect(40f, 242f, 40f + imgSize, 242f + imgSize, placeholderBg)
            
            // Draw placeholder text
            val placeholderText = Paint(labelPaint).apply { textAlign = Paint.Align.CENTER }
            canvas.drawText("IMAGE REF", 40f + (imgSize / 2), 242f + (imgSize / 2) - 5f, placeholderText)
            canvas.drawText("PLACEHOLDER", 40f + (imgSize / 2), 242f + (imgSize / 2) + 7f, placeholderText)
        }
        canvas.drawRect(40f, 242f, 40f + imgSize, 242f + imgSize, borderPaint)
        canvas.drawText("Calibrated Liquid Core ROI", 40f, 242f + imgSize + 12f, labelPaint)
        
        // Reference Standard Color Swatch
        val refPaint = Paint().apply { color = android.graphics.Color.rgb(180, 180, 180); style = Paint.Style.FILL }
        canvas.drawRect(40f + imgSize + 10f, 242f, 40f + imgSize + 10f + 20f, 242f + 85f, refPaint)
        canvas.drawRect(40f + imgSize + 10f, 242f, 40f + imgSize + 10f + 20f, 242f + 85f, borderPaint)
        
        // Right Findings Table (x = 200 to 555)
        val tableX = 200f
        var tableY = 252f
        
        canvas.drawText("Reagent Used:", tableX, tableY, labelPaint)
        canvas.drawText(seizure.reagentType, tableX + 115f, tableY, monoValuePaint)
        tableY += 18f
        
        canvas.drawText("Presumptive Result:", tableX, tableY, labelPaint)
        canvas.drawText(seizure.presumptiveResult, tableX + 115f, tableY, bold9Paint)
        tableY += 18f
        
        canvas.drawText("Confidence Score:", tableX, tableY, labelPaint)
        canvas.drawText("%.1f%% (CIEDE2000 ΔE = %.2f)".format(seizure.confidenceScore * 100, seizure.deltaEReference), tableX + 115f, tableY, monoValuePaint)
        tableY += 18f
        
        canvas.drawText("CIE L*a*b* (D65):", tableX, tableY, labelPaint)
        canvas.drawText("L* = %.2f, a* = %.2f, b* = %.2f".format(seizure.cielabL, seizure.cielabA, seizure.cielabB), tableX + 115f, tableY, monoValuePaint)
        tableY += 18f
        
        if (!seizure.adulterantFlags.isNullOrBlank()) {
            canvas.drawText("ADULTERANT CHECK:", tableX, tableY, labelPaint)
            canvas.drawText(seizure.adulterantFlags.take(45), tableX + 115f, tableY, cautionValuePaint)
        } else {
            canvas.drawText("ADULTERANT CHECK:", tableX, tableY, labelPaint)
            canvas.drawText("CLEAN PROFILE / NO ADULTERANTS DETECTED", tableX + 115f, tableY, monoValuePaint)
        }
        tableY += 18f
        
        val isArucoCard = seizure.analysisEngineAudit.contains("PHYSICAL_ARUCO_CARD", ignoreCase = true)
        val calStandardLabel = if (isArucoCard) "IN-FRAME ARUCO CARD (NORMALIZED)" else "DIGITAL REFERENCE CARD (CIE-D65)"
        canvas.drawText("Calibration Target:", tableX, tableY, labelPaint)
        canvas.drawText(calStandardLabel, tableX + 115f, tableY, if (isArucoCard) bold9Paint else monoValuePaint)
        
        // 5. Row 3: Declaration & Cryptographic Evidence Seal (y = 390 to 575, height = 185pt)
        val box4 = RectF(28f, 390f, 350f, 575f)
        canvas.drawRect(box4, borderPaint)
        
        var b4y = 405f
        canvas.drawText("STATUTORY DECLARATION UNDER SEC 63(4) BSA", 36f, b4y, headerBoxPaint)
        b4y += 18f
        val declarationText = listOf(
            "I, ${seizure.officerFullName}, holding Badge ID ${seizure.officerBadgeId},",
            "hereby declare that this electronic record was produced by",
            "the Satyapraman application operating on a device under my",
            "lawful control at the time of the field seizure.",
            "",
            "The cryptographic signature attached herein was generated using",
            "a hardware-bound private key (Android StrongBox) verifying",
            "the integrity of the geospatial and temporal metadata."
        )
        for (line in declarationText) {
            canvas.drawText(line, 36f, b4y, monoValuePaint)
            b4y += 11f
        }
        
        canvas.drawLine(36f, 552f, 200f, 552f, borderPaint)
        canvas.drawText("Signature of Custodian Officer: ___________________", 36f, 565f, labelPaint)
        
        // Right Box (x = 365 to 567)
        val box5 = RectF(365f, 390f, 567f, 575f)
        canvas.drawRect(box5, borderPaint)
        
        var b5y = 405f
        canvas.drawText("CRYPTOGRAPHIC EVIDENCE SEAL", 365f + box5.width() / 2f, b5y, headerBoxPaintCenter)
        b5y += 15f
        
        val qrPayload = JSONObject().apply {
            put("sid", seizure.seizureId)
            put("hash", seizure.rawImageSha256)
            put("sig", seizure.ecdsaSignature.take(80))
            put("provider", "Android StrongBox / TEE ECDSA-P256")
        }.toString()
        
        val qrBitmap = generateQrCode(qrPayload, 85)
        if (qrBitmap != null) {
            val qrX = 365f + (box5.width() - 85f) / 2f
            canvas.drawBitmap(qrBitmap, qrX, b5y, null)
            b5y += 85f + 12f
        }
        
        canvas.drawText("Offline Verifiable by Judicial Magistrate", 365f + box5.width() / 2f, b5y, monoPaint6Center)
        b5y += 15f
        canvas.drawText("HASH: ${seizure.rawImageSha256.take(32)}", 365f + box5.width() / 2f, b5y, monoPaint6Center)
        b5y += 10f
        canvas.drawText(seizure.rawImageSha256.drop(32).take(32), 365f + box5.width() / 2f, b5y, monoPaint6Center)
        b5y += 15f
        canvas.drawText("KEY: StrongBox ECDSA-P256", 365f + box5.width() / 2f, b5y, monoPaint6Center)
        
        // 6. Row 4: Optical Calibration Standard & Evidentiary Engine Provenance (y = 585 to 800)
        val box6 = RectF(28f, 585f, 567f, 800f)
        canvas.drawRect(box6, borderPaint)
        
        var b6y = 598f
        canvas.drawText("OPTICAL CALIBRATION STANDARD & EVIDENTIARY ENGINE PROVENANCE", 36f, b6y, headerBoxPaint)
        b6y += 15f
        
        val statusTitle = if (isArucoCard) {
            "CALIBRATION SOURCE: IN-FRAME PHYSICAL ARUCO REFERENCE CARD"
        } else {
            "CALIBRATION SOURCE: VERIFIED FROM DIGITAL REFERENCE CARD (CIE-D65 OPTICAL STANDARD)"
        }
        canvas.drawText(statusTitle, 36f, b6y, bold9Paint)
        b6y += 13f
        
        val calExplanation = if (isArucoCard) {
            listOf(
                "Optical Verification Method: Physical ArUco Fiducial Normalization.",
                "In-frame physical calibration marker detected. Chromatic adaptation applied directly",
                "against reference white and color patches present in the captured image.",
                "Result matched strictly from normalized image colorimetry, uninfluenced by external lighting."
            )
        } else {
            listOf(
                "Optical Verification Method: Built-in Digital Reference Standard.",
                "No physical ArUco calibration card detected in captured image frame.",
                "Presumptive test verified against certified CIE-D65 daylight standard digital reference.",
                "Chromatic coordinates (L*a*b*) computed and evaluated against standard drug kinetic profiles."
            )
        }
        for (line in calExplanation) {
            canvas.drawText(line, 36f, b6y, monoValuePaint)
            b6y += 11f
        }
        
        b6y += 4f
        canvas.drawText("BSA SEC 63(4)(c) AUDIT LOG:", 36f, b6y, labelPaint)
        b6y += 10f
        
        val chunks = seizure.analysisEngineAudit.chunked(80)
        for (chunk in chunks.take(4)) {
            canvas.drawText(chunk, 36f, b6y, monoPaint7_5Left)
            b6y += 10f
        }
        
        // 7. Page Footer (y = 816)
        canvas.drawText("Narcotics Control Bureau • Satyapraman Evidence System v1.0", 28f, 816f, monoPaintLeft)
        canvas.drawText("Form-A [Sec 63(4)(c) BSA] • Page 1 of 1", 567f, 816f, monoPaintRight)
    }

    private fun generateQrCode(payload: String, size: Int): Bitmap? {
        return try {
            val hints = mapOf(
                EncodeHintType.MARGIN to 1,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val bitMatrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, size, size, hints)
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
            for (x in 0 until size) {
                for (yy in 0 until size) {
                    bitmap.setPixel(x, yy, if (bitMatrix[x, yy]) Color.BLACK else Color.WHITE)
                }
            }
            bitmap
        } catch (e: Exception) {
            Log.e(TAG, "QR code generation failed", e)
            null
        }
    }

    private fun writePdfToDownloads(pdfDocument: PdfDocument, seizureId: String): String? {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "Satyapraman_BSA_Cert_${seizureId.take(8)}_${timestamp}.pdf"

        val resolver = context.contentResolver
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val contentValues = android.content.ContentValues().apply {
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS + "/Satyapraman")
            }
            val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { os ->
                    pdfDocument.writeTo(os)
                }
                showDownloadNotification(fileName, uri)
                return uri.toString()
            }
        } else {
            val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
            val appDir = File(downloadsDir, "Satyapraman")
            if (!appDir.exists()) appDir.mkdirs()
            
            val file = File(appDir, fileName)
            FileOutputStream(file).use { os ->
                pdfDocument.writeTo(os)
            }
            
            val handler = android.os.Handler(android.os.Looper.getMainLooper())
            handler.post {
                android.widget.Toast.makeText(context, "Saved to Downloads/Satyapraman", android.widget.Toast.LENGTH_LONG).show()
            }
            return file.absolutePath
        }
        return null
    }

    private fun showDownloadNotification(fileName: String, uri: Uri) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "satyapraman_downloads"
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "BSA Certificates", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.stat_sys_download_done) 
            .setContentTitle("BSA Certificate Generated")
            .setContentText(fileName)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED || android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) {
            notificationManager.notify(fileName.hashCode(), notification)
        } else {
            val handler = android.os.Handler(android.os.Looper.getMainLooper())
            handler.post {
                android.widget.Toast.makeText(context, "Saved to Downloads/Satyapraman", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    /**
     * Helper to get a real java.io.File from a content:// URI or absolute path.
     * Needed for OkHttp uploading.
     */
    fun getPdfFileFromPath(path: String): File? {
        try {
            if (path.startsWith("content://")) {
                val uri = android.net.Uri.parse(path)
                val tempFile = File(context.cacheDir, "upload_temp_${System.currentTimeMillis()}.pdf")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                return tempFile
            }
            return File(path)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to resolve PDF file", e)
            return null
        }
    }
}
