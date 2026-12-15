package com.satyapraman.forensic.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.satyapraman.forensic.R
import com.satyapraman.forensic.presentation.theme.SatyapramanTheme

@Composable
fun BilateralHeader(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val logoHeight = if (compact) 32.dp else 40.dp

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SatyapramanTheme.colors.DarkNavy
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: NCB Emblem
            Image(
                painter = painterResource(id = R.drawable.ic_ncb_emblem),
                contentDescription = "NCB Emblem",
                modifier = Modifier.height(logoHeight)
            )

            // Center Typography
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            ) {
                Text(
                    text = "MINISTRY OF HOME AFFAIRS • GOVT OF INDIA",
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Medium,
                    color = SatyapramanTheme.colors.TextTertiary,
                    letterSpacing = 0.5.sp,
                    maxLines = 1
                )
                Text(
                    text = "NARCOTICS CONTROL BUREAU",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = SatyapramanTheme.colors.TextPrimary,
                    letterSpacing = 0.5.sp,
                    maxLines = 1
                )
                Text(
                    text = "SATYAPRAMAN FIELD SYSTEM",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SatyapramanTheme.colors.SignalAmber,
                    letterSpacing = 0.5.sp
                )
            }

            // Right: Satyapraman Emblem inside a white square box
            Box(
                modifier = Modifier
                    .size(logoHeight)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_satyapraman_logo),
                    contentDescription = "Satyapraman Emblem",
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
