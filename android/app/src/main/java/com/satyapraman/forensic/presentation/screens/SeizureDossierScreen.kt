package com.satyapraman.forensic.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.satyapraman.forensic.presentation.theme.SatyapramanTheme
import com.satyapraman.forensic.presentation.components.BilateralHeader
import com.satyapraman.forensic.presentation.viewmodel.FieldScannerViewModel
import com.satyapraman.forensic.domain.model.*
import kotlinx.coroutines.delay
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextStyle

/**
 * Screen 4: Evidentiary Dossier & Digital Signature
 *
 * Displays:
 * - Presumptive result with statutory disclaimer
 * - Confidence gauge and ΔE metrics
 * - Animated kinetic reaction curve
 * - Adulterant warnings (if applicable)
 * - Export PDF button for Section 65B BSA certificate
 */
@Composable
fun SeizureDossierScreen(
    viewModel: FieldScannerViewModel,
    onExportPdf: () -> Unit,
    onNewTest: () -> Unit,
    onViewHistory: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val result = uiState.currentResult
    var isVisible by remember { mutableStateOf(false) }

    // Request notification permission for Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Permission result handled internally by PDF generator */ }

    LaunchedEffect(Unit) {
        delay(100)
        isVisible = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SatyapramanTheme.colors.DarkNavy)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // ── Top Header ───────────────────────────────
            BilateralHeader(modifier = Modifier.padding(bottom = 16.dp))

            // ── Statutory Disclaimer Banner ──────────────
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(tween(400))
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = SatyapramanTheme.colors.RedAlertBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.RedAlert.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = null,
                            tint = SatyapramanTheme.colors.RedAlert,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "PRESUMPTIVE FIELD SCREENING ONLY — FORENSIC GC-MS REQUIRED FOR STATUTORY NDPS CONVICTION",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SatyapramanTheme.colors.RedAlert,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (result != null) {
                // ── Result Card ──────────────────────────
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn(tween(500, 200)) + slideInVertically(tween(500, 200)) { 80 }
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = SatyapramanTheme.colors.CardSurface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp, if (result.isConfidentMatch)
                                SatyapramanTheme.colors.EmeraldGreen.copy(alpha = 0.3f)
                            else SatyapramanTheme.colors.AmberWarning.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            // Seal Stamp
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = SatyapramanTheme.colors.ElectricBlue.copy(alpha = 0.15f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.ElectricBlue.copy(alpha = 0.5f)),
                                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp)
                            ) {
                                Text(
                                    text = "SATYAPRAMAN DIGITAL EVIDENCE SEAL",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SatyapramanTheme.colors.ElectricBlue,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    letterSpacing = 1.sp
                                )
                            }

                            // Header
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (result.isConfidentMatch) Icons.Filled.CheckCircle
                                    else Icons.AutoMirrored.Filled.Help,
                                    contentDescription = null,
                                    tint = if (result.isConfidentMatch)
                                        SatyapramanTheme.colors.EmeraldGreen
                                    else SatyapramanTheme.colors.AmberWarning,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "PRESUMPTIVE RESULT",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SatyapramanTheme.colors.TextTertiary,
                                        letterSpacing = 1.5.sp
                                    )
                                    Text(
                                        text = if (result.isConfidentMatch) "POSITIVE: ${result.substanceName.uppercase()}" else "INCONCLUSIVE — NO CONFIDENT MATCH",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SatyapramanTheme.colors.TextPrimary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = result.ndpsSchedule,
                                fontSize = 11.sp,
                                color = SatyapramanTheme.colors.TextTertiary,
                                modifier = Modifier.padding(start = 40.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = SatyapramanTheme.colors.DividerDark)
                            Spacer(modifier = Modifier.height(16.dp))

                            // Confidence Gauge
                            ConfidenceGauge(
                                confidence = result.confidenceScore,
                                label = result.confidenceLabel
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Metrics Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                MetricItem("Match", "%.1f%%".format(result.confidenceScore * 100), SatyapramanTheme.colors.EmeraldGreen)
                                MetricItem("ΔE 2000", "%.2f".format(result.deltaE), SatyapramanTheme.colors.CyanAccent)
                                MetricItem("Reagent", result.reagentUsed.displayName.split(" ").first(), SatyapramanTheme.colors.ElectricBlue)
                                val velocity = (result as? AssayResult.PositiveMatch)?.reactionVelocity ?: 0.0
                                MetricItem("Rate dE/dt", "%.1f/s".format(velocity),
                                    SatyapramanTheme.colors.SignalAmber)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // L*a*b* values
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = SatyapramanTheme.colors.InputFieldBg
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "CYBER-FORENSIC METADATA",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SatyapramanTheme.colors.TextTertiary,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "SEAL: StrongBox ECDSA-P256 [PENDING]",
                                        fontSize = 11.sp,
                                        color = SatyapramanTheme.colors.EmeraldGreen,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                    )
                                    Text(
                                        text = "GEO : ${"%.4f".format(uiState.gpsLatitude ?: 0.0)}° N, ${"%.4f".format(uiState.gpsLongitude ?: 0.0)}° E (±${"%.1f".format(uiState.gpsAccuracy ?: 0f)}m)",
                                        fontSize = 11.sp,
                                        color = SatyapramanTheme.colors.EmeraldGreen,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                    )
                                    Text(
                                        text = "UTC : ${java.time.Instant.now()}",
                                        fontSize = 11.sp,
                                        color = SatyapramanTheme.colors.EmeraldGreen,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Adulterant Warning ──────────────────
                if (result.isAdulterantSuspected) {
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(tween(500, 400))
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = SatyapramanTheme.colors.AdulterantBg,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, SatyapramanTheme.colors.AdulterantOrange.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(modifier = Modifier.padding(14.dp)) {
                                Icon(
                                    Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = SatyapramanTheme.colors.AdulterantOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = result.adulterantWarning ?: "Possible adulterant detected",
                                    fontSize = 11.sp,
                                    color = SatyapramanTheme.colors.AdulterantOrange,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(tween(500, 400))
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(4.dp),
                            color = SatyapramanTheme.colors.EmeraldGreen.copy(alpha = 0.1f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.EmeraldGreen.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "NONE DETECTED / CLEAN PROFILE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SatyapramanTheme.colors.EmeraldGreen,
                                modifier = Modifier.padding(14.dp),
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // ── Optical Calibration Standard Card ────
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn(tween(500, 450))
                ) {
                    val isAruco = result.isArucoDetected
                    val accentColor = if (isAruco) SatyapramanTheme.colors.EmeraldGreen else SatyapramanTheme.colors.CyanAccent
                    val badgeBg = accentColor.copy(alpha = 0.12f)
                    val cardBorder = accentColor.copy(alpha = 0.4f)
                    
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SatyapramanTheme.colors.CardSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (isAruco) Icons.Filled.QrCodeScanner else Icons.Filled.Camera,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "OPTICAL CALIBRATION STANDARD",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                        letterSpacing = 1.sp
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = badgeBg,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = if (isAruco) "ARUCO TARGET DETECTED" else "DIGITAL REFERENCE CARD",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = if (isAruco)
                                    "Physical ArUco Reference Card in Image Frame"
                                else
                                    "Verified from Digital Reference Card (CIE-D65)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = SatyapramanTheme.colors.TextPrimary
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (isAruco)
                                    "Reaction color is normalized directly against the in-frame physical ArUco card. Presumptive matching was computed strictly from the normalized image colorimetry, uninfluenced by external ambient bias."
                                else
                                    "No physical ArUco card detected in image. Analysis verified from built-in Digital Reference Card (CIE-D65 Standard Illuminant reference model).",
                                fontSize = 11.sp,
                                color = SatyapramanTheme.colors.TextSecondary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Kinetic Reaction Curve ───────────────
                AnimatedVisibility(
                    visible = isVisible && result.isConfidentMatch,
                    enter = fadeIn(tween(500, 500))
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SatyapramanTheme.colors.CardSurface
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "KINETIC REACTION CURVE (ΔE vs Time)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SatyapramanTheme.colors.TextTertiary,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            KineticChart(
                                deltaEHistory = result.deltaEHistory,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── AI Forensic Analysis / Telemetry Card ──
                if (result.forensicNotes.isNotBlank()) {
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(tween(500, 550))
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = SatyapramanTheme.colors.CardSurface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, SatyapramanTheme.colors.ElectricBlue.copy(alpha = 0.4f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = SatyapramanTheme.colors.ElectricBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "AI FORENSIC EXPLANATION & TELEMETRY",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SatyapramanTheme.colors.ElectricBlue,
                                        letterSpacing = 1.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = result.forensicNotes,
                                    fontSize = 12.sp,
                                    color = SatyapramanTheme.colors.TextSecondary,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ── Action Buttons ──────────────────────
                Button(
                    onClick = {
                        uiState.lastSavedSeizure?.let { viewModel.exportPdf(it) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SatyapramanTheme.colors.AmberWarning
                    )
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = SatyapramanTheme.colors.DarkNavy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "EXPORT SECTION 63(4)(c) BSA CERTIFICATE (PDF)",
                        fontWeight = FontWeight.Bold,
                        color = SatyapramanTheme.colors.DarkNavy,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onNewTest,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = SatyapramanTheme.colors.ElectricBlue
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp, SatyapramanTheme.colors.ElectricBlue.copy(alpha = 0.5f)
                        )
                    ) {
                        Icon(Icons.Filled.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("RE-RUN TEST", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onViewHistory,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = SatyapramanTheme.colors.CyanAccent
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp, SatyapramanTheme.colors.CyanAccent.copy(alpha = 0.5f)
                        )
                    ) {
                        Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("HISTORY", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // PDF export success message
                uiState.lastPdfPath?.let { path ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = SatyapramanTheme.colors.EmeraldGreen.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.CheckCircle, null,
                                tint = SatyapramanTheme.colors.EmeraldGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PDF exported successfully",
                                fontSize = 11.sp,
                                color = SatyapramanTheme.colors.EmeraldGreen
                            )
                        }
                    }
                }

            } else {
                // No result available
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = SatyapramanTheme.colors.ElectricBlue)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Processing results...",
                            color = SatyapramanTheme.colors.TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/**
 * Animated confidence gauge showing score as a circular arc.
 */
@Composable
private fun ConfidenceGauge(confidence: Double, label: String) {
    val colors = SatyapramanTheme.colors
    val animatedProgress by animateFloatAsState(
        targetValue = confidence.toFloat(),
        animationSpec = tween(1200, easing = androidx.compose.animation.core.FastOutSlowInEasing)
    )

    val gaugeColor = when {
        confidence >= 0.85 -> colors.ConfidenceHigh
        confidence >= 0.60 -> colors.ConfidenceModerate
        else -> colors.ConfidenceLow
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(80.dp)
        ) {
            Canvas(modifier = Modifier.size(80.dp)) {
                // Background arc
                drawArc(
                    color = colors.BorderSubtle,
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    style = Stroke(width = 8f, cap = StrokeCap.Round)
                )
                // Progress arc
                drawArc(
                    color = gaugeColor,
                    startAngle = 135f,
                    sweepAngle = 270f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = 8f, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "%.0f%%".format(confidence * 100),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = gaugeColor
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = gaugeColor
            )
            Text(
                text = "Confidence Score",
                fontSize = 11.sp,
                color = SatyapramanTheme.colors.TextTertiary
            )
        }
    }
}

/**
 * Small metric display item.
 */
@Composable
private fun MetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            fontSize = 9.sp,
            color = SatyapramanTheme.colors.TextTertiary
        )
    }
}

/**
 * L*a*b* value chip.
 */
@Composable
private fun RowScope.LabValueChip(label: String, value: String) {
    Surface(
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(8.dp),
        color = SatyapramanTheme.colors.CardSurfaceElevated
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 10.sp, color = SatyapramanTheme.colors.TextTertiary, fontWeight = FontWeight.Bold)
            Text(value, fontSize = 13.sp, color = SatyapramanTheme.colors.TextPrimary, fontWeight = FontWeight.Medium)
        }
    }
}

/**
 * Animated kinetic reaction ΔE chart.
 */
@Composable
private fun KineticChart(deltaEHistory: List<Double>, modifier: Modifier = Modifier) {
    if (deltaEHistory.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("No kinetic data", color = SatyapramanTheme.colors.TextTertiary, fontSize = 11.sp)
        }
        return
    }

    val maxDeltaE = (deltaEHistory.maxOrNull() ?: 1.0).coerceAtLeast(1.0)
    val animatedFraction by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(1500)
    )
    
    val textMeasurer = rememberTextMeasurer()
    val axisColor = SatyapramanTheme.colors.TextTertiary
    val valueColor = SatyapramanTheme.colors.TextSecondary
    val borderSubtleColor = SatyapramanTheme.colors.BorderSubtle
    val cyanAccentColor = SatyapramanTheme.colors.CyanAccent

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        
        val paddingBottom = 24.dp.toPx()
        val paddingLeft = 32.dp.toPx()
        val paddingRight = 16.dp.toPx()
        val paddingTop = 16.dp.toPx()
        
        val graphWidth = w - paddingLeft - paddingRight
        val graphHeight = h - paddingTop - paddingBottom

        // Draw Axes
        drawLine(
            color = axisColor,
            start = Offset(paddingLeft, paddingTop),
            end = Offset(paddingLeft, h - paddingBottom),
            strokeWidth = 2f
        )
        drawLine(
            color = axisColor,
            start = Offset(paddingLeft, h - paddingBottom),
            end = Offset(w - paddingRight, h - paddingBottom),
            strokeWidth = 2f
        )

        // Draw Y Axis Labels (ΔE) and Grid lines
        for (i in 0..4) {
            val y = paddingTop + graphHeight * (1f - i / 4f)
            val value = maxDeltaE * i / 4f
            
            drawLine(
                color = borderSubtleColor,
                start = Offset(paddingLeft, y),
                end = Offset(w - paddingRight, y),
                strokeWidth = 0.5f
            )
            
            val textLayout = textMeasurer.measure(
                text = "%.1f".format(value),
                style = TextStyle(color = axisColor, fontSize = 8.sp)
            )
            drawText(
                textLayoutResult = textLayout,
                topLeft = Offset(paddingLeft - textLayout.size.width - 4.dp.toPx(), y - textLayout.size.height / 2f)
            )
        }

        // Draw X Axis Labels (Time in seconds)
        // We assume max 10 seconds for 50 samples
        for (i in 0..5) {
            val x = paddingLeft + graphWidth * i / 5f
            val time = i * 2 // 0s, 2s, 4s, 6s, 8s, 10s
            
            val textLayout = textMeasurer.measure(
                text = "${time}s",
                style = TextStyle(color = axisColor, fontSize = 8.sp)
            )
            drawText(
                textLayoutResult = textLayout,
                topLeft = Offset(x - textLayout.size.width / 2f, h - paddingBottom + 4.dp.toPx())
            )
        }

        if (deltaEHistory.size < 2) return@Canvas

        val visibleCount = (deltaEHistory.size * animatedFraction).toInt().coerceAtLeast(2)
        val step = graphWidth / (deltaEHistory.size - 1)

        val path = Path()
        for (i in 0 until visibleCount) {
            val x = paddingLeft + i * step
            val y = paddingTop + graphHeight * (1f - (deltaEHistory[i] / maxDeltaE).toFloat())
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = cyanAccentColor,
            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
        )

        // Data points & specific values
        for (i in 0 until visibleCount) {
            val x = paddingLeft + i * step
            val y = paddingTop + graphHeight * (1f - (deltaEHistory[i] / maxDeltaE).toFloat())
            
            drawCircle(
                color = cyanAccentColor,
                radius = 3f,
                center = Offset(x, y)
            )
            
            // Plot values on every 10th point (every 2s) and the final point to avoid overlap
            if (i % 10 == 0 || i == visibleCount - 1) {
                val valueText = "%.1f".format(deltaEHistory[i])
                val textLayout = textMeasurer.measure(
                    text = valueText,
                    style = TextStyle(color = valueColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                )
                // Draw text slightly above the point
                drawText(
                    textLayoutResult = textLayout,
                    topLeft = Offset(x - textLayout.size.width / 2f, y - textLayout.size.height - 4.dp.toPx())
                )
            }
        }
    }
}

