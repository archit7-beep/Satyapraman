package com.sih26231.narcverify.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sih26231.narcverify.R

@Composable
fun SatyapramanLogo(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    Image(
        painter = painterResource(id = R.drawable.ic_satyapraman_logo),
        contentDescription = "Satyapraman Logo",
        modifier = modifier.size(size)
    )
}
