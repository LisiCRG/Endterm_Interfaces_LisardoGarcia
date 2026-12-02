package com.dam.showstream.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ShowStreamColors = lightColorScheme(
    primary = Color(0xFF245795),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2EDFB),
    surface = Color.White,
    background = Color(0xFFF6F8FC),
    onSurface = Color(0xFF182C46)
)

@Composable
fun ShowStreamTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ShowStreamColors, content = content)
}
