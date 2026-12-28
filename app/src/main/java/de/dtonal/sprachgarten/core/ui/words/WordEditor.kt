package de.dtonal.sprachgarten.core.ui.words

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.ai.AiProvider
import de.dtonal.sprachgarten.core.learner.WordKind
import de.dtonal.sprachgarten.core.learner.WordSuggestionItem
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech

/** What the input form can do; the AI aid only on the user's explicit request (doc-3 E20). */
internal data class WordEditorActions(
    val onQuick: (Boolean) -> Unit,
    val dailyLimit: Int,
    val onSubmit: () -> Unit,
    val onNext: () -> Unit,
    val onDraft: (WordDraft) -> Unit,
    val onSave: () -> Unit,
    val onRevoke: () -> Unit,
    val onAsk: () -> Unit,
    val onChoose: (kind: Boolean, meaning: Boolean) -> Unit,
    val onDismiss: () -> Unit,
    val onSend: () -> Unit,
    val onCancel: () -> Unit,
    val onAccept: (Int) -> Unit,
    val onClose: () -> Unit,
    val onChooseSense: (Int) -> Unit,
    val onSkipSenses: () -> Unit,
)

@Composable
internal fun WordEditor(
    state: SearchState,
    assist: AssistState,
    actions: WordEditorActions,
    modifier: Modifier = Modifier,
) {
    val parts = stringArrayResource(R.array.v_parts)
    val draft = assist.draft
    val change = actions.onDraft
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val correcting = assist.correctionId != null
        if (correcting) {
            Text(stringResource(R.string.v_quick_saved))
            Button(onClick = actions.onNext, enabled = !state.busy) { Text(stringResource(R.string.v_next)) }
        }
        Field(draft.lemma, R.string.v_lemma, { change(draft.copy(lemma = it)) }, enabled = !correcting)
        Field(draft.meaning, R.string.v_meaning, { change(draft.copy(meaning = it)) }, enabled = !correcting)
        if (!correcting) QuickMode(state, assist, actions)
        state.message?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
        Column {
            val title = parts.getOrNull(draft.kind) ?: stringResource(R.string.v_pos)
            OutlinedButton(onClick = { expanded = true }, enabled = !correcting) {
                Text(title)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                parts.forEachIndexed { index, name ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            change(draft.copy(kind = index))
                            expanded = false
                        },
                    )
                }
            }
        }
        if (draft.noun) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = draft.gender == Gender.MASCULINE,
                    onClick = { change(draft.copy(gender = Gender.MASCULINE)) },
                    label = { Text(stringResource(R.string.v_male)) },
                )
                FilterChip(
                    selected = draft.gender == Gender.FEMININE,
                    onClick = { change(draft.copy(gender = Gender.FEMININE)) },
                    label = { Text(stringResource(R.string.v_female)) },
                )
            }
            Field(draft.article, R.string.v_article, { change(draft.copy(article = it)) })
            Text(stringResource(R.string.v_noun))
            Check(draft.noGermanArticle, R.string.v_no_article, { change(draft.copy(noGermanArticle = it)) })
        }
        Field(draft.hint, R.string.v_hint, { change(draft.copy(hint = it)) })
        if (!correcting && !(assist.quick && assist.waiting)) AiAid(state, assist, actions)
        TextButton(onClick = { change(draft.copy(more = !draft.more)) }) { Text(stringResource(R.string.v_more)) }
        if (draft.more) {
            Field(draft.meanings, R.string.v_meanings, { change(draft.copy(meanings = it)) }, single = false)
            Field(draft.variants, R.string.v_variants, { change(draft.copy(variants = it)) }, single = false)
            Text(stringResource(R.string.v_syntax))
            Field(draft.forms, R.string.v_forms, { change(draft.copy(forms = it)) }, single = false)
            Field(draft.examples, R.string.v_examples, { change(draft.copy(examples = it)) }, single = false)
        }
        if (!correcting) Check(draft.reserve, R.string.v_reserve, { change(draft.copy(reserve = it)) })
        Text(
            stringResource(R.string.v_backup),
            style = MaterialTheme.typography.bodySmall,
        )
        if (assist.invalid) {
            Text(stringResource(R.string.v_invalid), color = MaterialTheme.colorScheme.error)
        }
        Button(
            enabled = !state.busy && !assist.waiting,
            onClick = actions.onSave,
        ) { Text(stringResource(if (correcting) R.string.v_correct else R.string.v_save)) }
    }
    assist.preview?.let { preview ->
        AiPreview(
            lemma = preview.lemma,
            german = preview.fromGerman,
            kind = preview.kind?.let { kindName(it, parts) },
            meaning = preview.meaning,
            provider = assist.provider,
            sendKind = assist.sharing.kind,
            sendMeaning = assist.sharing.meaning,
            actions = actions,
        )
    }
}

@Composable
private fun QuickMode(
    state: SearchState,
    assist: AssistState,
    actions: WordEditorActions,
) {
    Column {
        var confirm by remember { mutableStateOf(false) }
        Check(assist.quick, R.string.v_quick, { if (it) confirm = true else actions.onQuick(false) })
        if (confirm) {
            val provider =
                if (assist.provider ==
                    AiProvider.FAKE
                ) {
                    R.string.v_ai_provider_fake
                } else {
                    R.string.v_ai_provider_anthropic
                }
            AlertDialog(
                onDismissRequest = { confirm = false },
                title = { Text(stringResource(R.string.v_quick)) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Text(stringResource(R.string.v_quick_info, stringResource(provider), actions.dailyLimit))
                        Text(stringResource(R.string.v_backup))
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        confirm = false
                        actions.onQuick(true)
                    }) { Text(stringResource(R.string.v_enable)) }
                },
                dismissButton = {
                    TextButton(
                        onClick = { confirm = false },
                    ) { Text(stringResource(R.string.v_ai_cancel)) }
                },
            )
        }
        if (assist.canSubmit && !assist.waiting) {
            Button(
                onClick = actions.onSubmit,
                enabled =
                    !state.busy && (assist.fromGerman || assist.draft.lemma.isNotBlank()),
            ) {
                Text(stringResource(if (assist.fromGerman) R.string.v_translate_save else R.string.v_submit))
            }
        }
        if (assist.quick && assist.waiting) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.v_ai_waiting), Modifier.weight(1f))
                TextButton(onClick = actions.onCancel) { Text(stringResource(R.string.v_ai_cancel)) }
            }
        }
        if (assist.quick) assist.message?.let { Text(stringResource(it)) }
        if (assist.senses.isNotEmpty()) SenseChoice(assist, actions)
        if (assist.missing.isNotEmpty()) {
            val names = assist.missing.map { stringResource(it.label()) }.joinToString(", ")
            Text(stringResource(R.string.v_quick_missing, names), color = MaterialTheme.colorScheme.error)
        }
    }
}

@StringRes
private fun DraftField.label(): Int =
    when (this) {
        DraftField.KIND -> R.string.v_field_kind
        DraftField.ARTICLE -> R.string.v_field_article
        DraftField.MEANING -> R.string.v_field_meaning
        DraftField.GERMAN_ARTICLE -> R.string.v_field_german_article
        DraftField.HINT -> R.string.v_field_hint
        DraftField.OTHER -> R.string.v_field_other
    }

/** The readings of a quick answer by their German meanings; nothing is saved before a choice (SG-105). */
@Composable
private fun SenseChoice(
    assist: AssistState,
    actions: WordEditorActions,
    modifier: Modifier = Modifier,
) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(if (assist.fromGerman) R.string.v_translate_choose else R.string.v_quick_choose),
                style = MaterialTheme.typography.titleMedium,
            )
            assist.senses.forEachIndexed { index, sense ->
                OutlinedButton(onClick = { actions.onChooseSense(index) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth()) {
                        sense.translation?.let { Text(it) }
                        Text(sense.meaning)
                        if (sense.synonyms.isNotEmpty()) {
                            Text(sense.synonyms.joinToString(", "), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            TextButton(onClick = actions.onSkipSenses) { Text(stringResource(R.string.v_quick_choose_self)) }
        }
    }
}

/** Button, waiting state, outcome and suggestions of the AI aid. */
@Composable
private fun AiAid(
    state: SearchState,
    assist: AssistState,
    actions: WordEditorActions,
    modifier: Modifier = Modifier,
) {
    val parts = stringArrayResource(R.array.v_parts)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (assist.waiting) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.v_ai_waiting), Modifier.weight(1f))
                TextButton(onClick = actions.onCancel) { Text(stringResource(R.string.v_ai_cancel)) }
            }
        } else {
            if (assist.sharing.allowed && !assist.fromGerman) {
                Text(stringResource(R.string.v_ai_scope), style = MaterialTheme.typography.bodySmall)
                Check(assist.sharing.kind, R.string.v_ai_kind, { actions.onChoose(it, assist.sharing.meaning) })
                Check(assist.sharing.meaning, R.string.v_ai_meaning, { actions.onChoose(assist.sharing.kind, it) })
                TextButton(onClick = actions.onRevoke) { Text(stringResource(R.string.v_ai_revoke)) }
            }
            OutlinedButton(onClick = actions.onAsk, enabled = !state.busy && assist.senses.isEmpty()) {
                Text(stringResource(if (assist.fromGerman) R.string.v_translate else R.string.v_ai_ask))
            }
        }
        if (!assist.quick) assist.message?.let { Text(stringResource(it), style = MaterialTheme.typography.bodyMedium) }
        if (assist.suggestions.isNotEmpty()) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.v_ai_suggestions), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.v_ai_suggestions_hint), style = MaterialTheme.typography.bodySmall)
                    assist.suggestions.forEachIndexed { index, item ->
                        val taken = index in assist.accepted
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(suggestionText(item, parts), Modifier.weight(1f))
                            TextButton(onClick = { actions.onAccept(index) }, enabled = !taken) {
                                Text(stringResource(if (taken) R.string.v_ai_taken else R.string.v_ai_take))
                            }
                        }
                    }
                    TextButton(onClick = actions.onClose) { Text(stringResource(R.string.v_ai_close)) }
                }
            }
        }
    }
}

/** The preview before granting manual access: provider, the fields to send and the hints (doc-3 E20). */
@Composable
private fun AiPreview(
    lemma: String,
    german: Boolean,
    kind: String?,
    meaning: String?,
    provider: AiProvider?,
    sendKind: Boolean,
    sendMeaning: Boolean,
    actions: WordEditorActions,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = actions.onDismiss,
        title = { Text(stringResource(R.string.v_ai_preview_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val name =
                    when (provider) {
                        AiProvider.FAKE -> R.string.v_ai_provider_fake
                        AiProvider.ANTHROPIC, null -> R.string.v_ai_provider_anthropic
                    }
                Text(stringResource(R.string.v_ai_provider, stringResource(name)))
                Text(stringResource(R.string.v_ai_preview_fields), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(if (german) R.string.v_ai_field_meaning else R.string.v_ai_field_lemma, lemma))
                kind?.let { name ->
                    Check(sendKind, R.string.v_ai_field_kind, { actions.onChoose(it, sendMeaning) }, argument = name)
                }
                meaning?.let { text ->
                    Check(sendMeaning, R.string.v_ai_field_meaning, { actions.onChoose(sendKind, it) }, argument = text)
                }
                Text(
                    stringResource(
                        if (german) R.string.v_translate_hint else R.string.v_ai_preview_hint,
                        actions.dailyLimit,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = { TextButton(onClick = actions.onSend) { Text(stringResource(R.string.v_ai_send)) } },
        dismissButton = { TextButton(onClick = actions.onDismiss) { Text(stringResource(R.string.v_ai_dont_send)) } },
    )
}

@Composable
private fun suggestionText(
    item: WordSuggestionItem,
    parts: Array<String>,
): String =
    when (item) {
        is WordSuggestionItem.Kind -> {
            stringResource(R.string.v_ai_item_kind, kindName(item.kind, parts))
        }

        is WordSuggestionItem.Article -> {
            val gender = stringResource(if (item.gender == Gender.MASCULINE) R.string.v_male else R.string.v_female)
            stringResource(R.string.v_ai_item_article, gender, item.article)
        }

        is WordSuggestionItem.MainMeaning -> {
            stringResource(R.string.v_ai_item_meaning, item.meaning)
        }

        is WordSuggestionItem.FurtherMeaning -> {
            stringResource(R.string.v_ai_item_further, item.meaning)
        }

        is WordSuggestionItem.Form -> {
            stringResource(R.string.v_ai_item_form, item.cell.cell, item.cell.form)
        }

        is WordSuggestionItem.Example -> {
            stringResource(R.string.v_ai_item_example, item.sentence.text, item.sentence.translation)
        }
    }

private fun kindName(
    kind: WordKind,
    parts: Array<String>,
): String = parts[kind.partOfSpeech?.ordinal ?: PartOfSpeech.entries.size]

@Composable
private fun Field(
    value: String,
    label: Int,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    single: Boolean = true,
    enabled: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(stringResource(label)) },
        modifier = modifier.fillMaxWidth(),
        singleLine = single,
        enabled = enabled,
    )
}

@Composable
private fun Check(
    value: Boolean,
    label: Int,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    argument: String? = null,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = value, onCheckedChange = onChange)
        Text(if (argument == null) stringResource(label) else stringResource(label, argument))
    }
}
