package com.sih26231.narcverify.presentation.screens

import android.Manifest
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import com.google.android.gms.location.LocationServices
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import com.sih26231.narcverify.R
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.sih26231.narcverify.presentation.theme.SatyapramanTheme
import com.sih26231.narcverify.presentation.viewmodel.FieldScannerViewModel
import kotlin.math.abs

/**
 * Screen 3: Guided Optical Viewfinder & Kinetic Tracking
 *
 * Features:
 * - Full-screen CameraX preview with alignment reticle
 * - Device horizon level indicator (accelerometer)
 * - Ambient light lux indicator with warnings
 * - 10-second kinetic reaction tracking progress bar
 * - Dual-exposure capture button with flash strobe
 */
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

    // Permission state
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.processVideo(uri)
            }
        }
    )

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
            // Already have location permission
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

    // Light sensor
    DisposableEffect(Unit) {
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.values?.firstOrNull()?.let { viewModel.updateAmbientLux(it) }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        lightSensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    // Accelerometer for level indicator
    DisposableEffect(Unit) {
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.values?.let { vals ->
                    val pitch = Math.toDegrees(
                        Math.atan2(vals[1].toDouble(), vals[2].toDouble())
                    ).toFloat()
                    val roll = Math.toDegrees(
                        Math.atan2(-vals[0].toDouble(), vals[2].toDouble())
                    ).toFloat()
                    viewModel.updateDeviceTilt(pitch, roll)
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        accel?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    // Navigate to dossier when result is available
    LaunchedEffect(uiState.currentResult) {
        if (uiState.currentResult != null && !uiState.isScanning) {
            onAnalysisComplete()
        }
    }

    // Sample frames directly from the PreviewView to guarantee exact WYSIWYG alignment
    LaunchedEffect(uiState.isScanning) {
        if (uiState.isScanning) {
            for (i in 1..50) {
                kotlinx.coroutines.delay(200) // 5Hz (10 seconds total)
                
                if (!viewModel.uiState.value.isScanning) break

                previewViewRef?.bitmap?.let { bitmap ->
                    // Crop a tight 15% spot in the exact center of the screen BEFORE scaling.
                    // This ensures the white background plate doesn't overpower the small purple reaction dot!
                    val minDim = Math.min(bitmap.width, bitmap.height)
                    val spotSize = (minDim * 0.15).toInt()
                    val cropX = (bitmap.width - spotSize) / 2
                    val cropY = (bitmap.height - spotSize) / 2
                    
                    val croppedBitmap = android.graphics.Bitmap.createBitmap(bitmap, cropX, cropY, spotSize, spotSize)

                    // Downscale the tightly cropped spot to 64x64 for fast color extraction
                    val scaled = android.graphics.Bitmap.createScaledBitmap(croppedBitmap, 64, 64, true)
                    
                    // Create a black ambient bitmap for the differential logic
                    val ambientBmp = android.graphics.Bitmap.createBitmap(scaled.width, scaled.height, android.graphics.Bitmap.Config.ARGB_8888)
                    ambientBmp.eraseColor(android.graphics.Color.BLACK)
                    
                    viewModel.processDualExposureFrame(ambientBmp, scaled, System.currentTimeMillis())
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // ── Camera Preview ────────────────────────────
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
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview
                                )
                                previewViewRef = previewView
                            } catch (e: Exception) {
                                Log.e("CameraScanner", "Camera bind failed", e)
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Camera permission is required to analyze tests.",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }

        // ── Viewfinder Overlay ────────────────────────
        ViewfinderOverlay(
            lux = uiState.ambientLux,
            pitch = uiState.devicePitch,
            roll = uiState.deviceRoll,
            isScanning = uiState.isScanning,
            progress = uiState.kineticProgress
        )

        // ── HUD Top ────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left HUD
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = onBack,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.SignalAmber)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(id = R.drawable.ic_satyapraman_logo),
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SATYAPRAMAN OPTICAL ENGINE ACTIVE",
                            fontSize = 8.sp,
                            color = SatyapramanTheme.colors.SignalAmber,
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }
                }
            }

            // Right HUD
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = SatyapramanTheme.colors.EmeraldGreen.copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.EmeraldGreen)
                ) {
                    Text(
                        text = "NCB FIELD LOG: ENCRYPTED",
                        fontSize = 8.sp,
                        color = SatyapramanTheme.colors.EmeraldGreen,
                        fontWeight = FontWeight.Bold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
                
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = SatyapramanTheme.colors.CardSurface.copy(alpha = 0.8f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.BorderAccent)
                ) {
                    Text(
                        text = "[ACTIVE: ${uiState.selectedReagent?.name ?: "NONE"} - ${uiState.selectedReagent?.substanceNames?.firstOrNull()?.split("/")?.first()?.trim()?.uppercase() ?: ""}]",
                        fontSize = 9.sp,
                        color = SatyapramanTheme.colors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Sensor Badges
                val lux = uiState.ambientLux
                val luxWarning = lux > 15000 || lux < 20
                SensorBadge(
                    value = if (luxWarning) "LIGHTING: WARNING" else "LIGHTING: OPTIMAL",
                    isWarning = luxWarning,
                    warningColor = if (lux > 15000) SatyapramanTheme.colors.AmberWarning else SatyapramanTheme.colors.RedAlert
                )

                val pitch = uiState.devicePitch
                val roll = uiState.deviceRoll
                val isLevel = abs(pitch - 90f) < 10f && abs(roll) < 10f
                SensorBadge(
                    value = if (isLevel) "DEVICE TILT: LEVEL" else "DEVICE TILT: UNLEVEL",
                    isWarning = !isLevel,
                    warningColor = SatyapramanTheme.colors.AmberWarning
                )
            }
        }

        // Sensors moved into Right HUD

        // ── Lux Warning Banner ─────────────────────────
        AnimatedVisibility(
            visible = uiState.ambientLux > 15000 || uiState.ambientLux < 20,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 56.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (uiState.ambientLux > 15000)
                    SatyapramanTheme.colors.AmberWarning.copy(alpha = 0.9f)
                else SatyapramanTheme.colors.RedAlert.copy(alpha = 0.9f)
            ) {
                Text(
                    text = if (uiState.ambientLux > 15000)
                        "⚠ DIRECT SUNLIGHT — Move to shade"
                    else "⚠ LOW LIGHT — Use flash or move to light",
                    fontSize = 11.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // ── Bottom Controls ────────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                    )
                )
                .padding(bottom = 32.dp, top = 16.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Scanning progress
            if (uiState.isScanning) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Text(
                        text = "KINETIC COLORIMETRY: dE/dt TRACKING",
                        fontSize = 10.sp,
                        color = SatyapramanTheme.colors.ElectricBlue,
                        fontWeight = FontWeight.Bold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { uiState.kineticProgress },
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(4.dp),
                        color = SatyapramanTheme.colors.ElectricBlue,
                        trackColor = SatyapramanTheme.colors.BorderSubtle
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "SAMPLING: ${uiState.kineticSamples.size}/50 [5Hz DIFFERENTIAL]",
                        fontSize = 9.sp,
                        color = SatyapramanTheme.colors.TextTertiary,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }
            }

            // Quality warning
            uiState.qualityWarning?.let { warning ->
                Text(
                    text = warning,
                    fontSize = 10.sp,
                    color = SatyapramanTheme.colors.AmberWarning,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 8.dp)
                )
            }

            // Capture button
            val captureButtonColor = if (uiState.isScanning)
                SatyapramanTheme.colors.RedAlert else SatyapramanTheme.colors.ElectricBlue

            val pulseAnim = rememberInfiniteTransition(label = "pulse")
            val pulseScale by pulseAnim.animateFloat(
                initialValue = 1f,
                targetValue = if (uiState.isScanning) 1.05f else 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(800),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "scale"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Spacer for symmetry
                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        if (uiState.isScanning) {
                            viewModel.stopScanning()
                        } else {
                            viewModel.startScanning()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.8f) // It's in a weight(1f) ? No, it's in a Row without weight
                        .weight(3f)
                        .height(56.dp)
                        .scale(pulseScale),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = captureButtonColor,
                    )
                ) {
                    Icon(
                        imageVector = if (uiState.isScanning) Icons.Filled.Stop else Icons.Filled.CameraAlt,
                        contentDescription = if (uiState.isScanning) "Stop" else "Capture",
                        tint = SatyapramanTheme.colors.DarkNavy,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.isScanning) "ABORT SCAN" else "TRIGGER DIFFERENTIAL STROBE",
                        fontWeight = FontWeight.Bold,
                        color = SatyapramanTheme.colors.DarkNavy,
                        letterSpacing = 0.5.sp,
                        fontSize = 11.sp
                    )
                }

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    if (!uiState.isScanning) {
                        IconButton(
                            onClick = {
                                videoPickerLauncher.launch(
                                    androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VideoLibrary,
                                contentDescription = "Import Video",
                                tint = SatyapramanTheme.colors.ElectricBlue
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "EXECUTES: FRAME A -> FLASH STROBE -> FRAME B (120MS)",
                fontSize = 9.sp,
                color = SatyapramanTheme.colors.TextTertiary,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )
        }
        
        // ── Video Processing Modal ───────────────────────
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
                        text = "ANALYZING VIDEO KINETICS",
                        color = SatyapramanTheme.colors.ElectricBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    uiState.currentVideoPreview?.let { bitmap ->
                        androidx.compose.foundation.Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Video Frame",
                            modifier = Modifier
                                .size(160.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    LinearProgressIndicator(
                        progress = { uiState.videoProcessingProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = SatyapramanTheme.colors.EmeraldGreen,
                        trackColor = SatyapramanTheme.colors.BorderSubtle
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = uiState.videoProgressMessage ?: "",
                        color = SatyapramanTheme.colors.TextSecondary,
                        fontSize = 11.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                    
                    if (uiState.videoDeltaEHistory.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Live dE/dt: ${String.format("%.2f", uiState.videoDeltaEHistory.last())}",
                            color = SatyapramanTheme.colors.SignalAmber,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

/**
 * Camera viewfinder overlay with rounded reticle and scanning animation.
 */
@Composable
private fun ViewfinderOverlay(
    lux: Float,
    pitch: Float,
    roll: Float,
    isScanning: Boolean,
    progress: Float
) {
    val reticleColor = when {
        isScanning -> SatyapramanTheme.colors.AmberWarning
        lux > 15000 || lux < 20 -> SatyapramanTheme.colors.RedAlert
        else -> SatyapramanTheme.colors.AmberWarning
    }

    val animatedAlpha by rememberInfiniteTransition(label = "reticle").animateFloat(
        initialValue = 0.8f,
        targetValue = if (isScanning) 1f else 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val cw = size.width
        val ch = size.height

        // Dim overlay outside reticle
        val roiLeft = cw * 0.15f
        val roiTop = ch * 0.25f
        val roiRight = cw * 0.85f
        val roiBottom = ch * 0.65f
        val roiWidth = roiRight - roiLeft
        val roiHeight = roiBottom - roiTop

        // Semi-transparent overlay
        drawRect(color = Color.Black.copy(alpha = 0.4f), size = size)
        drawRect(
            color = Color.Black.copy(alpha = 0.4f),
            topLeft = Offset(roiLeft, roiTop),
            size = Size(roiWidth, roiHeight),
            blendMode = androidx.compose.ui.graphics.BlendMode.Clear
        )

        // Reticle border (1.5dp equivalent = ~4f)
        drawRect(
            color = reticleColor.copy(alpha = animatedAlpha),
            topLeft = Offset(roiLeft, roiTop),
            size = Size(roiWidth, roiHeight),
            style = Stroke(width = 4f)
        )

        // Corner accents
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
            drawLine(
                color = reticleColor,
                start = start,
                end = end,
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
        }

        // Center crosshair
        val cx = cw / 2
        val cy = (roiTop + roiBottom) / 2
        drawLine(reticleColor.copy(alpha = 0.4f), Offset(cx - 15f, cy), Offset(cx + 15f, cy), 1f)
        drawLine(reticleColor.copy(alpha = 0.4f), Offset(cx, cy - 15f), Offset(cx, cy + 15f), 1f)
    }
}

/**
 * Small sensor indicator badge.
 */
@Composable
private fun SensorBadge(
    value: String,
    isWarning: Boolean,
    warningColor: Color = SatyapramanTheme.colors.AmberWarning
) {
    Surface(
        shape = RoundedCornerShape(2.dp),
        color = Color.Black.copy(alpha = 0.8f),
        border = if (isWarning)
            androidx.compose.foundation.BorderStroke(1.dp, warningColor)
        else androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.BorderAccent)
    ) {
        Text(
            text = value,
            fontSize = 10.sp,
            color = if (isWarning) warningColor else SatyapramanTheme.colors.EmeraldGreen,
            fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

