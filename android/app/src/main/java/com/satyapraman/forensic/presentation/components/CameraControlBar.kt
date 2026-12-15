package com.satyapraman.forensic.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.satyapraman.forensic.presentation.theme.SatyapramanTheme

enum class CameraMode {
    PHOTO, VIDEO
}

@Composable
fun CameraControlBar(
    isScanning: Boolean,
    onStartScan: (CameraMode) -> Unit,
    onStopScan: () -> Unit,
    onImportMedia: (CameraMode) -> Unit,
    isFlashOn: Boolean,
    onToggleFlash: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMode by remember { mutableStateOf(CameraMode.PHOTO) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp, top = 16.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Mode Switcher
        if (!isScanning) {
            ModeSwitcher(
                selectedMode = selectedMode,
                onModeSelected = { selectedMode = it }
            )
            Spacer(modifier = Modifier.height(24.dp))
        } else {
            // Space placeholder to avoid shutter jump
            Spacer(modifier = Modifier.height(56.dp))
        }

        // Bottom Control Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Import Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.15f))
                    .clickable { if (!isScanning) onImportMedia(selectedMode) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoLibrary,
                    contentDescription = "Import Media",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Center: Shutter Button
            ShutterButton(
                mode = selectedMode,
                isScanning = isScanning,
                onClick = {
                    if (isScanning) onStopScan() else onStartScan(selectedMode)
                }
            )

            // Right: Flash Toggle
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = onToggleFlash) {
                    Icon(
                        imageVector = if (isFlashOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                        contentDescription = "Flash Toggle",
                        tint = if (isFlashOn) SatyapramanTheme.colors.SignalAmber else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeSwitcher(
    selectedMode: CameraMode,
    onModeSelected: (CameraMode) -> Unit
) {
    Row(
        modifier = Modifier
            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        ModeTab(
            text = "PHOTO",
            isSelected = selectedMode == CameraMode.PHOTO,
            onClick = { onModeSelected(CameraMode.PHOTO) }
        )
        ModeTab(
            text = "VIDEO",
            isSelected = selectedMode == CameraMode.VIDEO,
            onClick = { onModeSelected(CameraMode.VIDEO) }
        )
    }
}

@Composable
private fun ModeTab(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) Color.White.copy(alpha = 0.2f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) SatyapramanTheme.colors.SignalAmber else Color.Gray,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
        )
    }
}

@Composable
private fun ShutterButton(
    mode: CameraMode,
    isScanning: Boolean,
    onClick: () -> Unit
) {
    val innerScale by animateFloatAsState(
        targetValue = if (isScanning) 0.5f else 1f,
        animationSpec = tween(200),
        label = "shutterScale"
    )

    Box(
        modifier = Modifier
            .size(72.dp)
            .border(4.dp, Color.White, CircleShape)
            .padding(8.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        val innerShape = if (mode == CameraMode.VIDEO && isScanning) RoundedCornerShape(8.dp) else CircleShape
        val innerColor = if (mode == CameraMode.VIDEO) SatyapramanTheme.colors.RedAlert else Color.White

        Box(
            modifier = Modifier
                .fillMaxSize()
                .scale(innerScale)
                .clip(innerShape)
                .background(innerColor)
        )
    }
}
