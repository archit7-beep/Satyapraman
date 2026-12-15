package com.satyapraman.forensic.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.satyapraman.forensic.domain.model.ChemicalReagent
import com.satyapraman.forensic.presentation.components.BilateralHeader
import com.satyapraman.forensic.presentation.theme.SatyapramanTheme
import com.satyapraman.forensic.presentation.viewmodel.FieldScannerViewModel
import kotlinx.coroutines.delay

/**
 * Screen 2: Reagent Selection & SOP
 *
 * Displays visual cards for each reagent type (Marquis, Scott,
 * Duquenois-Levine, Mandelin) with hazard warnings and PPE checklist.
 * Also collects the NDPS Case Diary Reference number.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReagentPickerScreen(
    viewModel: FieldScannerViewModel,
    onReagentSelected: () -> Unit,
    onViewHistory: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedReagent by remember { mutableStateOf<ChemicalReagent?>(uiState.selectedReagent) }
    var caseRef by remember { mutableStateOf(uiState.caseReference) }
    var showSopDialog by remember { mutableStateOf(false) }
    var sopReagent by remember { mutableStateOf<ChemicalReagent?>(null) }
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        isVisible = true
    }

    // ── SOP Dialog ──────────────────────────────────────
    if (showSopDialog && sopReagent != null) {
        AlertDialog(
            onDismissRequest = { showSopDialog = false },
            confirmButton = {
                TextButton(onClick = { showSopDialog = false }) {
                    Text("ACKNOWLEDGED", color = SatyapramanTheme.colors.ElectricBlue)
                }
            },
            title = {
                Text(
                    "⚠ Safety SOP: ${sopReagent!!.displayName}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "HAZARD WARNINGS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SatyapramanTheme.colors.RedAlert,
                        letterSpacing = 1.sp
                    )
                    sopReagent!!.hazardWarnings.forEach { warning ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text("⚠ ", color = SatyapramanTheme.colors.AmberWarning, fontSize = 12.sp)
                            Text(warning, fontSize = 12.sp, color = SatyapramanTheme.colors.TextSecondary, lineHeight = 16.sp)
                        }
                    }
                    Divider(color = SatyapramanTheme.colors.DividerDark)
                    Text(
                        text = "REQUIRED PPE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SatyapramanTheme.colors.EmeraldGreen,
                        letterSpacing = 1.sp
                    )
                    sopReagent!!.ppeRequired.forEach { ppe ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = SatyapramanTheme.colors.EmeraldGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(ppe, fontSize = 12.sp, color = SatyapramanTheme.colors.TextSecondary)
                        }
                    }
                }
            },
            containerColor = SatyapramanTheme.colors.CardSurface,
            titleContentColor = SatyapramanTheme.colors.TextPrimary
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SatyapramanTheme.colors.DarkNavy)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // ── Top Bar ──────────────────────────────
                BilateralHeader(compact = true, modifier = Modifier.padding(top = 8.dp))
                
                Spacer(modifier = Modifier.height(16.dp))

                // ── Header ───────────────────────────────
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn(tween(500))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "NARCOTICS FIELD SCREENING BATTERY",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = SatyapramanTheme.colors.TextPrimary,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = SatyapramanTheme.colors.ElectricBlue.copy(alpha = 0.15f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.ElectricBlue.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "NDPS PRESUMPTIVE PROTOCOL",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SatyapramanTheme.colors.ElectricBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        val toggleTheme = com.satyapraman.forensic.presentation.theme.LocalThemeToggle.current
                        IconButton(
                            onClick = toggleTheme,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Filled.LightMode, 
                                contentDescription = "Toggle Theme",
                                tint = SatyapramanTheme.colors.TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = onViewHistory,
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = SatyapramanTheme.colors.CyanAccent
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, SatyapramanTheme.colors.CyanAccent.copy(alpha = 0.5f)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                Icons.Filled.History,
                                contentDescription = "View History",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("HISTORY", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                // ── Case Reference Input ─────────────────
                OutlinedTextField(
                    value = caseRef,
                    onValueChange = {
                        caseRef = it
                        viewModel.setCaseReference(it)
                    },
                    label = { Text("NDPS Case Diary Reference") },
                    placeholder = { Text("e.g., CR/NDPS/2026/00451") },
                    leadingIcon = {
                        Icon(Icons.Filled.Description, contentDescription = null,
                            tint = SatyapramanTheme.colors.ElectricBlue)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = satyapramanTextFieldColors(),
                    shape = RoundedCornerShape(4.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            // ── Reagent Cards ────────────────────────────
            itemsIndexed(ChemicalReagent.entries.toList()) { index, reagent ->
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn(tween(400, 200 + index * 100)) +
                            slideInVertically(tween(400, 200 + index * 100)) { 60 }
                ) {
                    ReagentCard(
                        reagent = reagent,
                        isSelected = selectedReagent == reagent,
                        onSelect = { selectedReagent = reagent },
                        onShowSop = {
                            sopReagent = reagent
                            showSopDialog = true
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))

                // ── Proceed Button ───────────────────────
                Button(
                    onClick = {
                        selectedReagent?.let {
                            viewModel.selectReagent(it)
                            viewModel.setCaseReference(caseRef)
                            onReagentSelected()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SatyapramanTheme.colors.ElectricBlue,
                        disabledContainerColor = SatyapramanTheme.colors.BorderAccent
                    ),
                    enabled = selectedReagent != null && caseRef.isNotBlank()
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = SatyapramanTheme.colors.DarkNavy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PROCEED TO OPTICAL SCANNER",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = SatyapramanTheme.colors.DarkNavy
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                // ── Bottom Persistent Bar ────────────────
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = SatyapramanTheme.colors.DarkNavy,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.BorderSubtle)
                ) {
                    Text(
                        text = "ACTIVE JURISDICTION: NDPS ACT 1985 • SATYAPRAMAN OPTICAL ENGINE",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = SatyapramanTheme.colors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp).fillMaxWidth(),
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

/**
 * Individual reagent selection card with color-coded accent,
 * substance list, and safety SOP button.
 */
@Composable
private fun ReagentCard(
    reagent: ChemicalReagent,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onShowSop: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow)
    )

    val accentColor = SatyapramanTheme.colors.AmberWarning
    val bgColor = SatyapramanTheme.colors.CardSurface

    val borderColor = if (isSelected) accentColor else SatyapramanTheme.colors.BorderSubtle

    val indexString = "[REQ-0${reagent.ordinal + 1}]"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onSelect() },
        shape = RoundedCornerShape(8.dp),
        color = SatyapramanTheme.colors.CardSurface,
        border = androidx.compose.foundation.BorderStroke(
            if (isSelected) 2.dp else 1.dp, borderColor
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (isSelected) accentColor.copy(alpha = 0.15f) else Color.Transparent,
                    border = androidx.compose.foundation.BorderStroke(1.dp, accentColor)
                ) {
                    Text(
                        text = "[NCB-SOP] ${reagent.name.uppercase()}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) accentColor else SatyapramanTheme.colors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }
                
                if (isSelected) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = "Selected",
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "TARGETS: ${reagent.substanceNames.joinToString(", ")}",
                fontSize = 11.sp,
                color = SatyapramanTheme.colors.TextSecondary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "CHEMISTRY: ${reagent.description.split(".").first()}",
                fontSize = 11.sp,
                color = SatyapramanTheme.colors.TextSecondary,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(4.dp),
                color = SatyapramanTheme.colors.DeepCharcoal
            ) {
                Text(
                    text = "KINETIC COLORIMETRY: 10s",
                    fontSize = 10.sp,
                    color = SatyapramanTheme.colors.TextTertiary,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Verified Protocol under UNODC & NCB Field Manual",
                fontSize = 9.sp,
                color = SatyapramanTheme.colors.TextTertiary,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(4.dp),
                color = SatyapramanTheme.colors.RedAlertBg,
                border = androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.RedAlert.copy(alpha = 0.5f)),
                onClick = onShowSop
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Warning,
                        contentDescription = null,
                        tint = SatyapramanTheme.colors.RedAlert,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "⚠ CAUTION: CONTAINS CORROSIVE ACID. WEAR NITRILE GLOVES.",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = SatyapramanTheme.colors.RedAlert,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "VIEW SOP",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = SatyapramanTheme.colors.RedAlert,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }
            }
        }
    }
}

