package de.dtonal.sprachgarten.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

// Headings in the serif font of the system (Noto Serif on Android), like the labels in a herbarium;
// running text stays in the sans-serif system font for legibility (doc-9). Both ship with Android,
// so the app neither bundles nor downloads a font.
private val Heading = FontFamily.Serif
private val defaults = Typography()

private fun TextStyle.asHeading(weight: FontWeight = FontWeight.Medium) =
    copy(fontFamily = Heading, fontWeight = weight)

val Typography =
    Typography(
        displayLarge = defaults.displayLarge.asHeading(FontWeight.Normal),
        displayMedium = defaults.displayMedium.asHeading(FontWeight.Normal),
        displaySmall = defaults.displaySmall.asHeading(FontWeight.Normal),
        headlineLarge = defaults.headlineLarge.asHeading(),
        headlineMedium = defaults.headlineMedium.asHeading(),
        headlineSmall = defaults.headlineSmall.asHeading(),
        titleLarge = defaults.titleLarge.asHeading(),
        titleMedium = defaults.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        titleSmall = defaults.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    )
