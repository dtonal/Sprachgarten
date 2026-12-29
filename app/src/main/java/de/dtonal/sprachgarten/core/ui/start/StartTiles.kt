package de.dtonal.sprachgarten.core.ui.start

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.ui.theme.LeafShape

@Composable
internal fun StartTiles(actions: StartActions) {
    val gap = Arrangement.spacedBy(12.dp)
    Column(verticalArrangement = gap) {
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = gap) {
            StartTile(R.string.v_title, R.drawable.ic_start_search, actions.onSearch, Modifier.weight(1f))
            StartTile(R.string.grammar, R.drawable.ic_start_grammar, actions.onRules, Modifier.weight(1f))
        }
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = gap) {
            StartTile(R.string.reading_title, R.drawable.ic_start_reading, actions.onShowReading, Modifier.weight(1f))
            StartTile(R.string.photo_title, R.drawable.ic_start_photo, actions.onShowPhoto, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StartTile(
    @StringRes label: Int,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxHeight().semantics { role = Role.Button },
        shape = LeafShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        ) {
            Icon(painterResource(icon), contentDescription = null)
            Text(stringResource(label), style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        }
    }
}
