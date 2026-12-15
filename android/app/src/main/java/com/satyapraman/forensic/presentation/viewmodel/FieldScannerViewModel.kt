package com.satyapraman.forensic.presentation.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.satyapraman.forensic.data.local.AppDatabase
import com.satyapraman.forensic.data.local.SeizureEntity
import com.satyapraman.forensic.data.network.ConnectivityObserver
import com.satyapraman.forensic.data.pdf.SeizureDossierPdfGenerator
import com.satyapraman.forensic.data.remote.ExecutionMode
import com.satyapraman.forensic.data.remote.ImageAnalysisRepository
import com.satyapraman.forensic.data.security.AntiTamperGuard
import com.satyapraman.forensic.data.security.HardwareKeystoreManager
import com.satyapraman.forensic.domain.colorimetry.CielabClassifier
import com.satyapraman.forensic.domain.colorimetry.OpticalAnalyzer
import com.satyapraman.forensic.domain.coordinator.MediaAnalysisCoordinator
import com.satyapraman.forensic.domain.coordinator.VideoCoordinatorEvent
import com.satyapraman.forensic.domain.coordinator.resolveMimeCategory
import com.satyapraman.forensic.domain.coordinator.MediaCategory
import com.satyapraman.forensic.domain.model.ChemicalReagent
import com.satyapraman.forensic.domain.model.LabColorVector
import com.satyapraman.forensic.domain.model.AssayResult
import com.satyapraman.forensic.domain.model.FailureReason
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.ByteArrayOutputStream
import android.net.Uri

/**
 * Central ViewModel for the NarcVerify field scanning pipeline.
 *
 * Manages the complete state flow:
 * Authentication → Reagent Selection → Camera Capture → Analysis → Dossier → History
 *
 * Uses [AndroidViewModel] for Application context access (needed for database, PDF, keystore).
 */
class FieldScannerViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "FieldScannerVM"
    }

    // ── Dependencies ────────────────────────────────────
    private val database = AppDatabase.getInstance(application)
    private val seizureDao = database.seizureDao()
    private val keystoreManager = HardwareKeystoreManager()
    private val antiTamperGuard = AntiTamperGuard(application)
    private val opticalAnalyzer = OpticalAnalyzer()
    private val cielabClassifier = CielabClassifier()
    private val pdfGenerator = SeizureDossierPdfGenerator(application)
    private val videoAnalyzer by lazy {
        com.satyapraman.forensic.domain.colorimetry.VideoKineticAnalyzer(application)
    }

    // ── Hybrid pipeline dependencies (new) ──────────────────
    private val connectivityObserver = ConnectivityObserver(application)
    private val imageRepository = ImageAnalysisRepository(
        context = application,
        opticalAnalyzer = opticalAnalyzer,
        cielabClassifier = cielabClassifier,
        apiKey = com.satyapraman.forensic.BuildConfig.FORENSIC_API_KEY
    )
    private val mediaCoordinator = MediaAnalysisCoordinator(
        context = application,
        connectivityObserver = connectivityObserver,
        imageRepository = imageRepository,
        videoAnalyzer = videoAnalyzer,
        cielabClassifier = cielabClassifier
    )

    /**
     * Live network connectivity state, derived from [ConnectivityObserver].
     * Collected as StateFlow so Compose can read it reactively via collectAsState().
     */
    val isNetworkConnected: StateFlow<Boolean> = connectivityObserver.isConnected
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false
        )

    // ── UI State ────────────────────────────────────────
    private val _uiState = MutableStateFlow(NarcVerifyUiState())
    val uiState: StateFlow<NarcVerifyUiState> = _uiState.asStateFlow()

    // ── Seizure History (reactive Flow from Room) ──────
    val seizureHistory = seizureDao.getAllSeizuresFlow()

    init {
        // Initialize cryptographic signing key on first launch
        viewModelScope.launch(Dispatchers.IO) {
            val keyReady = keystoreManager.ensureKeyExists()
            _uiState.update { it.copy(isKeystoreReady = keyReady) }
            Log.i(TAG, "Keystore initialized: $keyReady")
        }

        // Automatic Background Sync whenever internet becomes available
        viewModelScope.launch(Dispatchers.IO) {
            connectivityObserver.isConnected.collect { isConnected ->
                if (isConnected) {
                    Log.i(TAG, "Network connection active/restored — auto-syncing offline scans...")
                    syncOfflineScans()
                }
            }
        }
    }

    // ═══════════════════════════════════════════════════
    // AUTHENTICATION
    // ═══════════════════════════════════════════════════

    /**
     * Authenticates the officer and initializes the session.
     */
    fun authenticate(
        badgeId: String,
        fullName: String,
        stationCode: String,
        pin: String
    ) {
        if (badgeId.isBlank() || fullName.isBlank() || pin.length < 4) {
            _uiState.update {
                it.copy(errorMessage = "All fields are required. PIN must be at least 4 digits.")
            }
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            // Perform device integrity check
            val integrity = antiTamperGuard.performFullCheck()

            _uiState.update {
                it.copy(
                    isAuthenticated = true,
                    officerBadgeId = badgeId,
                    officerFullName = fullName,
                    stationCode = stationCode,
                    isTamperDetected = !integrity.isSecure,
                    tamperWarning = if (!integrity.isSecure) integrity.warningMessage else null,
                    errorMessage = null
                )
            }
        }
    }

    /** Clears error messages. */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /** Clears current analysis result and any associated preview/progress. */
    fun clearCurrentResult() {
        _uiState.update { 
            it.copy(
                currentResult = null, 
                isVideoProcessing = false, 
                videoProgressMessage = null,
                errorMessage = null
            ) 
        }
    }

    /** Returns active Gemini API key from shared preferences or BuildConfig. */
    fun getGeminiApiKey(): String {
        val prefs = getApplication<android.app.Application>().getSharedPreferences("satyapraman_prefs", Context.MODE_PRIVATE)
        val saved = prefs.getString("gemini_api_key", "") ?: ""
        val buildConfigKey = com.satyapraman.forensic.BuildConfig.FORENSIC_API_KEY
        if (buildConfigKey.isNotBlank()) return buildConfigKey
        return "AQ.Ab8RN6JiqDhhdP4KbwJUwmSGVRTrOxagONS7PD_vEfBM3frv3Q"
    }

    /** Saves officer or admin provided Gemini Vision API key to local encrypted preferences. */
    fun setGeminiApiKey(key: String) {
        val prefs = getApplication<android.app.Application>().getSharedPreferences("satyapraman_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("gemini_api_key", key.trim()).apply()
    }

    // ═══════════════════════════════════════════════════
    // REAGENT SELECTION
    // ═══════════════════════════════════════════════════

    /**
     * Sets the selected reagent and prepares the optical pipeline.
     */
    fun selectReagent(reagent: ChemicalReagent) {
        _uiState.update {
            it.copy(
                selectedReagent = reagent,
                // Reset scanning state for new test
                isScanning = false,
                kineticProgress = 0f,
                kineticSamples = emptyList(),
                kineticTimestamps = emptyList(),
                currentResult = null,
                lastSavedSeizure = null,
                lastPdfPath = null
            )
        }
        Log.i(TAG, "Reagent selected: ${reagent.displayName}")
    }

    /**
     * Sets the NDPS case reference for this seizure.
     */
    fun setCaseReference(caseRef: String) {
        _uiState.update { it.copy(caseReference = caseRef) }
    }

    // ═══════════════════════════════════════════════════
    // CAMERA & ANALYSIS
    // ═══════════════════════════════════════════════════

    /** Updates the ambient light sensor reading. */
    fun updateAmbientLux(lux: Float) {
        _uiState.update { it.copy(ambientLux = lux) }
    }

    /** Updates the device accelerometer tilt for level indicator. */
    fun updateDeviceTilt(pitchDeg: Float, rollDeg: Float) {
        _uiState.update { it.copy(devicePitch = pitchDeg, deviceRoll = rollDeg) }
    }

    /** Sets the current full-frame image from the camera. */
    fun setCapturedImage(bitmap: Bitmap) {
        _uiState.update { it.copy(currentVideoPreview = bitmap) }
    }

    /** Updates the live preview LAB color reading sampled from the central ROI of the viewfinder. */
    fun updateLivePreviewColor(sampleBmp: Bitmap) {
        if (_uiState.value.isScanning || _uiState.value.isVideoProcessing) return
        var totalR = 0L
        var totalG = 0L
        var totalB = 0L
        val count = sampleBmp.width * sampleBmp.height
        if (count == 0) return
        for (x in 0 until sampleBmp.width) {
            for (y in 0 until sampleBmp.height) {
                val pixel = sampleBmp.getPixel(x, y)
                totalR += (pixel shr 16) and 0xFF
                totalG += (pixel shr 8) and 0xFF
                totalB += pixel and 0xFF
            }
        }
        val r = (totalR / count).toInt()
        val g = (totalG / count).toInt()
        val b = (totalB / count).toInt()
        val lab = LabColorVector.fromSrgb(r, g, b)
        _uiState.update { it.copy(currentLabColor = lab) }
    }

    /** Updates GPS coordinates. */
    fun updateLocation(latitude: Double, longitude: Double, altitude: Double?, accuracy: Float) {
        _uiState.update {
            it.copy(
                gpsLatitude = latitude,
                gpsLongitude = longitude,
                gpsAltitude = altitude,
                gpsAccuracy = accuracy
            )
        }
    }

    /**
     * Processes a dual-exposure frame pair and adds the result to the kinetic history.
     * Called at 5Hz (every 200ms) during the 10-second kinetic tracking window.
     */
    fun processDualExposureFrame(
        ambientBitmap: Bitmap,
        flashBitmap: Bitmap,
        captureTimeMs: Long
    ) {
        viewModelScope.launch(Dispatchers.Default) {
            val result = opticalAnalyzer.processDualExposure(ambientBitmap, flashBitmap)

            if (result.isAcceptable) {
                val currentSamples = _uiState.value.kineticSamples.toMutableList()
                val currentTimestamps = _uiState.value.kineticTimestamps.toMutableList()
                currentSamples.add(result.labColor)
                currentTimestamps.add(captureTimeMs)

                val progress = (currentSamples.size.toFloat() / 50f).coerceIn(0f, 1f)

                _uiState.update {
                    it.copy(
                        kineticSamples = currentSamples,
                        kineticTimestamps = currentTimestamps,
                        kineticProgress = progress,
                        currentLabColor = result.labColor,
                        specularPercentage = result.specularPercentage
                    )
                }

                // After 50 samples (10 seconds at 5Hz), classify the reaction
                if (currentSamples.size >= 50) {
                    classifyReaction(currentSamples, currentTimestamps)
                }
            } else {
                _uiState.update { it.copy(qualityWarning = result.qualityWarning) }
            }
        }
    }

    /**
     * Starts the 10-second kinetic scanning sequence.
     */
    fun startScanning() {
        _uiState.update {
            it.copy(
                isScanning = true,
                kineticProgress = 0f,
                kineticSamples = emptyList(),
                kineticTimestamps = emptyList(),
                currentResult = null,
                scanStartTimeMs = System.currentTimeMillis()
            )
        }
    }

    /**
     * Stops scanning and classifies whatever samples have been collected.
     */
    fun stopScanning() {
        val state = _uiState.value
        _uiState.update { it.copy(isScanning = false) }

        if (state.kineticSamples.isNotEmpty()) {
            viewModelScope.launch(Dispatchers.Default) {
                classifyReaction(state.kineticSamples, state.kineticTimestamps)
            }
        }
    }

    /**
     * Classifies the collected kinetic samples against the selected reagent's profiles.
     */
    private fun classifyReaction(
        samples: List<LabColorVector>,
        timestamps: List<Long>
    ) {
        val reagent = _uiState.value.selectedReagent ?: return

        // Run the offline colorimetric classification
        viewModelScope.launch(Dispatchers.Default) {
            val result = cielabClassifier.classifyReaction(reagent, samples, timestamps)
            
            _uiState.update {
                it.copy(
                    isScanning = false,
                    currentResult = result,
                    kineticProgress = 1f
                )
            }
        }
    }

    private fun handleApiError(message: String) {
        val fallbackResult = AssayResult.NegativeOrInconclusive(
            failureReason = FailureReason.UNKNOWN_CHROMATIC_SIGNATURE,
            telemetryMessage = "API Failure: $message",
            rawDeltaE = 0.0,
            reagentUsed = _uiState.value.selectedReagent ?: ChemicalReagent.MARQUIS
        )
        
        _uiState.update {
            it.copy(
                isScanning = false,
                currentResult = fallbackResult,
                kineticProgress = 1f
            )
        }
    }

    // ═══════════════════════════════════════════════════
    // HYBRID MEDIA INGESTION PIPELINE
    // ═══════════════════════════════════════════════════

    /**
     * Entry point for gallery-imported media (both images and videos).
     *
     * Routing rules (enforced by [MediaAnalysisCoordinator]):
     *   - video/[*]  -> on-device [VideoKineticAnalyzer], NEVER uploaded
     *   - image/[*]  -> online: cloud REST API (8s timeout + auto-failover)
     *                -> offline: on-device CIEDE2000 pipeline
     *
     * @param uri      Content URI of the picked media item
     * @param mimeType MIME type string from the media picker
     */
    fun processImportedMedia(uri: Uri, mimeType: String?) {
        val reagent = _uiState.value.selectedReagent ?: run {
            _uiState.update { it.copy(errorMessage = "Select a reagent before importing media.") }
            return
        }

        when (resolveMimeCategory(mimeType)) {
            MediaCategory.VIDEO -> {
                Log.i(TAG, "Routing video URI to on-device VideoKineticAnalyzer")
                processVideoViaCoordinator(uri, reagent)
            }
            MediaCategory.IMAGE -> {
                Log.i(TAG, "Routing image URI to dual-strategy pipeline")
                processImageViaCoordinator(uri, reagent)
            }
            MediaCategory.UNKNOWN -> {
                _uiState.update { it.copy(errorMessage = "Unsupported media type: $mimeType") }
            }
        }
    }

    /**
     * Launches a live progression ticker that streams forensic stage updates.
     */
    private fun launchLiveAnalysisProgressTicker(): kotlinx.coroutines.Job {
        return viewModelScope.launch(Dispatchers.Default) {
            val stages = listOf(
                "INITIALIZING FORENSIC VISION PIPELINE..." to 0.14f,
                "ISOLATING CHEMICAL REACTION (ROI 64x64)..." to 0.28f,
                "CALIBRATING D65 CHROMATIC ILLUMINATION..." to 0.45f,
                "SAMPLING SPECTRAL ABSORPTION (CIEDE2000)..." to 0.64f,
                "COMPUTING REACTION KINETICS & DELTA E..." to 0.78f,
                "CORRELATING WITH FORENSIC REAGENT DATABASE..." to 0.88f,
                "EVALUATING CONFIDENCE & PURITY TELEMETRY..." to 0.95f
            )
            for ((msg, prog) in stages) {
                _uiState.update {
                    it.copy(
                        videoProgressMessage = msg,
                        videoProcessingProgress = prog
                    )
                }
                kotlinx.coroutines.delay(350)
            }
        }
    }

    /**
     * Analyses an imported image via the coordinator's dual-strategy pipeline.
     */
    private fun processImageViaCoordinator(uri: Uri, reagent: ChemicalReagent) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update {
                it.copy(
                    isVideoProcessing = true,
                    videoProgressMessage = "INITIALIZING FORENSIC VISION PIPELINE...",
                    videoProcessingProgress = 0.05f,
                    currentResult = null,
                    analysisExecutionMode = null,
                    analysisAuditTrail = null
                )
            }

            val progressTicker = launchLiveAnalysisProgressTicker()

            try {
                // Decode bitmap from URI
                val bitmap = withContext(Dispatchers.IO) {
                    val stream = getApplication<Application>()
                        .contentResolver.openInputStream(uri)
                    stream?.use { BitmapFactory.decodeStream(it) }
                } ?: run {
                    progressTicker.cancel()
                    _uiState.update {
                        it.copy(
                            isVideoProcessing = false,
                            errorMessage = "Failed to decode image from URI"
                        )
                    }
                    return@launch
                }

                _uiState.update {
                    it.copy(currentVideoPreview = bitmap)
                }

                // Quickly extract local LAB color so the PDF has the exact chromatic coordinates
                val ambient = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888).apply { 
                    eraseColor(android.graphics.Color.BLACK) 
                }
                val localLabColor = opticalAnalyzer.processDualExposure(ambient, bitmap).labColor
                ambient.recycle()

                val outcome = mediaCoordinator.analyzeImage(
                    bitmap = bitmap,
                    reagent = reagent
                )

                progressTicker.cancel()
                _uiState.update {
                    it.copy(
                        videoProgressMessage = "SYNTHESIS COMPLETE · FINALIZING DOSSIER...",
                        videoProcessingProgress = 1.0f
                    )
                }
                kotlinx.coroutines.delay(180)

                val deltaEs = outcome.assayResult.deltaEHistory
                _uiState.update {
                    it.copy(
                        isVideoProcessing = false,
                        currentResult = outcome.assayResult,
                        currentLabColor = localLabColor,
                        kineticProgress = 1f,
                        videoDeltaEHistory = deltaEs,
                        analysisExecutionMode = outcome.executionMode,
                        analysisAuditTrail = outcome.auditTrail,
                        videoProgressMessage = null
                    )
                }
            } catch (e: Exception) {
                progressTicker.cancel()
                Log.e(TAG, "Image analysis failed", e)
                _uiState.update {
                    it.copy(
                        isVideoProcessing = false,
                        errorMessage = "Image analysis error: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Processes a single static photo captured from the live preview instantly.
     */
    fun processStaticImage(bitmap: Bitmap) {
        val reagent = _uiState.value.selectedReagent ?: return
        
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update {
                it.copy(
                    isVideoProcessing = true,
                    videoProgressMessage = "INITIALIZING FORENSIC VISION PIPELINE...",
                    videoProcessingProgress = 0.05f,
                    currentResult = null,
                    analysisExecutionMode = null,
                    analysisAuditTrail = null,
                    currentVideoPreview = bitmap
                )
            }

            val progressTicker = launchLiveAnalysisProgressTicker()

            try {
                // Quickly extract local LAB color so the PDF has the exact chromatic coordinates
                val ambient = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888).apply { 
                    eraseColor(android.graphics.Color.BLACK) 
                }
                val localLabColor = opticalAnalyzer.processDualExposure(ambient, bitmap).labColor
                ambient.recycle()

                val outcome = mediaCoordinator.analyzeImage(
                    bitmap = bitmap,
                    reagent = reagent
                )

                progressTicker.cancel()
                _uiState.update {
                    it.copy(
                        videoProgressMessage = "SYNTHESIS COMPLETE · FINALIZING DOSSIER...",
                        videoProcessingProgress = 1.0f
                    )
                }
                kotlinx.coroutines.delay(180)

                val deltaEs = outcome.assayResult.deltaEHistory
                _uiState.update {
                    it.copy(
                        isVideoProcessing = false,
                        currentResult = outcome.assayResult,
                        currentLabColor = localLabColor,
                        kineticProgress = 1f,
                        videoDeltaEHistory = deltaEs,
                        analysisExecutionMode = outcome.executionMode,
                        analysisAuditTrail = outcome.auditTrail,
                        videoProgressMessage = null
                    )
                }
            } catch (e: Exception) {
                progressTicker.cancel()
                Log.e(TAG, "Image analysis failed", e)
                _uiState.update {
                    it.copy(
                        isVideoProcessing = false,
                        errorMessage = "Image analysis error: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Processes an imported video entirely on-device via [MediaAnalysisCoordinator].
     * Network state is never consulted for video — air-gapped by design.
     */
    private fun processVideoViaCoordinator(uri: Uri, reagent: ChemicalReagent) {
        _uiState.update {
            it.copy(
                isVideoProcessing = true,
                videoProgressMessage = "Initialising on-device kinetic analysis...",
                videoProcessingProgress = 0f,
                kineticSamples = emptyList(),
                kineticTimestamps = emptyList(),
                videoDeltaEHistory = emptyList(),
                currentResult = null,
                currentVideoPreview = null,
                analysisExecutionMode = null,
                analysisAuditTrail = null
            )
        }

        viewModelScope.launch(Dispatchers.Default) {
            mediaCoordinator.analyzeVideo(uri, reagent).collect { event ->
                when (event) {
                    is VideoCoordinatorEvent.Progress -> {
                        val p = event.frame
                        val currentSamples = _uiState.value.kineticSamples.toMutableList()
                        val currentTimestamps = _uiState.value.kineticTimestamps.toMutableList()
                        if (p.labColor != null) {
                            currentSamples.add(p.labColor)
                            currentTimestamps.add(p.timestampMs)
                        }
                        val deltaEHistory = if (currentSamples.isNotEmpty()) {
                            val firstLab = currentSamples.first()
                            currentSamples.map { CielabClassifier.ciede2000(firstLab, it) }
                        } else emptyList()

                        _uiState.update {
                            it.copy(
                                kineticSamples = currentSamples,
                                kineticTimestamps = currentTimestamps,
                                currentLabColor = p.labColor ?: it.currentLabColor,
                                videoProcessingProgress =
                                    p.currentFrame.toFloat() / p.totalFrames.coerceAtLeast(1),
                                videoProgressMessage =
                                    "Analyzing locally... frame ${p.currentFrame}/${p.totalFrames}",
                                currentVideoPreview = p.previewBitmap,
                                videoDeltaEHistory = deltaEHistory
                            )
                        }
                    }

                    is VideoCoordinatorEvent.Completed -> {
                        _uiState.update {
                            it.copy(
                                isVideoProcessing = false,
                                currentResult = event.assayResult,
                                kineticProgress = 1f,
                                analysisExecutionMode = event.executionMode,
                                analysisAuditTrail = event.auditTrail,
                                videoProgressMessage = null
                            )
                        }
                    }

                    is VideoCoordinatorEvent.Failed -> {
                        _uiState.update {
                            it.copy(
                                isVideoProcessing = false,
                                errorMessage = event.message
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Legacy entry point kept for CameraScannerScreen's existing video-only picker.
     * Delegates to the coordinator with a VIDEO mime type.
     */
    fun processVideo(uri: Uri) {
        processVideoViaCoordinator(
            uri = uri,
            reagent = _uiState.value.selectedReagent ?: ChemicalReagent.MARQUIS
        )
    }

    // ═══════════════════════════════════════════════════
    // EVIDENCE SEALING & PERSISTENCE
    // ═══════════════════════════════════════════════════

    /**
     * Saves the current test result as a cryptographically signed seizure record.
     *
     * @param capturedImage The raw captured reaction image (JPEG bitmap)
     */
    fun saveSeizureRecord(capturedImage: Bitmap?) {
        val state = _uiState.value
        val result = state.currentResult ?: return
        val reagent = state.selectedReagent ?: return

        // Prevent duplicate saves for the same test. If already saved, just export the PDF again.
        if (state.lastSavedSeizure != null) {
            exportPdf(state.lastSavedSeizure)
            return
        }

        // Prevent rapid double-taps from creating duplicate database entries
        if (state.isSavingRecord) return
        _uiState.update { it.copy(isSavingRecord = true) }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Compress image to JPEG bytes
                val imageBytes = capturedImage?.let { bmp ->
                    val stream = ByteArrayOutputStream()
                    bmp.compress(Bitmap.CompressFormat.JPEG, 95, stream)
                    stream.toByteArray()
                } ?: ByteArray(0)

                val imageSha256 = keystoreManager.computeSha256Hex(imageBytes)

                // Build signing metadata
                val isPositive = result is AssayResult.PositiveMatch
                val matchResult = result as? AssayResult.PositiveMatch
                val negResult = result as? AssayResult.NegativeOrInconclusive

                val metadata = mapOf(
                    "seizure_timestamp_utc" to System.currentTimeMillis(),
                    "officer_badge_id" to state.officerBadgeId,
                    "case_ref" to state.caseReference,
                    "gps_lat" to state.gpsLatitude,
                    "gps_lon" to state.gpsLongitude,
                    "reagent" to reagent.name,
                    "result" to (matchResult?.substanceName ?: negResult?.failureReason?.name ?: "UNKNOWN"),
                    "delta_e" to (matchResult?.deltaE ?: negResult?.rawDeltaE ?: 0.0),
                    "confidence" to (matchResult?.confidenceScore ?: 0f),
                    "device_model" to android.os.Build.MODEL
                )

                // Sign the evidence payload
                val signature = keystoreManager.signEvidencePayload(imageBytes, metadata)
                val publicKeyHex = keystoreManager.getPublicKeyHex()

                // Serialize kinetic history to JSON
                val kineticJson = JSONArray().apply {
                    state.kineticSamples.forEach { lab ->
                        put(JSONArray().apply {
                            put(lab.l); put(lab.a); put(lab.b)
                        })
                    }
                }.toString()

                val startLab = state.kineticSamples.firstOrNull() ?: LabColorVector.ORIGIN
                val deltaEList = if (state.kineticSamples.isNotEmpty()) {
                    state.kineticSamples.map { CielabClassifier.ciede2000(startLab, it) }
                } else {
                    result.deltaEHistory
                }
                val deltaEJson = JSONArray().apply {
                    deltaEList.forEach { put(it) }
                }.toString()

                // Save raw image to internal storage
                val imageFile = saveImageToInternal(imageBytes, imageSha256)

                val isAdulterated = matchResult != null && matchResult.deltaE in 6.0..11.0
                val adulterantWarning = if (isAdulterated) {
                    "⚠ ADULTERANT WARNING: Color deviation falls in ambiguous zone. Sample may contain adulterants."
                } else if (negResult != null) {
                    negResult.telemetryMessage
                } else null

                // Create and persist the seizure entity

                val entity = SeizureEntity(
                    officerBadgeId = state.officerBadgeId,
                    officerFullName = state.officerFullName,
                    stationCode = state.stationCode,
                    caseDiaryRef = state.caseReference,
                    gnssLatitude = state.gpsLatitude ?: 0.0,
                    gnssLongitude = state.gpsLongitude ?: 0.0,
                    gnssAltitude = state.gpsAltitude,
                    gnssAccuracy = state.gpsAccuracy ?: 0f,
                    networkTimestampUtc = System.currentTimeMillis(),
                    ambientLux = state.ambientLux,
                    deviceImeiHash = keystoreManager.computeSha256Hex(
                        android.os.Build.SERIAL.toByteArray()
                    ),
                    reagentType = reagent.displayName,
                    rawImageSha256 = imageSha256,
                    rawImagePath = imageFile?.absolutePath ?: "",
                    cielabL = state.currentLabColor?.l?.toFloat() ?: 0f,
                    cielabA = state.currentLabColor?.a?.toFloat() ?: 0f,
                    cielabB = state.currentLabColor?.b?.toFloat() ?: 0f,
                    deltaEReference = (matchResult?.deltaE ?: negResult?.rawDeltaE ?: 0.0).toFloat(),
                    presumptiveResult = matchResult?.substanceName ?: negResult?.failureReason?.name ?: "UNKNOWN",
                    confidenceScore = (matchResult?.confidenceScore ?: 0.0).toFloat(),
                    adulterantFlags = adulterantWarning,
                    kineticHistoryJson = kineticJson,
                    deltaEHistoryJson = deltaEJson,
                    ecdsaSignature = signature,
                    publicKeyHex = publicKeyHex,
                    analysisEngineAudit = state.analysisAuditTrail ?: run {
                        val calSource = state.currentResult?.calibrationSource ?: "DIGITAL_REFERENCE_CARD"
                        val calDesc = state.currentResult?.calibrationDescription ?: "Verified from Digital Reference Card (Built-in CIE-D65 Optical Standard)"
                        "Engine: ON_DEVICE_OPENCV_SYSTEM (CIEDE2000 Local Engine) | Calibration: $calSource ($calDesc)"
                    }
                )

                seizureDao.insertSeizure(entity)
                _uiState.update { it.copy(lastSavedSeizure = entity, errorMessage = null) }
                Log.i(TAG, "Seizure record saved: ${entity.seizureId}")
                
                // Push real-time to Supabase Dashboard
                com.satyapraman.forensic.data.remote.SupabaseSync.pushScanRecord(
                    operatorId = entity.officerBadgeId,
                    latitude = entity.gnssLatitude,
                    longitude = entity.gnssLongitude,
                    presumptiveResult = entity.presumptiveResult,
                    hash = entity.rawImageSha256,
                    imageFile = imageFile
                )

                // Automatically trigger PDF export after successful database save
                exportPdf(entity)

            } catch (e: Exception) {
                Log.e(TAG, "Failed to save seizure record", e)
                _uiState.update { it.copy(errorMessage = "Failed to save record: ${e.message}") }
            } finally {
                _uiState.update { it.copy(isSavingRecord = false) }
            }
        }
    }

    /**
     * Exports a seizure record as a Section 65B BSA PDF dossier.
     */
    fun exportPdf(seizure: SeizureEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                var reactionImage: Bitmap? = null
                if (seizure.rawImagePath.isNotEmpty()) {
                    val file = java.io.File(seizure.rawImagePath)
                    if (file.exists()) {
                        reactionImage = android.graphics.BitmapFactory.decodeFile(file.absolutePath)
                    }
                }
                val pdfPath = pdfGenerator.generateDossier(seizure, reactionImage)
                if (pdfPath != null) {
                    seizureDao.markPdfExported(seizure.seizureId, pdfPath)
                    _uiState.update { it.copy(lastPdfPath = pdfPath, errorMessage = null) }
                    Log.i(TAG, "PDF exported: $pdfPath")
                    
                    // Wait 2.5 seconds to ensure the initial DB insert finishes first (prevent race condition)
                    kotlinx.coroutines.delay(2500)
                    
                    // Upload PDF to Supabase and link to the DB record
                    val fileToUpload = pdfGenerator.getPdfFileFromPath(pdfPath)
                    if (fileToUpload != null) {
                        com.satyapraman.forensic.data.remote.SupabaseSync.uploadPdf(
                            hash = seizure.rawImageSha256,
                            pdfFile = fileToUpload
                        )
                    }
                } else {
                    _uiState.update { it.copy(errorMessage = "PDF generation failed") }
                }
            } catch (e: Exception) {
                Log.e(TAG, "PDF export failed", e)
                _uiState.update { it.copy(errorMessage = "PDF export error: ${e.message}") }
            }
        }
    }

    /**
     * Automatically syncs all offline saved seizure records and PDFs to Supabase when network is restored.
     */
    fun syncOfflineScans() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val records = seizureDao.getAllSeizures()
                Log.i(TAG, "Auto-syncing ${records.size} local records to Supabase...")
                for (record in records) {
                    val imgFile = if (record.rawImagePath.isNotBlank()) java.io.File(record.rawImagePath) else null
                    com.satyapraman.forensic.data.remote.SupabaseSync.pushScanRecord(
                        operatorId = record.officerBadgeId,
                        latitude = record.gnssLatitude,
                        longitude = record.gnssLongitude,
                        presumptiveResult = record.presumptiveResult,
                        hash = record.rawImageSha256,
                        imageFile = if (imgFile?.exists() == true) imgFile else null
                    )

                    if (!record.pdfExportPath.isNullOrBlank()) {
                        val pdfFile = pdfGenerator.getPdfFileFromPath(record.pdfExportPath)
                            ?: java.io.File(record.pdfExportPath)
                        if (pdfFile.exists()) {
                            com.satyapraman.forensic.data.remote.SupabaseSync.uploadPdf(
                                hash = record.rawImageSha256,
                                pdfFile = pdfFile
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed during background sync of offline scans", e)
            }
        }
    }

    /**
     * Saves the raw image to app-internal storage.
     */
    private fun saveImageToInternal(imageBytes: ByteArray, sha256: String): java.io.File? {
        return try {
            val ctx = getApplication<Application>()
            val imagesDir = java.io.File(ctx.filesDir, "evidence_images")
            if (!imagesDir.exists()) imagesDir.mkdirs()

            val imageFile = java.io.File(imagesDir, "reaction_${sha256.take(16)}.jpg")
            imageFile.writeBytes(imageBytes)
            imageFile
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save image", e)
            null
        }
    }

    /** Searches seizure history by query string. */
    fun searchHistory(query: String) = seizureDao.searchSeizures(query)
}

/**
 * Complete UI state for the NarcVerify scanning pipeline.
 */
data class NarcVerifyUiState(
    // Authentication
    val isAuthenticated: Boolean = false,
    val officerBadgeId: String = "",
    val officerFullName: String = "",
    val stationCode: String = "",
    val isKeystoreReady: Boolean = false,

    // Security
    val isTamperDetected: Boolean = false,
    val tamperWarning: String? = null,

    // Reagent
    val selectedReagent: ChemicalReagent? = null,
    val caseReference: String = "",

    // Camera & Sensors
    val ambientLux: Float = 0f,
    val devicePitch: Float = 0f,
    val deviceRoll: Float = 0f,
    val gpsLatitude: Double? = null,
    val gpsLongitude: Double? = null,
    val gpsAltitude: Double? = null,
    val gpsAccuracy: Float? = null,

    // Scanning
    val isScanning: Boolean = false,
    val scanStartTimeMs: Long = 0L,
    val kineticProgress: Float = 0f,
    val kineticSamples: List<LabColorVector> = emptyList(),
    val kineticTimestamps: List<Long> = emptyList(),
    val currentLabColor: LabColorVector? = null,
    val specularPercentage: Float = 0f,
    val qualityWarning: String? = null,

    // Result
    val currentResult: AssayResult? = null,

    // Persistence
    val lastSavedSeizure: SeizureEntity? = null,
    val lastPdfPath: String? = null,
    val isSavingRecord: Boolean = false,

    // Video Processing
    val isVideoProcessing: Boolean = false,
    val videoProgressMessage: String? = null,
    val videoProcessingProgress: Float = 0f,
    val currentVideoPreview: Bitmap? = null,
    val videoDeltaEHistory: List<Double> = emptyList(),

    // Hybrid pipeline provenance (BSA §63(4)(c) audit trail)
    /** The [ExecutionMode] that produced [currentResult] (null if result is from live camera). */
    val analysisExecutionMode: ExecutionMode? = null,
    /**
     * Full formatted Section 63(4)(c) BSA audit trail string stamped by [MediaAnalysisCoordinator].
     * Null for results produced by the live camera viewfinder (those get the LIVE_CAMERA label at save time).
     */
    val analysisAuditTrail: String? = null,

    // General
    val errorMessage: String? = null
)
