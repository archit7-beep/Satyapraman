package com.sih26231.narcverify.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sih26231.narcverify.presentation.components.BilateralHeader
import com.sih26231.narcverify.presentation.components.SatyapramanLogo
import com.sih26231.narcverify.presentation.theme.LocalThemeToggle
import com.sih26231.narcverify.presentation.theme.SatyapramanTheme
import com.sih26231.narcverify.presentation.viewmodel.FieldScannerViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: FieldScannerViewModel,
    onAuthSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var badgeId by remember { mutableStateOf("") }
    var stationCode by remember { mutableStateOf("") }
    var caseRef by remember { mutableStateOf("") }
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        isVisible = true
    }

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) {
            onAuthSuccess()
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
                .padding(horizontal = 24.dp)
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Top Bar ──────────────────────────────
            BilateralHeader(modifier = Modifier.padding(top = 16.dp))

            Spacer(modifier = Modifier.height(24.dp))

            // ── Hero Section (Dual Emblems) ────────────
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { -50 }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = com.sih26231.narcverify.R.drawable.ic_ncb_emblem),
                        contentDescription = "NCB Emblem",
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .width(1.dp)
                            .background(SatyapramanTheme.colors.BorderSubtle)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    SatyapramanLogo(size = 64.dp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(tween(700, 200))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SATYAPRAMAN",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = SatyapramanTheme.colors.TextPrimary,
                        letterSpacing = 2.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Presumptive Narcotics Field Screening & Chain-of-Custody Companion",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = SatyapramanTheme.colors.TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ── Tamper Warning (if detected) ─────────────
            if (uiState.isTamperDetected) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = SatyapramanTheme.colors.RedAlertBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.RedAlert)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Warning",
                            tint = SatyapramanTheme.colors.RedAlert,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = uiState.tamperWarning ?: "Device integrity compromised",
                            fontSize = 11.sp,
                            color = SatyapramanTheme.colors.RedAlert,
                            lineHeight = 16.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ── Auth Form Card ──────────────────────────
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(tween(600, 400)) + slideInVertically(tween(600, 400)) { 100 }
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = SatyapramanTheme.colors.CardSurface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, SatyapramanTheme.colors.BorderSubtle
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Badge ID
                        OutlinedTextField(
                            value = badgeId,
                            onValueChange = { badgeId = it },
                            label = { Text("Officer Badge ID") },
                            placeholder = { Text("e.g. NCB-DLI-OFFICER-01") },
                            leadingIcon = {
                                Icon(Icons.Filled.Badge, contentDescription = null,
                                    tint = SatyapramanTheme.colors.ElectricBlue)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = satyapramanTextFieldColors(),
                            shape = RoundedCornerShape(4.dp)
                        )

                        // Station Code
                        OutlinedTextField(
                            value = stationCode,
                            onValueChange = { stationCode = it },
                            label = { Text("Zonal Unit Code") },
                            placeholder = { Text("e.g. NZU-NEW-DELHI") },
                            leadingIcon = {
                                Icon(Icons.Filled.Shield, contentDescription = null,
                                    tint = SatyapramanTheme.colors.ElectricBlue)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = satyapramanTextFieldColors(),
                            shape = RoundedCornerShape(4.dp)
                        )

                        // Case Diary Reference
                        OutlinedTextField(
                            value = caseRef,
                            onValueChange = { caseRef = it },
                            label = { Text("NDPS Seizure Register No.") },
                            placeholder = { Text("e.g. NDPS/2026/CR-0492") },
                            leadingIcon = {
                                Icon(Icons.Filled.Description, contentDescription = null,
                                    tint = SatyapramanTheme.colors.ElectricBlue)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = satyapramanTextFieldColors(),
                            shape = RoundedCornerShape(4.dp)
                        )

                        // Error message
                        if (uiState.errorMessage != null) {
                            Text(
                                text = uiState.errorMessage!!,
                                fontSize = 12.sp,
                                color = SatyapramanTheme.colors.RedAlert,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Demo Fill Button
                        TextButton(
                            onClick = {
                                badgeId = "NCB-DLI-OFFICER-01"
                                stationCode = "NZU-NEW-DELHI"
                                caseRef = "NDPS/2026/CR-0492"
                            },
                            modifier = Modifier.align(Alignment.End),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Demo Fill", color = SatyapramanTheme.colors.CyanAccent, fontSize = 12.sp)
                        }

                        // Authenticate Button
                        Button(
                            onClick = {
                                // Biometric prompt would be triggered here in real implementation.
                                // For MVP we proceed after setting case reference in ViewModel.
                                viewModel.setCaseReference(caseRef)
                                viewModel.authenticate(badgeId, "Alex Mercer", stationCode, "1234")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SatyapramanTheme.colors.SignalAmber
                            ),
                            enabled = badgeId.isNotBlank() && stationCode.isNotBlank() && caseRef.isNotBlank()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fingerprint,
                                contentDescription = null,
                                tint = SatyapramanTheme.colors.DarkNavy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AUTHENTICATE & COMMENCE FIELD TESTING",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = SatyapramanTheme.colors.DarkNavy,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Security Footer ─────────────────────────
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = SatyapramanTheme.colors.BorderSubtle.copy(alpha = 0.1f),
                border = androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.BorderSubtle)
            ) {
                Text(
                    text = "OPERATIONAL PROTOCOL: NARCOTICS CONTROL BUREAU • ZERO CLOUD AUDIT",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = SatyapramanTheme.colors.TextSecondary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun satyapramanTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = SatyapramanTheme.colors.TextPrimary,
    unfocusedTextColor = SatyapramanTheme.colors.TextSecondary,
    focusedContainerColor = SatyapramanTheme.colors.InputFieldBg,
    unfocusedContainerColor = SatyapramanTheme.colors.InputFieldBg,
    focusedBorderColor = SatyapramanTheme.colors.ElectricBlue,
    unfocusedBorderColor = SatyapramanTheme.colors.BorderSubtle,
    focusedLabelColor = SatyapramanTheme.colors.ElectricBlue,
    unfocusedLabelColor = SatyapramanTheme.colors.TextTertiary,
    cursorColor = SatyapramanTheme.colors.ElectricBlue,
    focusedLeadingIconColor = SatyapramanTheme.colors.ElectricBlue,
    unfocusedLeadingIconColor = SatyapramanTheme.colors.TextTertiary
)
