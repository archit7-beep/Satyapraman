package com.sih26231.narcverify.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Divider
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
import com.sih26231.narcverify.R
import com.sih26231.narcverify.presentation.theme.SatyapramanTheme

@Composable
fun BilateralHeader(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val logoHeight = if (compact) 36.dp else 48.dp

    Column(modifier = modifier.fillMaxWidth()) {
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
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
            ) {
                Text(
                    text = "GOVERNMENT OF INDIA • MINISTRY OF HOME AFFAIRS",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = SatyapramanTheme.colors.TextTertiary,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "NARCOTICS CONTROL BUREAU",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = SatyapramanTheme.colors.TextPrimary,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "SATYAPRAMAN FIELD UNIT",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = SatyapramanTheme.colors.SignalAmber,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }

            // Right: Satyapraman Emblem
            Image(
                painter = painterResource(id = R.drawable.ic_satyapraman_logo),
                contentDescription = "Satyapraman Emblem",
                modifier = Modifier.height(logoHeight)
            )
        }

        // Bottom Divider
        androidx.compose.material3.HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    }
}
