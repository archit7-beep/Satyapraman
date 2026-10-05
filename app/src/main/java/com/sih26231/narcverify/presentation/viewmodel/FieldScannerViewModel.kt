package com.sih26231.narcverify.presentation.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sih26231.narcverify.data.local.AppDatabase
import com.sih26231.narcverify.data.local.SeizureEntity
import com.sih26231.narcverify.data.network.ConnectivityObserver
import com.sih26231.narcverify.data.pdf.SeizureDossierPdfGenerator
import com.sih26231.narcverify.data.remote.ExecutionMode
import com.sih26231.narcverify.data.remote.ImageAnalysisRepository
import com.sih26231.narcverify.data.security.AntiTamperGuard
import com.sih26231.narcverify.data.security.HardwareKeystoreManager
import com.sih26231.narcverify.domain.colorimetry.CielabClassifier
import com.sih26231.narcverify.domain.colorimetry.OpticalAnalyzer
import com.sih26231.narcverify.domain.coordinator.MediaAnalysisCoordinator
import com.sih26231.narcverify.domain.coordinator.VideoCoordinatorEvent
import com.sih26231.narcverify.domain.coordinator.resolveMimeCategory
import com.sih26231.narcverify.domain.coordinator.MediaCategory
import com.sih26231.narcverify.domain.model.ChemicalReagent
import com.sih26231.narcverify.domain.model.LabColorVector
import com.sih26231.narcverify.domain.model.AssayResult
import com.sih26231.narcverify.domain.model.FailureReason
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
        com.sih26231.narcverify.domain.colorimetry.VideoKineticAnalyzer(application)
    }

    // ── Hybrid pipeline dependencies (new) ──────────────────
    private val connectivityObserver = ConnectivityObserver(application)
    private val imageRepository = ImageAnalysisRepository(
        context = application,
        opticalAnalyzer = opticalAnalyzer,
        cielabClassifier = cielabClassifier,
        apiKey = com.sih26231.narcverify.BuildConfig.FORENSIC_API_KEY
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
     * Analyses an imported image via the coordinator's dual-strategy pipeline.
     * Shows "Consulting forensic API..." or "Analyzing locally..." based on network.
     */
    private fun processImageViaCoordinator(uri: Uri, reagent: ChemicalReagent) {
        viewModelScope.launch(Dispatchers.IO) {
            // Determine current network state for the progress label
            val isOnline = isNetworkConnected.value
            val progressLabel = if (isOnline)
                "Consulting forensic API..."
            else
                "Analyzing locally (offline CIEDE2000)..."

            _uiState.update {
                it.copy(
                    isVideoProcessing = true,
                    videoProgressMessage = progressLabel,
                    videoProcessingProgress = 0f,
                    currentResult = null,
                    analysisExecutionMode = null,
                    analysisAuditTrail = null
                )
            }

            try {
                // Decode bitmap from URI
                val bitmap = withContext(Dispatchers.IO) {
                    val stream = getApplication<Application>()
                        .contentResolver.openInputStream(uri)
                    stream?.use { BitmapFactory.decodeStream(it) }
                } ?: run {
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

                _uiState.update {
                    it.copy(
                        isVideoProcessing = false,
                        currentResult = outcome.assayResult,
                        currentLabColor = localLabColor,
                        kineticProgress = 1f,
                        analysisExecutionMode = outcome.executionMode,
                        analysisAuditTrail = outcome.auditTrail,
                        videoProgressMessage = null
                    )
                }
            } catch (e: Exception) {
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
            val isOnline = isNetworkConnected.value
            val progressLabel = if (isOnline)
                "Consulting forensic API..."
            else
                "Analyzing locally (offline CIEDE2000)..."

            _uiState.update {
                it.copy(
                    isVideoProcessing = true,
                    videoProgressMessage = progressLabel,
                    videoProcessingProgress = 0f,
                    currentResult = null,
                    analysisExecutionMode = null,
                    analysisAuditTrail = null,
                    currentVideoPreview = bitmap
                )
            }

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

                _uiState.update {
                    it.copy(
                        isVideoProcessing = false,
                        currentResult = outcome.assayResult,
                        currentLabColor = localLabColor,
                        kineticProgress = 1f,
                        analysisExecutionMode = outcome.executionMode,
                        analysisAuditTrail = outcome.auditTrail,
                        videoProgressMessage = null
                    )
                }
            } catch (e: Exception) {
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
                val deltaEList = state.kineticSamples.map { CielabClassifier.ciede2000(startLab, it) }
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
                    publicKeyHex = publicKeyHex
                )

                seizureDao.insertSeizure(entity)
                _uiState.update { it.copy(lastSavedSeizure = entity, errorMessage = null) }
                Log.i(TAG, "Seizure record saved: ${entity.seizureId}")
                
                // Push real-time to Supabase Dashboard
                com.sih26231.narcverify.data.remote.SupabaseSync.pushScanRecord(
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
                        com.sih26231.narcverify.data.remote.SupabaseSync.uploadPdf(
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
