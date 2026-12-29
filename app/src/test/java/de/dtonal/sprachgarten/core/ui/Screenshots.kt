package de.dtonal.sprachgarten.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme

/** Light and dark look of the app; every screenshot test renders its states in both (SG-150). */
enum class Appearance(
    val darkTheme: Boolean,
) {
    LIGHT(darkTheme = false),
    DARK(darkTheme = true),
}

/**
 * Screenshot tests of Compose screens on the JVM (SG-150). The tests render with Robolectric's native
 * graphics on a fixed phone size in German and compare against the reference images under
 * `app/src/test/screenshots/`. A difference fails `testDebugUnitTest`; `./gradlew recordRoborazziDebug`
 * writes new references (see `app/src/test/screenshots/README.md`).
 */
object Screenshots {
    /** Phone in portrait with the density of most devices; `de` fixes the locale apart from the host. */
    const val DEVICE = "de-w411dp-h891dp-port-xhdpi"

    /**
     * Shows [content] in the theme of [appearance] and compares it with the reference
     * `<screen>/<state>_<appearance>.png`.
     */
    fun ComposeContentTestRule.captureScreen(
        screen: String,
        state: String,
        appearance: Appearance,
        content: @Composable () -> Unit,
    ) {
        setContent { SprachgartenTheme(darkTheme = appearance.darkTheme, content = content) }
        // Roborazzi's default comparison: no pixel may change by more than a small color distance, which
        // allows the slightly different antialiasing of the native graphics on Linux and Windows.
        onRoot().captureRoboImage("src/test/screenshots/$screen/${state}_${appearance.name.lowercase()}.png")
    }
}
