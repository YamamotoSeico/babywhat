package com.babywhat.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** 따뜻한 코랄(주색) + 민트(보조색) + 라벤더(강조색). 밤중 수유를 위해 다크 모드도 지원한다. */
private val LightColors = lightColorScheme(
    primary = Color(0xFFC0563E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBD1),
    onPrimaryContainer = Color(0xFF3B0A00),
    secondary = Color(0xFF3F7F70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDEDE2),
    onSecondaryContainer = Color(0xFF00201A),
    tertiary = Color(0xFF6A5BB0),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE7DEFF),
    onTertiaryContainer = Color(0xFF22005D),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF8F5),
    onBackground = Color(0xFF231916),
    surface = Color(0xFFFFF8F5),
    onSurface = Color(0xFF231916),
    surfaceVariant = Color(0xFFF5DED8),
    onSurfaceVariant = Color(0xFF534340),
    outline = Color(0xFF85736F),
    outlineVariant = Color(0xFFD8C2BC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF1EC),
    surfaceContainer = Color(0xFFFCEAE4),
    surfaceContainerHigh = Color(0xFFF6E4DE),
    surfaceContainerHighest = Color(0xFFF1DFD9),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB4A1),
    onPrimary = Color(0xFF5F1604),
    primaryContainer = Color(0xFF7E2B17),
    onPrimaryContainer = Color(0xFFFFDBD1),
    secondary = Color(0xFFA5D0C3),
    onSecondary = Color(0xFF073730),
    secondaryContainer = Color(0xFF244E45),
    onSecondaryContainer = Color(0xFFC1ECDE),
    tertiary = Color(0xFFCBBEFF),
    onTertiary = Color(0xFF33238A),
    tertiaryContainer = Color(0xFF4A3B91),
    onTertiaryContainer = Color(0xFFE7DEFF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1A1210),
    onBackground = Color(0xFFF1DFD9),
    surface = Color(0xFF1A1210),
    onSurface = Color(0xFFF1DFD9),
    surfaceVariant = Color(0xFF534340),
    onSurfaceVariant = Color(0xFFD8C2BC),
    outline = Color(0xFFA08C87),
    outlineVariant = Color(0xFF534340),
    surfaceContainerLowest = Color(0xFF140D0B),
    surfaceContainerLow = Color(0xFF231A18),
    surfaceContainer = Color(0xFF271E1C),
    surfaceContainerHigh = Color(0xFF322826),
    surfaceContainerHighest = Color(0xFF3D3331),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun BabyWhatTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = AppShapes,
        content = content,
    )
}
