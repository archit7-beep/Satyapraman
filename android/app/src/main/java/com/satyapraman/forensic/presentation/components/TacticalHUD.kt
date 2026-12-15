package com.satyapraman.forensic.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.satyapraman.forensic.domain.model.ChemicalReagent
import com.satyapraman.forensic.presentation.theme.SatyapramanTheme

@Composable
fun TacticalHUD(
    selectedReagent: ChemicalReagent?,
    ambientLux: Float,
    devicePitch: Float,
    deviceRoll: Float,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        color = Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Column {
                    Text(
                        text = "ACTIVE REAGENT",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = SatyapramanTheme.colors.TextTertiary,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = selectedReagent?.displayName ?: "NONE SELECTED",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SatyapramanTheme.colors.SignalAmber,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "LUX: ${ambientLux.toInt()} lx",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = SatyapramanTheme.colors.ElectricBlue,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "TILT: P ${devicePitch.toInt()}° / R ${deviceRoll.toInt()}°",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = SatyapramanTheme.colors.TextSecondary,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
