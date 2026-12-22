package de.dtonal.sprachgarten.core.ui.words

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.model.ExampleSentence
import de.dtonal.sprachgarten.core.model.FormCell
import de.dtonal.sprachgarten.core.model.Gender
import de.dtonal.sprachgarten.core.model.PartOfSpeech
import de.dtonal.sprachgarten.core.model.PersonalWord

@Composable
internal fun WordEditor(
    state: SearchState,
    onSave: (PersonalWord, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val parts = stringArrayResource(R.array.v_parts)
    var selected by rememberSaveable { mutableStateOf(-1) }
    var expanded by remember { mutableStateOf(false) }
    var gender by rememberSaveable { mutableStateOf<Gender?>(null) }
    var noArticle by rememberSaveable { mutableStateOf(false) }
    var reserve by rememberSaveable { mutableStateOf(true) }
    var invalid by rememberSaveable { mutableStateOf(false) }
    var more by rememberSaveable { mutableStateOf(false) }
    var lemma by rememberSaveable { mutableStateOf(state.query.trim()) }
    var meaning by rememberSaveable { mutableStateOf("") }
    var article by rememberSaveable { mutableStateOf("") }
    var hint by rememberSaveable { mutableStateOf("") }
    var meanings by rememberSaveable { mutableStateOf("") }
    var variants by rememberSaveable { mutableStateOf("") }
    var forms by rememberSaveable { mutableStateOf("") }
    var examples by rememberSaveable { mutableStateOf("") }
    val pos = PartOfSpeech.entries.getOrNull(selected)
    val noun = pos == PartOfSpeech.NOUN
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Field(lemma, R.string.v_lemma, { lemma = it })
        Column {
            val title = parts.getOrNull(selected) ?: stringResource(R.string.v_pos)
            OutlinedButton(onClick = { expanded = true }) {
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
                            selected = index
                            expanded = false
                        },
                    )
                }
            }
        }
        if (noun) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = gender == Gender.MASCULINE,
                    onClick = { gender = Gender.MASCULINE },
                    label = { Text(stringResource(R.string.v_male)) },
                )
                FilterChip(
                    selected = gender == Gender.FEMININE,
                    onClick = { gender = Gender.FEMININE },
                    label = { Text(stringResource(R.string.v_female)) },
                )
            }
            Field(article, R.string.v_article, { article = it })
            Text(stringResource(R.string.v_noun))
            Check(noArticle, R.string.v_no_article, { noArticle = it })
        }
        Field(meaning, R.string.v_meaning, { meaning = it })
        Field(hint, R.string.v_hint, { hint = it })
        TextButton(onClick = { more = !more }) { Text(stringResource(R.string.v_more)) }
        if (more) {
            Field(meanings, R.string.v_meanings, { meanings = it }, single = false)
            Field(variants, R.string.v_variants, { variants = it }, single = false)
            Text(stringResource(R.string.v_syntax))
            Field(forms, R.string.v_forms, { forms = it }, single = false)
            Field(examples, R.string.v_examples, { examples = it }, single = false)
        }
        Check(reserve, R.string.v_reserve, { reserve = it })
        Text(
            stringResource(R.string.v_backup),
            style = MaterialTheme.typography.bodySmall,
        )
        if (invalid) {
            Text(stringResource(R.string.v_invalid), color = MaterialTheme.colorScheme.error)
        } else {
            state.message?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
        }
        Button(
            enabled = !state.busy,
            onClick = {
                try {
                    require(selected >= 0)
                    val word =
                        PersonalWord(
                            lemma,
                            pos,
                            listOf(meaning) + meanings.entries(),
                            gender.takeIf { noun },
                            article.takeIf { noun },
                            hint.takeIf { it.isNotBlank() },
                            variants.entries(),
                            forms.entries().map {
                                val (cell, value) = it.fields()
                                FormCell(cell, value, emptySet())
                            },
                            examples.entries().map {
                                val (text, translation) = it.fields()
                                ExampleSentence(text, translation)
                            },
                            !noun || !noArticle,
                        ).validated()
                    invalid = false
                    onSave(word, reserve)
                } catch (_: IllegalArgumentException) {
                    invalid = true
                }
            },
        ) { Text(stringResource(R.string.v_save)) }
    }
}

private fun String.entries() = trim().lines().filter { it.isNotBlank() }

private fun String.fields(): Pair<String, String> {
    require('=' in this)
    return substringBefore('=').trim() to substringAfter('=').trim()
}

@Composable
private fun Field(
    value: String,
    label: Int,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    single: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(stringResource(label)) },
        modifier = modifier.fillMaxWidth(),
        singleLine = single,
    )
}

@Composable
private fun Check(
    value: Boolean,
    label: Int,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = value, onCheckedChange = onChange)
        Text(stringResource(label))
    }
}
