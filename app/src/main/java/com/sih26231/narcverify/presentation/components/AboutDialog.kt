package com.sih26231.narcverify.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sih26231.narcverify.R
import com.sih26231.narcverify.presentation.theme.SatyapramanTheme

@Composable
fun AboutDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ACKNOWLEDGE", color = SatyapramanTheme.colors.ElectricBlue)
            }
        },
        title = {
            Text(
                "SYSTEM COMPLIANCE",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = SatyapramanTheme.colors.TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Dual Logos Side-by-Side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_ncb_emblem),
                        contentDescription = "NCB Emblem",
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.width(24.dp))
                    Image(
                        painter = painterResource(id = R.drawable.ic_satyapraman_logo),
                        contentDescription = "Satyapraman Emblem",
                        modifier = Modifier.size(60.dp)
                    )
                }

                Text(
                    text = "Developed for the Ministry of Home Affairs (MHA) & Narcotics Control Bureau (NCB) under Smart India Hackathon Challenge SIH26231.",
                    fontSize = 12.sp,
                    color = SatyapramanTheme.colors.TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = SatyapramanTheme.colors.DarkNavy,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SatyapramanTheme.colors.BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "STATUTORY COMPLIANCE:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SatyapramanTheme.colors.ElectricBlue,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                        Text(
                            text = "• Section 52A NDPS Act 1985\n• Section 63(4)(c) Bharatiya Sakshya Adhiniyam 2023",
                            fontSize = 11.sp,
                            color = SatyapramanTheme.colors.TextPrimary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        },
        containerColor = SatyapramanTheme.colors.CardSurface,
        titleContentColor = SatyapramanTheme.colors.TextPrimary
    )
}
