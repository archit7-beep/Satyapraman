package com.sih26231.narcverify.presentation.screens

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
import com.sih26231.narcverify.presentation.components.CameraControlBar
import com.sih26231.narcverify.presentation.components.CameraMode
import com.sih26231.narcverify.presentation.components.TacticalHUD
import com.sih26231.narcverify.presentation.components.ViewfinderHeader
import com.sih26231.narcverify.presentation.theme.SatyapramanTheme
import com.sih26231.narcverify.presentation.viewmodel.FieldScannerViewModel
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
        if (uiState.currentResult != null && !uiState.isScanning) {
            if (uiState.lastSavedSeizure == null) {
                viewModel.saveSeizureRecord(uiState.currentVideoPreview)
            }
            onAnalysisComplete()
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
        cameraControl?.cameraInfo?.hasFlashUnit()?.let {
            cameraControl?.enableTorch(isFlashOn)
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
            isScanning = uiState.isScanning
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
                    val isApiMode = uiState.videoProgressMessage?.startsWith("Consulting") == true
                    Text(
                        text = if (isApiMode) "FORENSIC API ANALYSIS" else "ON-DEVICE KINETIC ANALYSIS",
                        color = if (isApiMode) SatyapramanTheme.colors.SignalAmber else SatyapramanTheme.colors.ElectricBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    val badgeColor = if (isApiMode) SatyapramanTheme.colors.SignalAmber else SatyapramanTheme.colors.EmeraldGreen
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = badgeColor.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, badgeColor)
                    ) {
                        Text(
                            text = if (isApiMode) "ENGINE: REMOTE_API_INSPECTION" else "ENGINE: ON_DEVICE_OPENCV / KINETIC",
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
                        text = uiState.videoProgressMessage ?: "",
                        color = SatyapramanTheme.colors.TextSecondary,
                        fontSize = 11.sp,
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
    }
}

@Composable
private fun ViewfinderOverlay(
    lux: Float,
    isScanning: Boolean
) {
    val reticleColor = when {
        isScanning -> SatyapramanTheme.colors.AmberWarning
        lux > 15000 || lux < 20 -> SatyapramanTheme.colors.RedAlert
        else -> SatyapramanTheme.colors.AmberWarning
    }

    val animatedAlpha by rememberInfiniteTransition(label = "reticle").animateFloat(
        initialValue = 0.8f,
        targetValue = if (isScanning) 1f else 0.8f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "alpha"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val cw = size.width
        val ch = size.height

        val roiLeft = cw * 0.15f
        val roiTop = ch * 0.25f
        val roiRight = cw * 0.85f
        val roiBottom = ch * 0.65f
        val roiWidth = roiRight - roiLeft
        val roiHeight = roiBottom - roiTop

        drawRect(color = Color.Black.copy(alpha = 0.4f), size = size)
        drawRect(
            color = Color.Black.copy(alpha = 0.4f),
            topLeft = Offset(roiLeft, roiTop),
            size = Size(roiWidth, roiHeight),
            blendMode = androidx.compose.ui.graphics.BlendMode.Clear
        )

        drawRect(
            color = reticleColor.copy(alpha = animatedAlpha),
            topLeft = Offset(roiLeft, roiTop),
            size = Size(roiWidth, roiHeight),
            style = Stroke(width = 4f)
        )

        val cornerLen = 30f
        val corners = listOf(
            Offset(roiLeft, roiTop) to Offset(roiLeft + cornerLen, roiTop),
            Offset(roiLeft, roiTop) to Offset(roiLeft, roiTop + cornerLen),
            Offset(roiRight, roiTop) to Offset(roiRight - cornerLen, roiTop),
            Offset(roiRight, roiTop) to Offset(roiRight, roiTop + cornerLen),
            Offset(roiLeft, roiBottom) to Offset(roiLeft + cornerLen, roiBottom),
            Offset(roiLeft, roiBottom) to Offset(roiLeft, roiBottom - cornerLen),
            Offset(roiRight, roiBottom) to Offset(roiRight - cornerLen, roiBottom),
            Offset(roiRight, roiBottom) to Offset(roiRight, roiBottom - cornerLen)
        )
        corners.forEach { (start, end) ->
            drawLine(reticleColor, start, end, strokeWidth = 4f, cap = StrokeCap.Round)
        }

        val cx = cw / 2
        val cy = (roiTop + roiBottom) / 2
        drawLine(reticleColor.copy(alpha = 0.4f), Offset(cx - 15f, cy), Offset(cx + 15f, cy), 1f)
        drawLine(reticleColor.copy(alpha = 0.4f), Offset(cx, cy - 15f), Offset(cx, cy + 15f), 1f)
    }
}
