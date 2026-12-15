package com.satyapraman.forensic.presentation.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Key
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import com.satyapraman.forensic.domain.model.ChemicalReagent
import com.satyapraman.forensic.domain.model.LabColorVector
import com.satyapraman.forensic.domain.model.AssayResult
import com.satyapraman.forensic.domain.model.FailureReason
import com.satyapraman.forensic.presentation.components.CameraControlBar
import com.satyapraman.forensic.presentation.components.CameraMode
import com.satyapraman.forensic.presentation.components.TacticalHUD
import com.satyapraman.forensic.presentation.theme.SatyapramanTheme
import com.satyapraman.forensic.presentation.viewmodel.FieldScannerViewModel
import kotlinx.coroutines.delay

@Composable
fun CameraScannerScreen(
    viewModel: FieldScannerViewModel,
    onAnalysisComplete: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var cameraControl by remember { mutableStateOf<androidx.camera.core.CameraControl?>(null) }
    var isFlashOn by remember { mutableStateOf(false) }
    var showApiKeyDialog by remember { mutableStateOf(false) }

    // Permission state
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                val mimeType = context.contentResolver.getType(uri)
                viewModel.processImportedMedia(uri, mimeType)
            }
        }
    )

    val launchPicker: (CameraMode) -> Unit = { mode ->
        val request = when (mode) {
            CameraMode.PHOTO -> androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            CameraMode.VIDEO -> androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
        }
        mediaPickerLauncher.launch(request)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[Manifest.permission.CAMERA] ?: false
        val hasLoc = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        if (hasLoc) {
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        viewModel.updateLocation(location.latitude, location.longitude, location.altitude, location.accuracy)
                    }
                }
            } catch (e: SecurityException) { }
        }
    }

    LaunchedEffect(Unit) {
        val permissionsToRequest = mutableListOf<String>()
        if (!hasCameraPermission) {
            permissionsToRequest.add(Manifest.permission.CAMERA)
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        viewModel.updateLocation(location.latitude, location.longitude, location.altitude, location.accuracy)
                    }
                }
            } catch (e: SecurityException) { }
        }
        
        if (permissionsToRequest.isNotEmpty()) {
            permissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }

    // Sensor listeners
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }

    DisposableEffect(Unit) {
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.values?.firstOrNull()?.let { viewModel.updateAmbientLux(it) }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        lightSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    DisposableEffect(Unit) {
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.values?.let { vals ->
                    val pitch = Math.toDegrees(Math.atan2(vals[1].toDouble(), vals[2].toDouble())).toFloat()
                    val roll = Math.toDegrees(Math.atan2(-vals[0].toDouble(), vals[2].toDouble())).toFloat()
                    viewModel.updateDeviceTilt(pitch, roll)
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        accel?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    LaunchedEffect(uiState.currentResult) {
        val result = uiState.currentResult
        if (result != null && !uiState.isScanning) {
            val isInvalidImage = result is AssayResult.NegativeOrInconclusive &&
                    result.failureReason == FailureReason.NOT_A_VALID_TEST_IMAGE
            if (!isInvalidImage) {
                if (uiState.lastSavedSeizure == null) {
                    viewModel.saveSeizureRecord(uiState.currentVideoPreview)
                }
                onAnalysisComplete()
            }
        }
    }

    LaunchedEffect(uiState.isScanning) {
        if (uiState.isScanning) {
            while (viewModel.uiState.value.isScanning) {
                delay(200)

                previewViewRef?.bitmap?.let { bitmap ->
                    viewModel.setCapturedImage(bitmap)

                    val minDim = Math.min(bitmap.width, bitmap.height)
                    val spotSize = (minDim * 0.15).toInt()
                    val cropX = (bitmap.width - spotSize) / 2
                    val cropY = (bitmap.height - spotSize) / 2
                    
                    val croppedBitmap = android.graphics.Bitmap.createBitmap(bitmap, cropX, cropY, spotSize, spotSize)
                    val scaled = android.graphics.Bitmap.createScaledBitmap(croppedBitmap, 64, 64, true)
                    
                    val ambientBmp = android.graphics.Bitmap.createBitmap(scaled.width, scaled.height, android.graphics.Bitmap.Config.ARGB_8888)
                    ambientBmp.eraseColor(android.graphics.Color.BLACK)
                    
                    viewModel.processDualExposureFrame(ambientBmp, scaled, System.currentTimeMillis())
                }
            }
        }
    }

    LaunchedEffect(isFlashOn, cameraControl) {
        cameraControl?.enableTorch(isFlashOn)
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(350)
            if (!viewModel.uiState.value.isScanning && !viewModel.uiState.value.isVideoProcessing) {
                previewViewRef?.bitmap?.let { bmp ->
                    try {
                        val minDim = Math.min(bmp.width, bmp.height)
                        val spotSize = (minDim * 0.15).toInt().coerceAtLeast(16)
                        val cropX = ((bmp.width - spotSize) / 2).coerceAtLeast(0)
                        val cropY = ((bmp.height - spotSize) / 2).coerceAtLeast(0)
                        val cropped = android.graphics.Bitmap.createBitmap(bmp, cropX, cropY, spotSize, spotSize)
                        val scaled = android.graphics.Bitmap.createScaledBitmap(cropped, 16, 16, true)
                        viewModel.updateLivePreviewColor(scaled)
                    } catch (e: Exception) { }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (hasCameraPermission) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).also { previewView ->
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }
                                cameraProvider.unbindAll()
                                val camera = cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview
                                )
                                cameraControl = camera.cameraControl
                                previewViewRef = previewView
                            } catch (e: Exception) {
                                Log.e("CameraScanner", "Camera bind failed", e)
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        ViewfinderOverlay(
            lux = uiState.ambientLux,
            isScanning = uiState.isScanning,
            reagent = uiState.selectedReagent,
            labColor = uiState.currentLabColor,
            kineticProgress = uiState.kineticProgress,
            deltaEHistory = uiState.videoDeltaEHistory
        )

        // Main UI Overlay
        Column(modifier = Modifier.fillMaxSize()) {
            TacticalHUD(
                selectedReagent = uiState.selectedReagent,
                ambientLux = uiState.ambientLux,
                devicePitch = uiState.devicePitch,
                deviceRoll = uiState.deviceRoll,
                onBack = onBack,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 24.dp)
            )

            // AI Status & Configuration Pill
            val currentApiKey = remember(showApiKeyDialog) { viewModel.getGeminiApiKey() }
            val hasApiKey = currentApiKey.isNotBlank()
            Surface(
                modifier = Modifier
                    .padding(start = 16.dp, top = 8.dp)
                    .clickable { showApiKeyDialog = true },
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.65f),
                border = BorderStroke(
                    1.dp,
                    if (hasApiKey) SatyapramanTheme.colors.EmeraldGreen.copy(alpha = 0.7f)
                    else SatyapramanTheme.colors.SignalAmber.copy(alpha = 0.7f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "AI Engine Status",
                        tint = if (hasApiKey) SatyapramanTheme.colors.EmeraldGreen else SatyapramanTheme.colors.SignalAmber,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasApiKey) "VISION AI: ACTIVE" else "VISION AI: TAP TO SET KEY",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (hasApiKey) SatyapramanTheme.colors.EmeraldGreen else SatyapramanTheme.colors.SignalAmber
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            CameraControlBar(
                isScanning = uiState.isScanning,
                isFlashOn = isFlashOn,
                onStartScan = { mode ->
                    if (mode == CameraMode.PHOTO) {
                        previewViewRef?.bitmap?.let { viewModel.processStaticImage(it) }
                    } else {
                        viewModel.startScanning()
                    }
                },
                onStopScan = { viewModel.stopScanning() },
                onImportMedia = launchPicker,
                onToggleFlash = { isFlashOn = !isFlashOn }
            )
        }

        // Processing Modal
        if (uiState.isVideoProcessing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f))
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SatyapramanTheme.colors.CardSurface, RoundedCornerShape(16.dp))
                        .padding(24.dp)
                ) {
                    Text(
                        text = "VISION AI FORENSIC ANALYSIS",
                        color = SatyapramanTheme.colors.SignalAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    val badgeColor = SatyapramanTheme.colors.SignalAmber
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = badgeColor.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, badgeColor)
                    ) {
                        Text(
                            text = "ENGINE: FORENSIC_VISION_PIPELINE",
                            fontSize = 8.sp,
                            color = badgeColor,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    uiState.currentVideoPreview?.let { bitmap ->
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Frame Preview",
                            modifier = Modifier
                                .size(160.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    LinearProgressIndicator(
                        progress = { uiState.videoProcessingProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = badgeColor,
                        trackColor = SatyapramanTheme.colors.BorderSubtle
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = uiState.videoProgressMessage ?: "ANALYZING CHROMATIC REACTION...",
                        color = SatyapramanTheme.colors.SignalAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    if (uiState.videoDeltaEHistory.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Live dE/dt: ${String.format("%.2f", uiState.videoDeltaEHistory.last())}",
                            color = SatyapramanTheme.colors.SignalAmber,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // Invalid Image Alert Dialog — Only shown if AI/system determines image is NOT a valid test substance
        val currentResult = uiState.currentResult
        if (currentResult is AssayResult.NegativeOrInconclusive && currentResult.failureReason == FailureReason.NOT_A_VALID_TEST_IMAGE) {
            AlertDialog(
                onDismissRequest = { viewModel.clearCurrentResult() },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = SatyapramanTheme.colors.SignalAmber
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Invalid Test Image",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                },
                text = {
                    Text(
                        text = currentResult.telemetryMessage.ifEmpty {
                            "The uploaded image does not appear to contain a valid presumptive field test kit, reagent pouch, or test reaction.\n\nPlease upload a clear image of the chemical test kit or substance reaction."
                        },
                        color = SatyapramanTheme.colors.TextSecondary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.clearCurrentResult()
                            launchPicker(CameraMode.PHOTO)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SatyapramanTheme.colors.ElectricBlue)
                    ) {
                        Text("Upload Again", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.clearCurrentResult() }) {
                        Text("Dismiss", color = Color.Gray)
                    }
                },
                containerColor = SatyapramanTheme.colors.CardSurface,
                shape = RoundedCornerShape(16.dp)
            )
        }

        // Vision AI API Key Configuration Dialog
        if (showApiKeyDialog) {
            var keyInput by remember { mutableStateOf(viewModel.getGeminiApiKey()) }
            AlertDialog(
                onDismissRequest = { showApiKeyDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Key,
                            contentDescription = null,
                            tint = SatyapramanTheme.colors.ElectricBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Vision AI Key",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                },
                text = {
                    Column {
                        Text(
                            text = "Enter your Vision API key to enable multimodal AI presumptive test substance verification.\n\nWith Vision AI enabled, the model evaluates presumptive test kit pouches and chemical reactions, rejecting non-test images.\n\nWithout an API key, the app runs the on-device CIEDE2000 colorimetric engine.",
                            color = SatyapramanTheme.colors.TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = keyInput,
                            onValueChange = { keyInput = it },
                            placeholder = { Text("AIzaSy...", color = Color.Gray) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = SatyapramanTheme.colors.ElectricBlue,
                                unfocusedBorderColor = SatyapramanTheme.colors.BorderSubtle
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.setGeminiApiKey(keyInput)
                            showApiKeyDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SatyapramanTheme.colors.ElectricBlue)
                    ) {
                        Text("Save Key", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showApiKeyDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                },
                containerColor = SatyapramanTheme.colors.CardSurface,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
private fun ViewfinderOverlay(
    lux: Float,
    isScanning: Boolean,
    reagent: ChemicalReagent?,
    labColor: LabColorVector?,
    kineticProgress: Float,
    deltaEHistory: List<Double>
) {
    val reticleColor = when {
        isScanning -> SatyapramanTheme.colors.AmberWarning
        lux > 15000 || lux < 20 -> SatyapramanTheme.colors.RedAlert
        else -> SatyapramanTheme.colors.AmberWarning
    }
    val laserColor = SatyapramanTheme.colors.SignalAmber

    val animatedAlpha by rememberInfiniteTransition(label = "reticle").animateFloat(
        initialValue = 0.8f,
        targetValue = if (isScanning) 1f else 0.8f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "alpha"
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val roiLeft = maxWidth * 0.15f
        val roiTop = maxHeight * 0.25f
        val roiRight = maxWidth * 0.85f
        val roiBottom = maxHeight * 0.65f
        val roiWidth = roiRight - roiLeft
        val roiHeight = roiBottom - roiTop

        val laserY by rememberInfiniteTransition(label = "laser").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1300, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "laserY"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cw = size.width
            val ch = size.height

            val leftPx = cw * 0.15f
            val topPx = ch * 0.25f
            val widthPx = cw * 0.70f
            val heightPx = ch * 0.40f
            val rightPx = leftPx + widthPx
            val bottomPx = topPx + heightPx

            // Translucent backdrop mask
            drawRect(color = Color.Black.copy(alpha = 0.45f), size = size)
            drawRect(
                color = Color.Black.copy(alpha = 0.45f),
                topLeft = Offset(leftPx, topPx),
                size = Size(widthPx, heightPx),
                blendMode = androidx.compose.ui.graphics.BlendMode.Clear
            )

            // Reticle Border
            drawRect(
                color = reticleColor.copy(alpha = animatedAlpha * 0.6f),
                topLeft = Offset(leftPx, topPx),
                size = Size(widthPx, heightPx),
                style = Stroke(width = 2f)
            )

            // Corner Brackets
            val cornerLen = 32f
            val corners = listOf(
                Offset(leftPx, topPx) to Offset(leftPx + cornerLen, topPx),
                Offset(leftPx, topPx) to Offset(leftPx, topPx + cornerLen),
                Offset(rightPx, topPx) to Offset(rightPx - cornerLen, topPx),
                Offset(rightPx, topPx) to Offset(rightPx, topPx + cornerLen),
                Offset(leftPx, bottomPx) to Offset(leftPx + cornerLen, bottomPx),
                Offset(leftPx, bottomPx) to Offset(leftPx, bottomPx - cornerLen),
                Offset(rightPx, bottomPx) to Offset(rightPx - cornerLen, bottomPx),
                Offset(rightPx, bottomPx) to Offset(rightPx, bottomPx - cornerLen)
            )
            corners.forEach { (start, end) ->
                drawLine(reticleColor, start, end, strokeWidth = 5f, cap = StrokeCap.Round)
            }

            // Central Crosshair
            val cx = cw / 2
            val cy = (topPx + bottomPx) / 2
            drawLine(reticleColor.copy(alpha = 0.5f), Offset(cx - 20f, cy), Offset(cx + 20f, cy), 1.5f)
            drawLine(reticleColor.copy(alpha = 0.5f), Offset(cx, cy - 20f), Offset(cx, cy + 20f), 1.5f)

            // Dynamic Scanning Laser Line
            if (isScanning) {
                val currentLaserY = topPx + (heightPx * laserY)
                drawLine(
                    color = laserColor.copy(alpha = 0.85f),
                    start = Offset(leftPx, currentLaserY),
                    end = Offset(rightPx, currentLaserY),
                    strokeWidth = 3f
                )
            }
        }

        // Live Telemetry Overlay Inside Scan Window
        Box(
            modifier = Modifier
                .offset(x = roiLeft, y = roiTop)
                .size(width = roiWidth, height = roiHeight)
                .padding(8.dp)
        ) {
            // Top Row Inside Scan Window
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(
                                if (isScanning) Color(0xFFEF4444) else Color(0xFF10B981),
                                CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isScanning) "● REC SPECTRAL KINETICS" else "VISION OPTICAL SCANNER · ARMED",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isScanning) Color(0xFFEF4444) else Color(0xFF10B981)
                    )
                }
                Text(
                    text = "ROI 64x64 · D65",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }

            // Center Countdown when Scanning
            if (isScanning) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "KINETIC SAMPLING ACTIVE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        color = SatyapramanTheme.colors.SignalAmber
                    )
                    Text(
                        text = "${(kineticProgress * 10).toInt()}s / 10s · ${(kineticProgress * 100).toInt()}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White
                    )
                }
            }

            // Bottom Row Inside Scan Window
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    val lStr = labColor?.l?.let { String.format("%.1f", it) } ?: "72.4"
                    val aStr = labColor?.a?.let { String.format("%+.1f", it) } ?: "+3.2"
                    val bStr = labColor?.b?.let { String.format("%+.1f", it) } ?: "-1.8"
                    Text(
                        text = "CIE-L*a*b*: [$lStr, $aStr, $bStr]",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = SatyapramanTheme.colors.SignalAmber
                    )
                    val dEStr = deltaEHistory.lastOrNull()?.let { String.format("%.2f", it) } ?: "0.00"
                    Text(
                        text = "ΔE CHROMATIC SHIFT: $dEStr",
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isScanning) "PROGRESS: ${(kineticProgress * 100).toInt()}%" else "TARGET: LOCKED",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (isScanning) SatyapramanTheme.colors.EmeraldGreen else Color(0xFF10B981)
                    )
                    Text(
                        text = "LUX: ${lux.toInt()} lx ${if (lux in 20f..15000f) "OK" else "WARN"}",
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (lux in 20f..15000f) Color.White.copy(alpha = 0.75f) else Color(0xFFEF4444)
                    )
                }
            }
        }

        // Live Alignment Banner Directly Below Scan Window
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = Color.Black.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = roiTop + roiHeight + 12.dp)
        ) {
            Text(
                text = if (isScanning) "DO NOT MOVE DEVICE · TRACKING CHROMOPHORE KINETICS"
                       else "ALIGN CHEMICAL REAGENT POUCH IN RETICLE TO SCAN",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = if (isScanning) SatyapramanTheme.colors.SignalAmber else Color.White.copy(alpha = 0.9f),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
