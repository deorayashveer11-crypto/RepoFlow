package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ShayariDarkColorScheme = darkColorScheme(
    primary = PurpleGlow,
    onPrimary = Color.White,
    primaryContainer = RoyalPurple,
    onPrimaryContainer = Color(0xFFF5EEFF),
    secondary = NeonPink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4D123D),
    onSecondaryContainer = Color(0xFFFFD9EC),
    tertiary = GoldenGlow,
    onTertiary = Color(0xFF261900),
    tertiaryContainer = Color(0xFF3F2B00),
    onTertiaryContainer = GoldSoft,
    background = DarkBackground,
    onBackground = TextOnDark,
    surface = DarkSurface,
    onSurface = TextOnDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark,
    error = Color(0xFFFF6B93),
    onError = Color(0xFF2B0010)
)

private val ShayariLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightSurfaceVariant,
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightPastelPink,
    onSecondaryContainer = Color(0xFF500724),
    tertiary = RoseGoldDeep,
    onTertiary = Color.White,
    tertiaryContainer = LightSkyBlue,
    onTertiaryContainer = Color(0xFF0C4A6E),
    background = LightBackground,
    onBackground = TextOnLight,
    surface = LightSurface,
    onSurface = TextOnLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight,
    error = Color(0xFFDC2626),
    onError = Color.White
)

val ShayariShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun ShayariKingTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ShayariDarkColorScheme else ShayariLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ShayariTypography,
        shapes = ShayariShapes,
        content = content
    )
}
