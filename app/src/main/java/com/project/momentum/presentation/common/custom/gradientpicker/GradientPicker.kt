package com.project.momentum.presentation.common.custom.gradientpicker

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Brush
import kotlin.random.Random

object GradientPicker {
    fun pick(scheme: ColorScheme, seed: Int): Brush {
        val random = Random(seed)
        val stops = listOf(
            scheme.primary,
            scheme.primaryContainer,
            scheme.primaryFixedDim,
            scheme.secondaryContainer,
            scheme.tertiary,
            scheme.tertiaryContainer,
        ).shuffled(random).take(2)
        return if (random.nextBoolean()) Brush.linearGradient(stops) else Brush.horizontalGradient(stops)
    }
}
