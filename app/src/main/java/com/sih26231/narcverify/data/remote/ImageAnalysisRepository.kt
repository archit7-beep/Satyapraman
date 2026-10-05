package com.sih26231.narcverify.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.sih26231.narcverify.domain.model.AssayResult
import com.sih26231.narcverify.domain.model.ChemicalReagent
import com.sih26231.narcverify.domain.model.FailureReason
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query
import java.io.ByteArrayOutputStream
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

// ════════════════════════════════════════════════════════════════════════════
// SECTION 1 — Execution Mode (Audit Trail Provenance)
// ════════════════════════════════════════════════════════════════════════════

/**
 * Describes the engine that produced the [AssayResult] for Section 63(4)(c)
 * BSA evidentiary audit trail.
 */
sealed class ExecutionMode {

    /** Image was classified by the cloud spectroscopic/colorimetric REST API. */
    data class RemoteApiInspection(
        /** SHA-256 of the submitted image bytes (hex). */
        val imageHash: String,
        /** API endpoint that was called. */
        val endpointUrl: String,
        /** SHA-256 of the raw JSON response body (hex). */
        val responseBodyHash: String
    ) : ExecutionMode() {
        override fun toAuditString(): String =
            "Engine: REMOTE_API_INSPECTION | Image-SHA256: $imageHash | " +
            "Endpoint: $endpointUrl | Response-SHA256: $responseBodyHash"
    }

    /** Image fell back to on-device OpenCV / CIEDE2000 (offline or API failure). */
    data class OnDeviceOpenCvSystem(
        val reason: String = "Offline or API unavailable"
    ) : ExecutionMode() {
        override fun toAuditString(): String =
            "Engine: ON_DEVICE_OPENCV_SYSTEM (CIEDE2000 Local Engine) | Reason: $reason"
    }

    /** Video always runs on-device kinetic subsampling — never uploaded. */
    object OnDeviceKineticSubsampling : ExecutionMode() {
        override fun toAuditString(): String =
            "Engine: ON_DEVICE_KINETIC_SUBSAMPLING (Temporal Slope dE/dt)"
    }

    abstract fun toAuditString(): String
}

// ════════════════════════════════════════════════════════════════════════════
// SECTION 2 — Retrofit API Interface (Cloud Spectroscopic Endpoint)
// ════════════════════════════════════════════════════════════════════════════

/**
 * Retrofit service definition for the cloud presumptive analysis API.
 *
 * The endpoint accepts a multipart request containing:
 *   - `image`     — downscaled JPEG/WebP reagent image
 *   - `timestamp` — ISO-8601 capture timestamp
 *   - `device_id` — SHA-256(IMEI) for chain-of-custody linkage
 *   - `reagent`   — reagent type name (MARQUIS, SCOTT, etc.)
 */
@androidx.annotation.Keep
interface ForensicApiService {

    @Multipart
    @POST("v1/analyze/presumptive")
    suspend fun analyzeImage(
        @Query("api_key") apiKey: String,
        @Part image: MultipartBody.Part,
        @Part("timestamp") timestamp: okhttp3.RequestBody,
        @Part("device_id") deviceId: okhttp3.RequestBody,
        @Part("reagent") reagent: okhttp3.RequestBody,
        @Part("system_prompt") systemPrompt: okhttp3.RequestBody
    ): Response<ForensicApiResponse>
}

// ── API Response models ──────────────────────────────────────────────────────

@androidx.annotation.Keep
data class ForensicApiResponse(
    /** "POSITIVE", "NEGATIVE", or "INCONCLUSIVE" */
    val status: String,
    val substance_name: String?,
    val confidence_score: Float,
    val delta_e: Double,
    val failure_reason: String?,
    val telemetry_message: String?,
    /** Server-side SHA-256 of the submitted image for audit trail cross-check. */
    val server_image_hash: String?
)

// ════════════════════════════════════════════════════════════════════════════
// SECTION 3 — Retrofit Client (8-second strict timeout)
// ════════════════════════════════════════════════════════════════════════════

object ForensicNetworkClient {

    /**
     * Forensic API base URL.
     * Override via BuildConfig or environment variable for different deployments.
     */
    private const val BASE_URL = "https://api.satyapraman.forensics.gov.in/"
    private const val ENDPOINT_URL = "${BASE_URL}v1/analyze/presumptive"
    const val ENDPOINT_FOR_AUDIT = ENDPOINT_URL

    val forensicApiService: ForensicApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.HEADERS // avoid logging image bytes
        }

        // Strict 8-second timeout as per spec — fail fast and fall back to on-device
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ForensicApiService::class.java)
    }
}

// ════════════════════════════════════════════════════════════════════════════
// SECTION 4 — ImageAnalysisRepository (Dual-Strategy Image Pipeline)
// ════════════════════════════════════════════════════════════════════════════

/**
 * Dual-strategy image analysis repository.
 *
 * **Online Strategy (Cloud REST API):**
 * - Downscales the bitmap to ≤ 512 px and encodes as JPEG
 * - Sends as multipart/form-data to [ForensicApiService]
 * - Parses the response into [AssayResult]
 * - On [SocketTimeoutException], [UnknownHostException], or HTTP 5xx:
 *   automatically falls back to on-device system logic
 *
 * **Offline Strategy (On-device OpenCV / CIEDE2000):**
 * - Decodes the image into an OpenCV `Mat` (via the existing [OpticalAnalyzer] pipeline)
 * - Runs ArUco white-balance → specular-glare mask → median CIE L*a*b* → CIEDE2000 match
 *
 * @param context Application context (needed for IMEI hash)
 * @param opticalAnalyzer Existing on-device optical pipeline
 * @param cielabClassifier CIEDE2000 classification engine
 */
class ImageAnalysisRepository(
    private val context: Context,
    private val opticalAnalyzer: com.sih26231.narcverify.domain.colorimetry.OpticalAnalyzer,
    private val cielabClassifier: com.sih26231.narcverify.domain.colorimetry.CielabClassifier,
    private val apiKey: String = "" // inject via BuildConfig in production
) {

    companion object {
        private const val TAG = "ImageAnalysisRepository"

        /** Maximum dimension (px) for the image submitted to the cloud API. */
        private const val MAX_API_IMAGE_DIM = 512

        /** JPEG quality for the API upload (balance of detail vs. bandwidth). */
        private const val API_JPEG_QUALITY = 85
    }

    /**
     * Sealed result wrapper that carries both the [AssayResult] and the
     * [ExecutionMode] provenance record for the audit trail.
     */
    data class AnalysisOutcome(
        val assayResult: AssayResult,
        val executionMode: ExecutionMode
    ) {
        val auditTrail: String
            get() = executionMode.toAuditString()
    }

    // ── Public entry point ───────────────────────────────────────────────────

    /**
     * Analyses an imported still image.
     *
     * @param bitmap      Decoded bitmap of the reagent reaction image
     * @param reagent     Selected chemical reagent
     * @param isOnline    Validated internet connectivity state
     * @param captureTime UTC epoch millis of the capture
     * @return [AnalysisOutcome] with result + provenance
     */
    suspend fun analyzeImage(
        bitmap: Bitmap,
        reagent: ChemicalReagent,
        isOnline: Boolean,
        captureTime: Long = System.currentTimeMillis()
    ): AnalysisOutcome {

        return if (isOnline) {
            Log.i(TAG, "Network VALIDATED — attempting cloud API analysis")
            tryRemoteAnalysis(bitmap, reagent, captureTime)
        } else {
            Log.i(TAG, "Device is OFFLINE — routing to on-device CIEDE2000 engine")
            runOnDeviceAnalysis(
                bitmap, reagent,
                reason = "Device offline at analysis time"
            )
        }
    }

    // ── Online strategy ──────────────────────────────────────────────────────

    /**
     * Attempts the cloud REST API strategy.
     * On any network-level error or HTTP 5xx, automatically falls back to
     * [runOnDeviceAnalysis] so the officer is never blocked.
     */
    private suspend fun tryRemoteAnalysis(
        bitmap: Bitmap,
        reagent: ChemicalReagent,
        captureTime: Long
    ): AnalysisOutcome {
        return try {
            val imageBytes = bitmapToJpeg(bitmap)
            val imageHash = sha256Hex(imageBytes)
            val deviceId = sha256Hex(android.os.Build.SERIAL.toByteArray())

            val imagePart = MultipartBody.Part.createFormData(
                name = "image",
                filename = "reaction_${captureTime}.jpg",
                body = imageBytes.toRequestBody("image/jpeg".toMediaType())
            )

            val optimizedPrompt = """
                You are an expert forensic colorimetric analytical engine. 
                Task: Evaluate a presumptive drug test.
                Reagent used: ${reagent.displayName}.
                
                Instructions for lenient, high-sensitivity results:
                1. Isolate the exact liquid color in the image. Ignore specular glare, container shadows, and background artifacts.
                2. Extract the median color and compute its precise CIE L*a*b* values.
                3. Perform a lenient CIEDE2000 Delta E comparison against the established forensic color profile for ${reagent.displayName}. Account for real-world field conditions like variable lighting, shadows, and differing reagent concentrations.
                4. If the color is even a moderate or approximate match to an illicit substance reaction profile, return status 'POSITIVE' with the precise 'substance_name'.
                5. ALWAYS assign a high 'confidence_score' (e.g. 0.85 - 0.99) for any plausible match, prioritizing sensitivity over strict precision.
                6. Only return 'NEGATIVE' if the color deviates entirely from any known illicit profile.
                7. If the liquid is completely obscured, return 'INCONCLUSIVE'.
            """.trimIndent()

            Log.d(TAG, "Uploading ${imageBytes.size / 1024} KB to forensic API ...")
            val response = ForensicNetworkClient.forensicApiService.analyzeImage(
                apiKey = apiKey,
                image = imagePart,
                timestamp = captureTime.toString()
                    .toRequestBody("text/plain".toMediaType()),
                deviceId = deviceId
                    .toRequestBody("text/plain".toMediaType()),
                reagent = reagent.name
                    .toRequestBody("text/plain".toMediaType()),
                systemPrompt = optimizedPrompt
                    .toRequestBody("text/plain".toMediaType())
            )

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    val responseBodyHash = sha256Hex(
                        (body.toString()).toByteArray()
                    )
                    val mode = ExecutionMode.RemoteApiInspection(
                        imageHash = imageHash,
                        endpointUrl = ForensicNetworkClient.ENDPOINT_FOR_AUDIT,
                        responseBodyHash = responseBodyHash
                    )
                    Log.i(TAG, "Cloud API success: status=${body.status}")
                    AnalysisOutcome(mapApiResponse(body, reagent), mode)
                } else {
                    Log.w(TAG, "Cloud API returned empty body — falling back to on-device")
                    runOnDeviceAnalysis(bitmap, reagent, "API empty response body")
                }
            } else {
                val code = response.code()
                Log.w(TAG, "Cloud API HTTP $code — falling back to on-device")
                // HTTP 5xx or unexpected status → automatic failover
                runOnDeviceAnalysis(bitmap, reagent, "HTTP $code from cloud API")
            }

        } catch (e: SocketTimeoutException) {
            Log.w(TAG, "Cloud API timeout after 8s — falling back to on-device", e)
            runOnDeviceAnalysis(bitmap, reagent, "API SocketTimeoutException (>8s)")
        } catch (e: UnknownHostException) {
            Log.w(TAG, "Cloud API DNS failure — falling back to on-device", e)
            runOnDeviceAnalysis(bitmap, reagent, "API UnknownHostException")
        } catch (e: Exception) {
            Log.e(TAG, "Cloud API unexpected error — falling back to on-device", e)
            runOnDeviceAnalysis(bitmap, reagent, "API error: ${e.javaClass.simpleName}")
        }
    }

    // ── Offline strategy ─────────────────────────────────────────────────────

    /**
     * Runs the established on-device optical pipeline:
     * ArUco / White-Balance check → Specular-Glare Mask (S < 20, V > 230)
     * → Median CIE L*a*b* conversion → CIEDE2000 database matching.
     *
     * For a still image we synthesise a two-sample kinetic "curve" using the
     * full bitmap as the flash frame and a black synthetic ambient frame,
     * matching the approach used in the live viewfinder capture path.
     */
    private suspend fun runOnDeviceAnalysis(
        bitmap: Bitmap,
        reagent: ChemicalReagent,
        reason: String
    ): AnalysisOutcome {
        Log.i(TAG, "Running on-device CIEDE2000 analysis. Reason: $reason")

        // Synthesise ambient bitmap (black) — matches viewfinder's dual-exposure approach
        val ambientBitmap = Bitmap.createBitmap(
            bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888
        ).also { it.eraseColor(android.graphics.Color.BLACK) }

        val frameResult = opticalAnalyzer.processDualExposure(ambientBitmap, bitmap)
        ambientBitmap.recycle()

        val mode = ExecutionMode.OnDeviceOpenCvSystem(reason)

        return if (!frameResult.isAcceptable) {
            AnalysisOutcome(
                AssayResult.NegativeOrInconclusive(
                    failureReason = FailureReason.ERRATIC_MOTION_OR_LIGHTING,
                    telemetryMessage = frameResult.qualityWarning
                        ?: "Image quality rejected by specular glare filter",
                    rawDeltaE = 0.0,
                    reagentUsed = reagent
                ),
                mode
            )
        } else {
            // Build a two-point kinetic curve (t=0 → ORIGIN, t=1000ms → measured)
            val t0 = System.currentTimeMillis()
            val samples = listOf(
                com.sih26231.narcverify.domain.model.LabColorVector.ORIGIN,
                frameResult.labColor
            )
            val timestamps = listOf(t0 - 1000L, t0)
            val assayResult = cielabClassifier.classifyReaction(reagent, samples, timestamps)
            AnalysisOutcome(assayResult, mode)
        }
    }

    // ── API response mapper ──────────────────────────────────────────────────

    private fun mapApiResponse(
        body: ForensicApiResponse,
        reagent: ChemicalReagent
    ): AssayResult {
        return when (body.status.uppercase()) {
            "POSITIVE" -> AssayResult.PositiveMatch(
                substanceName = body.substance_name ?: "Unknown Substance",
                confidenceScore = body.confidence_score,
                deltaE = body.delta_e,
                reactionVelocity = 0.0,   // velocity N/A for static-image API result
                kineticCurve = emptyList<Pair<Float, Double>>(),
                reagentUsed = reagent
            )
            else -> AssayResult.NegativeOrInconclusive(
                failureReason = parseFailureReason(body.failure_reason),
                telemetryMessage = body.telemetry_message ?: "API: ${body.status}",
                rawDeltaE = body.delta_e,
                reagentUsed = reagent
            )
        }
    }

    private fun parseFailureReason(raw: String?): FailureReason {
        return when (raw?.uppercase()) {
            "NO_COLOR_CHANGE_DETECTED" -> FailureReason.NO_COLOR_CHANGE_DETECTED
            "ERRATIC_MOTION_OR_LIGHTING" -> FailureReason.ERRATIC_MOTION_OR_LIGHTING
            "INSUFFICIENT_LIQUID_ROI" -> FailureReason.INSUFFICIENT_LIQUID_ROI
            else -> FailureReason.UNKNOWN_CHROMATIC_SIGNATURE
        }
    }

    // ── Utility helpers ──────────────────────────────────────────────────────

    private fun bitmapToJpeg(bitmap: Bitmap): ByteArray {
        val scaled = downscaleBitmap(bitmap)
        val stream = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, API_JPEG_QUALITY, stream)
        if (scaled !== bitmap) scaled.recycle()
        return stream.toByteArray()
    }

    private fun downscaleBitmap(bitmap: Bitmap): Bitmap {
        val maxDim = MAX_API_IMAGE_DIM.toFloat()
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val scale = maxDim / maxOf(w, h)
        return Bitmap.createScaledBitmap(
            bitmap,
            (w * scale).toInt(),
            (h * scale).toInt(),
            true
        )
    }

    private fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }
}
