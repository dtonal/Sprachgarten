package de.dtonal.sprachgarten

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dagger.hilt.android.AndroidEntryPoint
import de.dtonal.sprachgarten.core.ui.start.StartScreen
import de.dtonal.sprachgarten.core.ui.start.StartViewModel
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val startViewModel: StartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SprachgartenTheme {
                val state by startViewModel.state.collectAsState()
                StartScreen(
                    state = state,
                    onSpeakWord = startViewModel::speakWord,
                    onSpeakSentence = startViewModel::speakSentence,
                )
            }
        }
    }
}
