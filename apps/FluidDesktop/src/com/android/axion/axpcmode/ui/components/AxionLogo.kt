package com.android.axion.axpcmode.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.android.axion.axpcmode.R

@Composable
fun AxionLogo(modifier: Modifier = Modifier) {
    Image(painterResource(R.drawable.ic_axion_logo), "Fluid Desktop", modifier)
}
