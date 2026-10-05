package com.sih26231.narcverify.data.remote

import android.util.Log
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.IOException

object SupabaseSync {
    
    // REPLACE THESE WITH YOUR ACTUAL SUPABASE URL AND KEY IF NEEDED
    private const val SUPABASE_URL = "https://volvrrexpalnnkhtmgmp.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZvbHZycmV4cGFsbm5raHRtZ21wIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTA5MjM3NzMsImV4cCI6MjEwNjQ5OTc3M30.L26gkd2QODLaU6hBPfzJrS3htc2yl-D7a1XyNH8iKWE"
    private const val TAG = "SupabaseSync"
    
    private val client = OkHttpClient()

    /**
     * Uploads the scan to Supabase.
     */
    fun pushScanRecord(
        operatorId: String,
        latitude: Double,
        longitude: Double,
        presumptiveResult: String,
        hash: String,
        imageFile: File?
    ) {
        if (imageFile != null && imageFile.exists()) {
            val fileName = "${System.currentTimeMillis()}_${imageFile.name}"
            val storageUrl = "$SUPABASE_URL/storage/v1/object/evidence_images/$fileName"
            
            val imageBody = imageFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val storageRequest = Request.Builder()
                .url(storageUrl)
                .post(imageBody)
                .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                .addHeader("apikey", SUPABASE_KEY)
                .build()

            client.newCall(storageRequest).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    Log.e(TAG, "Storage upload failed", e)
                    // Still insert the record even if image fails
                    insertDatabaseRecord(operatorId, latitude, longitude, presumptiveResult, hash, "")
                }

                override fun onResponse(call: Call, response: Response) {
                    val publicImageUrl = if (response.isSuccessful) {
                        "$SUPABASE_URL/storage/v1/object/public/evidence_images/$fileName"
                    } else ""
                    insertDatabaseRecord(operatorId, latitude, longitude, presumptiveResult, hash, publicImageUrl)
                }
            })
        } else {
            insertDatabaseRecord(operatorId, latitude, longitude, presumptiveResult, hash, "")
        }
    }

    private fun insertDatabaseRecord(
        operatorId: String,
        latitude: Double,
        longitude: Double,
        presumptiveResult: String,
        hash: String,
        imageUrl: String
    ) {
        val dbUrl = "$SUPABASE_URL/rest/v1/scans"
        
        val json = JSONObject().apply {
            put("operator_id", operatorId)
            put("latitude", latitude)
            put("longitude", longitude)
            put("presumptive_result", presumptiveResult)
            put("cryptographic_hash", hash)
            put("image_url", imageUrl.takeIf { it.isNotEmpty() } ?: JSONObject.NULL)
        }

        val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        
        val request = Request.Builder()
            .url(dbUrl)
            .post(body)
            .addHeader("Authorization", "Bearer $SUPABASE_KEY")
            .addHeader("apikey", SUPABASE_KEY)
            .addHeader("Content-Type", "application/json")
            .addHeader("Prefer", "return=minimal")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "DB insert failed", e)
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    Log.e(TAG, "DB insert failed: ${response.code} - ${response.body?.string()}")
                } else {
                    Log.i(TAG, "Successfully synced record to Supabase!")
                }
            }
        })
    }

    /**
     * Uploads the generated PDF dossier to Supabase and links it to the existing scan record.
     */
    fun uploadPdf(hash: String, pdfFile: File) {
        if (!pdfFile.exists()) return
        
        val fileName = "${System.currentTimeMillis()}_${pdfFile.name}"
        val storageUrl = "$SUPABASE_URL/storage/v1/object/evidence_pdfs/$fileName"
        
        val pdfBody = pdfFile.asRequestBody("application/pdf".toMediaTypeOrNull())
        val storageRequest = Request.Builder()
            .url(storageUrl)
            .post(pdfBody)
            .addHeader("Authorization", "Bearer $SUPABASE_KEY")
            .addHeader("apikey", SUPABASE_KEY)
            .build()

        client.newCall(storageRequest).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "PDF upload failed", e)
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val publicPdfUrl = "$SUPABASE_URL/storage/v1/object/public/evidence_pdfs/$fileName"
                    linkPdfToRecord(hash, publicPdfUrl)
                } else {
                    Log.e(TAG, "PDF upload failed: ${response.code}")
                }
            }
        })
    }

    private fun linkPdfToRecord(hash: String, pdfUrl: String) {
        // We use the cryptographic hash to find the correct row to update
        val dbUrl = "$SUPABASE_URL/rest/v1/scans?cryptographic_hash=eq.$hash"
        
        val json = JSONObject().apply {
            put("pdf_url", pdfUrl)
        }

        val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        
        val request = Request.Builder()
            .url(dbUrl)
            .patch(body)
            .addHeader("Authorization", "Bearer $SUPABASE_KEY")
            .addHeader("apikey", SUPABASE_KEY)
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "Failed to link PDF to record", e)
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    Log.i(TAG, "Successfully linked PDF to Supabase record!")
                } else {
                    Log.e(TAG, "Failed to link PDF to record: ${response.code}")
                }
            }
        })
    }
}
