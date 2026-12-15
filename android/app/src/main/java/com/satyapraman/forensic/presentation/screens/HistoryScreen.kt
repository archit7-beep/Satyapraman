package com.satyapraman.forensic.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.satyapraman.forensic.data.local.SeizureEntity
import com.satyapraman.forensic.presentation.components.SatyapramanLogo
import com.satyapraman.forensic.presentation.theme.SatyapramanTheme
import com.satyapraman.forensic.presentation.viewmodel.FieldScannerViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Screen 5: Seizure History & PDF Re-Export
 *
 * Displays a searchable list of all past seizure records stored in the
 * encrypted Room database. Each record can be tapped to view details
 * or re-export its PDF dossier.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: FieldScannerViewModel,
    onBack: () -> Unit
) {
    val seizures by viewModel.seizureHistory.collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<SeizureEntity>?>(null) }
    var selectedSeizure by remember { mutableStateOf<SeizureEntity?>(null) }

    // Search functionality
    val displayList = searchResults ?: seizures

    LaunchedEffect(searchQuery) {
        if (searchQuery.isBlank()) {
            searchResults = null
        }
    }

    // Detail dialog
    if (selectedSeizure != null) {
        SeizureDetailDialog(
            seizure = selectedSeizure!!,
            onDismiss = { selectedSeizure = null },
            onExportPdf = {
                viewModel.exportPdf(selectedSeizure!!)
                selectedSeizure = null
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SatyapramanTheme.colors.DarkNavy)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // ── Top Bar ──────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = SatyapramanTheme.colors.TextPrimary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SATYAPRAMAN LOCAL SEIZURE REPOSITORY (AIR-GAPPED)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SatyapramanTheme.colors.TextPrimary,
                        maxLines = 2
                    )
                    Text(
                        text = "${seizures.size} records in encrypted database",
                        fontSize = 11.sp,
                        color = SatyapramanTheme.colors.TextTertiary
                    )
                }
                // Encrypted badge
                Surface(
                    shape = CircleShape,
                    color = SatyapramanTheme.colors.EmeraldGreen.copy(alpha = 0.15f)
                ) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = "Encrypted",
                        tint = SatyapramanTheme.colors.EmeraldGreen,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(18.dp)
                    )
                }
            }

            // ── Search Bar ──────────────────────────────
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { query ->
                    searchQuery = query
                    if (query.isNotBlank()) {
                        // Collect search results
                        searchResults = seizures.filter { s ->
                            s.presumptiveResult.contains(query, ignoreCase = true) ||
                                    s.officerFullName.contains(query, ignoreCase = true) ||
                                    s.caseDiaryRef.contains(query, ignoreCase = true) ||
                                    s.reagentType.contains(query, ignoreCase = true)
                        }
                    }
                },
                placeholder = { Text("Search by substance, officer, case ref...") },
                leadingIcon = {
                    Icon(Icons.Filled.Search, null, tint = SatyapramanTheme.colors.ElectricBlue)
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            searchResults = null
                        }) {
                            Icon(Icons.Filled.Clear, null, tint = SatyapramanTheme.colors.TextTertiary)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                singleLine = true,
                colors = satyapramanTextFieldColors(),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ── Seizure List ────────────────────────────
            if (displayList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.FolderOpen,
                            contentDescription = null,
                            tint = SatyapramanTheme.colors.TextTertiary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "No matching records"
                            else "No seizure records yet",
                            fontSize = 14.sp,
                            color = SatyapramanTheme.colors.TextSecondary
                        )
                        Text(
                            text = "Completed tests will appear here",
                            fontSize = 11.sp,
                            color = SatyapramanTheme.colors.TextTertiary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayList, key = { it.seizureId }) { seizure ->
                        SeizureHistoryCard(
                            seizure = seizure,
                            onClick = { selectedSeizure = seizure },
                            onExportPdf = { viewModel.exportPdf(seizure) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

/**
 * Individual seizure record card in the history list.
 */
@Composable
private fun SeizureHistoryCard(
    seizure: SeizureEntity,
    onClick: () -> Unit,
    onExportPdf: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ENGLISH) }

    val confidenceColor = when {
        seizure.confidenceScore >= 0.85f -> SatyapramanTheme.colors.ConfidenceHigh
        seizure.confidenceScore >= 0.60f -> SatyapramanTheme.colors.ConfidenceModerate
        else -> SatyapramanTheme.colors.ConfidenceLow
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SatyapramanTheme.colors.CardSurface,
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Confidence indicator dot
                SatyapramanLogo(size = 24.dp)
                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = seizure.presumptiveResult,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SatyapramanTheme.colors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = seizure.reagentType,
                        fontSize = 11.sp,
                        color = SatyapramanTheme.colors.TextTertiary
                    )
                }

                // Confidence badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = confidenceColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "%.0f%%".format(seizure.confidenceScore * 100),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = confidenceColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Case ref & date
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Description, null,
                            tint = SatyapramanTheme.colors.TextTertiary, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = seizure.caseDiaryRef,
                            fontSize = 10.sp,
                            color = SatyapramanTheme.colors.TextTertiary,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, null,
                            tint = SatyapramanTheme.colors.TextTertiary, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = dateFormat.format(Date(seizure.createdAtUtc)),
                            fontSize = 10.sp,
                            color = SatyapramanTheme.colors.TextTertiary
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VpnKey, null,
                            tint = SatyapramanTheme.colors.TextTertiary, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "HASH: ${seizure.rawImageSha256.take(8)}...${seizure.rawImageSha256.takeLast(4)}",
                            fontSize = 9.sp,
                            color = SatyapramanTheme.colors.TextTertiary,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }
                }

                // Export button
                Row {
                    if (seizure.isPdfExported) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SatyapramanTheme.colors.EmeraldGreen.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.CheckCircle, null,
                                    tint = SatyapramanTheme.colors.EmeraldGreen, modifier = Modifier.size(10.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("PDF", fontSize = 9.sp, color = SatyapramanTheme.colors.EmeraldGreen,
                                    fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onExportPdf,
                        modifier = Modifier.size(32.dp),
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = SatyapramanTheme.colors.ElectricBlue.copy(alpha = 0.15f)
                        )
                    ) {
                        Icon(
                            Icons.Filled.PictureAsPdf,
                            contentDescription = "Export PDF",
                            tint = SatyapramanTheme.colors.ElectricBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Adulterant warning
            if (!seizure.adulterantFlags.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SatyapramanTheme.colors.AdulterantBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Warning, null,
                            tint = SatyapramanTheme.colors.AdulterantOrange, modifier = Modifier.size(10.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Adulterant Warning", fontSize = 9.sp,
                            color = SatyapramanTheme.colors.AdulterantOrange, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

/**
 * Detail dialog for a seizure record.
 */
@Composable
private fun SeizureDetailDialog(
    seizure: SeizureEntity,
    onDismiss: () -> Unit,
    onExportPdf: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm:ss 'UTC'", Locale.ENGLISH) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onExportPdf) {
                Icon(Icons.Filled.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("EXPORT PDF", color = SatyapramanTheme.colors.ElectricBlue)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CLOSE", color = SatyapramanTheme.colors.TextTertiary)
            }
        },
        title = {
            Text(
                text = seizure.presumptiveResult,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailRow("Seizure ID", seizure.seizureId.take(12) + "...")
                DetailRow("Case Ref", seizure.caseDiaryRef)
                DetailRow("Reagent", seizure.reagentType)
                DetailRow("Confidence", "%.1f%%".format(seizure.confidenceScore * 100))
                DetailRow("ΔE 2000", "%.3f".format(seizure.deltaEReference))
                DetailRow("L*a*b*", "%.1f, %.1f, %.1f".format(
                    seizure.cielabL, seizure.cielabA, seizure.cielabB))
                DetailRow("Officer", "${seizure.officerFullName} (${seizure.officerBadgeId})")
                DetailRow("GPS", "%.6f, %.6f".format(seizure.gnssLatitude, seizure.gnssLongitude))
                DetailRow("Timestamp", dateFormat.format(Date(seizure.networkTimestampUtc)))
                DetailRow("SHA-256", seizure.rawImageSha256.take(24) + "...")
                DetailRow("Signature", seizure.ecdsaSignature.take(24) + "...")
            }
        },
        containerColor = SatyapramanTheme.colors.CardSurface,
        titleContentColor = SatyapramanTheme.colors.TextPrimary
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label:",
            fontSize = 10.sp,
            color = SatyapramanTheme.colors.TextTertiary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(80.dp)
        )
        Text(
            text = value,
            fontSize = 10.sp,
            color = SatyapramanTheme.colors.TextSecondary
        )
    }
}

