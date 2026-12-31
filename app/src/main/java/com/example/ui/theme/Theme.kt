package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ColorShiftLight = androidx.compose.ui.graphics.Color(0xFFF6ECDD)

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = OnTerracotta,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = SaffronSecondary,
    onSecondary = OnSaffron,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = TulsiTertiary,
    onTertiary = OnTulsi,
    tertiaryContainer = TulsiContainer,
    onTertiaryContainer = OnTulsiContainer,
    background = ParchmentBackground,
    onBackground = BanyanInk,
    surface = KhadiSurface,
    onSurface = BanyanInk,
    surfaceVariant = SandstoneSurfaceVariant,
    onSurfaceVariant = EarthGreyText,
    outline = ClayOutline,
    outlineVariant = ClayOutlineVariant,
    error = ErrorCrimson,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    surfaceContainerLowest = KhadiSurface,
    surfaceContainerLow = ParchmentBackground,
    surfaceContainer = ColorShiftLight,
    surfaceContainerHigh = SandstoneSurfaceVariant,
    surfaceContainerHighest = ClayOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaDark,
    onPrimary = OnTerracottaDark,
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = OnTerracottaContainerDark,
    secondary = SaffronDark,
    onSecondary = OnSaffronDark,
    secondaryContainer = SaffronContainerDark,
    onSecondaryContainer = OnSaffronContainerDark,
    tertiary = TulsiDark,
    onTertiary = OnTulsiDark,
    tertiaryContainer = TulsiContainerDark,
    onTertiaryContainer = OnTulsiContainerDark,
    background = BanyanBackgroundDark,
    onBackground = CreamInkDark,
    surface = CloveSurfaceDark,
    onSurface = CreamInkDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = WarmTaupeDark,
    outline = BarkOutlineDark,
    outlineVariant = BarkOutlineVariantDark,
    surfaceContainerLowest = BanyanBackgroundDark,
    surfaceContainerLow = CloveSurfaceDark,
    surfaceContainer = androidx.compose.ui.graphics.Color(0xFF2D2019),
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = BarkOutlineVariantDark
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NashaMuktTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
