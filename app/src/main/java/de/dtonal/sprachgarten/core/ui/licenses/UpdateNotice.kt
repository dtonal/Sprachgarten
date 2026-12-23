package de.dtonal.sprachgarten.core.ui.licenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.data.app.AppRelease
import de.dtonal.sprachgarten.core.data.app.UpdateNoticeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UpdateNoticeViewModel
    @Inject
    constructor(
        private val notices: UpdateNoticeRepository,
    ) : ViewModel() {
        private val pending = MutableStateFlow<AppRelease?>(null)
        val state = pending.asStateFlow()

        init {
            viewModelScope.launch { pending.value = notices.pending() }
        }

        fun acknowledge() {
            val release = pending.value ?: return
            notices.acknowledge(release.version)
            pending.value = null
        }
    }

@Composable
fun UpdateNotice(
    release: AppRelease,
    onAcknowledge: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(stringResource(R.string.update_title, release.version.name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                release.changes.forEach { change ->
                    Text(stringResource(R.string.release_change, change))
                }
            }
        },
        confirmButton = {
            Button(onClick = onAcknowledge) { Text(stringResource(R.string.update_acknowledge)) }
        },
    )
}
