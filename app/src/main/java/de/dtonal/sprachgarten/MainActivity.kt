package de.dtonal.sprachgarten

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dagger.hilt.android.AndroidEntryPoint
import de.dtonal.sprachgarten.core.ui.licenses.LicensesScreen
import de.dtonal.sprachgarten.core.ui.licenses.LicensesViewModel
import de.dtonal.sprachgarten.core.ui.start.StartScreen
import de.dtonal.sprachgarten.core.ui.start.StartViewModel
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val startViewModel: StartViewModel by viewModels()
    private val licensesViewModel: LicensesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SprachgartenTheme {
                // Two screens only, so a flag is enough until the session start (SG-27) needs more.
                var showLicenses by rememberSaveable { mutableStateOf(false) }
                if (showLicenses) {
                    BackHandler { showLicenses = false }
                    val state by licensesViewModel.state.collectAsState()
                    LicensesScreen(
                        state = state,
                        onToggleLibrary = licensesViewModel::toggleLibrary,
                        onBack = { showLicenses = false },
                    )
                } else {
                    val state by startViewModel.state.collectAsState()
                    StartScreen(
                        state = state,
                        onSpeakWord = startViewModel::speakWord,
                        onSpeakSentence = startViewModel::speakSentence,
                        onShowLicenses = { showLicenses = true },
                    )
                }
            }
        }
    }
}
