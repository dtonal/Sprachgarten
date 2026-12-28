package de.dtonal.sprachgarten.core.ui.garden

import android.animation.ValueAnimator
import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.data.app.GardenVisit
import de.dtonal.sprachgarten.ui.theme.LeafShape
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import java.time.LocalDateTime

/**
 * The garden view next to the start screen (SG-109): the whole vocabulary as a cottage garden,
 * with the counts, the plants they make up and the next goal as text. [animations] is the setting
 * "Gartenanimationen"; with it off, or with animations off in the system, nothing moves.
 */
@Composable
fun GardenScreen(
    state: GardenUiState,
    animations: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // "Remove animations" in the accessibility settings sets the animator scale to 0.
    val motion = animations && remember { ValueAnimator.areAnimatorsEnabled() }
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.start_progress_heading),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                TextButton(onClick = onBack) { Text(stringResource(R.string.garden_back)) }
            }
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(MaterialTheme.shapes.large),
            ) {
                state.view?.let {
                    GardenScene(
                        view = it,
                        visit = state.visit,
                        motion = motion,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            state.view?.let { GardenFacts(it) }
        }
    }
}

/** The garden as text: both counts, what they make up, the news since the last visit and the next goal. */
@Composable
private fun GardenFacts(
    view: GardenView,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = LeafShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Figure(
                    view.mastered,
                    stringResource(R.string.start_progress_mastered),
                    { Blossom(size = 24.dp) },
                    Modifier.weight(1f),
                )
                Figure(view.inTraining, stringResource(R.string.start_progress_in_training), {
                    Sprout(size = 24.dp)
                }, Modifier.weight(1f))
            }
            if (view.counts.isEmpty) {
                Text(stringResource(R.string.garden_empty), style = MaterialTheme.typography.bodyMedium)
            } else {
                Text(plantsText(view.counts), style = MaterialTheme.typography.titleSmall)
            }
            if (!view.news.isEmpty) {
                Text(
                    text = stringResource(R.string.garden_news, newsText(view.news)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            val next = view.nextGoal
            Text(
                text =
                    if (next == null) {
                        stringResource(R.string.garden_all_milestones)
                    } else {
                        val remaining = next.words - view.mastered
                        stringResource(
                            R.string.garden_next_goal,
                            milestoneName(next),
                            pluralStringResource(R.plurals.garden_next_remaining, remaining, remaining),
                        )
                    },
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.garden_rule),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Figure(
    count: Int,
    label: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Column {
            Text(count.toString(), style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** E.g. "2 Obstbäume · 1 Busch · 17 Blumen · 24 Knospen"; stages without plants are left out. */
@Composable
private fun plantsText(counts: GardenCounts): String {
    val parts =
        PlantTier.entries.filter { counts[it] > 0 }.map { tier ->
            pluralStringResource(tierPlural(tier), counts[tier], counts[tier])
        }
    return parts.joinToString(stringResource(R.string.garden_parts_separator))
}

@Composable
private fun newsText(news: GardenNews): String {
    val parts =
        PlantTier.entries.filter { news.plants[it] > 0 }.map { tier ->
            pluralStringResource(tierPlural(tier), news.plants[tier], news.plants[tier])
        } + news.milestones.map { milestoneName(it) }
    return parts.joinToString(stringResource(R.string.garden_parts_separator))
}

private fun tierPlural(tier: PlantTier) =
    when (tier) {
        PlantTier.BIG_TREE -> R.plurals.garden_big_trees
        PlantTier.FRUIT_TREE -> R.plurals.garden_fruit_trees
        PlantTier.BUSH -> R.plurals.garden_bushes
        PlantTier.FLOWER -> R.plurals.garden_flowers
        PlantTier.BUD -> R.plurals.garden_buds
    }

@Composable
private fun milestoneName(milestone: Milestone) =
    stringResource(
        when (milestone) {
            Milestone.POND -> R.string.garden_milestone_pond
            Milestone.ROSE_ARCH -> R.string.garden_milestone_rose_arch
            Milestone.FOUNTAIN -> R.string.garden_milestone_fountain
            Milestone.GREENHOUSE -> R.string.garden_milestone_greenhouse
            Milestone.WALL -> R.string.garden_milestone_wall
        },
    )

@Preview(showBackground = true, heightDp = 800)
@Preview(showBackground = true, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GardenScreenPreview() {
    SprachgartenTheme {
        GardenScreen(
            state =
                GardenUiState(
                    view =
                        gardenView(
                            seed = 7L,
                            current = GardenVisit(mastered = 437, inTraining = 24),
                            last = GardenVisit(mastered = 430, inTraining = 20),
                            now = LocalDateTime.of(2026, 6, 20, 12, 0),
                            trainedToday = true,
                        ),
                ),
            animations = false,
            onBack = {},
        )
    }
}
