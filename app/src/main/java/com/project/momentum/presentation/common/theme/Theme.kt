package com.project.momentum.presentation.common.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.project.momentum.R

enum class MomentumThemeVariant {
    Momentum,
    AndroidSettings
}

@Composable
private fun cobaltColorScheme(): ColorScheme {
    val cobalt = colorResource(R.color.momentum_brand_blue)
    val canvas = colorResource(R.color.momentum_background)
    val panel = colorResource(R.color.momentum_panel)
    return remember(cobalt, canvas, panel) {
        val raised = Color(0xFF30343E)
        val text = Color(0xFFF8F9FB)
        val muted = Color(0xFFB8BEC9)
        val blueContainer = Color(0xFF213577)
        val paleBlue = Color(0xFFDBE2FF)
        val blueInk = Color(0xFF081742)
        val gold = Color(0xFFFFAE00)
        val amberContainer = Color(0xFF503600)
        val paleGold = Color(0xFFFFDFA3)
        val darkAmber = Color(0xFF281900)
        val errorContainer = Color(0xFF552126)
        darkColorScheme(
            primary = cobalt,
            onPrimary = Color.White,
            primaryContainer = blueContainer,
            onPrimaryContainer = paleBlue,
            inversePrimary = Color(0xFF294BC6),
            secondary = panel,
            onSecondary = text,
            secondaryContainer = raised,
            onSecondaryContainer = text,
            tertiary = gold,
            onTertiary = darkAmber,
            tertiaryContainer = amberContainer,
            onTertiaryContainer = paleGold,
            background = canvas,
            onBackground = text,
            surface = canvas,
            onSurface = text,
            surfaceVariant = panel,
            onSurfaceVariant = muted,
            inverseSurface = text,
            inverseOnSurface = canvas,
            error = Color(0xFFFF858A),
            onError = Color(0xFF3C080E),
            errorContainer = errorContainer,
            onErrorContainer = Color(0xFFFFDADD),
            outline = Color(0xFF393D47),
            outlineVariant = Color(0xFF333640),
            scrim = Color.Black,
            surfaceDim = canvas,
            surfaceBright = Color(0xFF3A3E48),
            surfaceContainerLowest = Color(0xFF101216),
            surfaceContainerLow = Color(0xFF1B1E24),
            surfaceContainer = Color(0xFF22252D),
            surfaceContainerHigh = panel,
            surfaceContainerHighest = raised,
            primaryFixed = paleBlue,
            primaryFixedDim = Color(0xFFB3C4FF),
            onPrimaryFixed = blueInk,
            onPrimaryFixedVariant = blueContainer,
            secondaryFixed = Color(0xFFDFE2EA),
            secondaryFixedDim = muted,
            onSecondaryFixed = canvas,
            onSecondaryFixedVariant = raised,
            tertiaryFixed = paleGold,
            tertiaryFixedDim = gold,
            onTertiaryFixed = darkAmber,
            onTertiaryFixedVariant = amberContainer,
        )
    }
}

@Composable
fun MomentumAndroidSettingsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MomentumTheme(darkTheme = darkTheme, themeVariant = MomentumThemeVariant.AndroidSettings, content = content)
}

@Composable
fun MomentumTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    themeVariant: MomentumThemeVariant = MomentumThemeVariant.Momentum,
    content: @Composable () -> Unit,
) {
    val scheme = if (dynamicColor || themeVariant == MomentumThemeVariant.AndroidSettings) {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        cobaltColorScheme()
    }
    MaterialTheme(colorScheme = scheme, typography = AppTypography, content = content)
}

@Composable
internal fun AuthScreenStyle(content: @Composable () -> Unit) {
    MaterialTheme(
        typography = AuthTypography,
        shapes = MaterialTheme.shapes.copy(
            medium = RoundedCornerShape(14.dp),
            large = RoundedCornerShape(17.dp),
        ),
        content = content,
    )
}
