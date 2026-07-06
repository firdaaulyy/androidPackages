package com.example.simulasi.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset

val HeaderGradient = Brush.linearGradient(
    colors = listOf(GradientBlueStart, GradientGreenEnd),
    start = Offset(0f, 0f),
    end = Offset(1000f, 1000f)
)