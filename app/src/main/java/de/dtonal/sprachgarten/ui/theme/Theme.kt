package de.dtonal.sprachgarten.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

/**
 * Colors of the garden illustrations (doc-9) that the Material color scheme has no slot for. The
 * illustrations are decorative; the information they stand for is always shown as text too.
 */
@Immutable
data class GardenColors(
    val leaf: Color,
    val youngLeaf: Color,
    val soil: Color,
    val blossom: Color,
    val blossomHeart: Color,
)

private val LightGardenColors =
    GardenColors(
        leaf = MossLight,
        youngLeaf = LeafLight,
        soil = SoilLight,
        blossom = BlossomLight,
        blossomHeart = BlossomHeartLight,
    )

private val DarkGardenColors =
    GardenColors(
        leaf = MossDark,
        youngLeaf = LeafDark,
        soil = SoilDark,
        blossom = BlossomDark,
        blossomHeart = BlossomHeartDark,
    )

private val LightColorScheme =
    lightColorScheme(
        primary = MossLight,
        onPrimary = OnMossLight,
        primaryContainer = MossContainerLight,
        onPrimaryContainer = OnMossContainerLight,
        secondary = EarthLight,
        onSecondary = OnEarthLight,
        secondaryContainer = EarthContainerLight,
        onSecondaryContainer = OnEarthContainerLight,
        tertiary = SunLight,
        onTertiary = OnSunLight,
        tertiaryContainer = SunContainerLight,
        onTertiaryContainer = OnSunContainerLight,
        error = ClayLight,
        onError = OnClayLight,
        errorContainer = ClayContainerLight,
        onErrorContainer = OnClayContainerLight,
        background = PaperLight,
        onBackground = InkLight,
        surface = PaperLight,
        onSurface = InkLight,
        surfaceVariant = PaperVariantLight,
        onSurfaceVariant = InkVariantLight,
        surfaceTint = MossLight,
        outline = OutlineLight,
        outlineVariant = OutlineVariantLight,
        surfaceContainerLowest = PaperLowestLight,
        surfaceContainerLow = PaperLowLight,
        surfaceContainer = PaperContainerLight,
        surfaceContainerHigh = PaperHighLight,
        surfaceContainerHighest = PaperHighestLight,
    )

private val DarkColorScheme =
    darkColorScheme(
        primary = MossDark,
        onPrimary = OnMossDark,
        primaryContainer = MossContainerDark,
        onPrimaryContainer = OnMossContainerDark,
        secondary = EarthDark,
        onSecondary = OnEarthDark,
        secondaryContainer = EarthContainerDark,
        onSecondaryContainer = OnEarthContainerDark,
        tertiary = SunDark,
        onTertiary = OnSunDark,
        tertiaryContainer = SunContainerDark,
        onTertiaryContainer = OnSunContainerDark,
        error = ClayDark,
        onError = OnClayDark,
        errorContainer = ClayContainerDark,
        onErrorContainer = OnClayContainerDark,
        background = PaperDark,
        onBackground = InkDark,
        surface = PaperDark,
        onSurface = InkDark,
        surfaceVariant = PaperVariantDark,
        onSurfaceVariant = InkVariantDark,
        surfaceTint = MossDark,
        outline = OutlineDark,
        outlineVariant = OutlineVariantDark,
        surfaceContainerLowest = PaperLowestDark,
        surfaceContainerLow = PaperLowDark,
        surfaceContainer = PaperContainerDark,
        surfaceContainerHigh = PaperHighDark,
        surfaceContainerHighest = PaperHighestDark,
    )

/**
 * The garden look of the app (doc-9). It uses its own palette instead of the dynamic colors of the
 * wallpaper, so the app looks the same on every device and the contrast stays checked.
 */
@Composable
fun SprachgartenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content,
    )
}

/**
 * Access to the garden colors of the current theme. They follow the color scheme of
 * [SprachgartenTheme], so no extra composition local is needed: the dark scheme is the only one with
 * the dark paper as background.
 */
object GardenTheme {
    val colors: GardenColors
        @Composable
        @ReadOnlyComposable
        get() = if (MaterialTheme.colorScheme.background == PaperDark) DarkGardenColors else LightGardenColors
}
