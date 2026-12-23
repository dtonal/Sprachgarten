package de.dtonal.sprachgarten.core.ui.licenses

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.dtonal.sprachgarten.R
import de.dtonal.sprachgarten.core.data.app.AppVersion
import de.dtonal.sprachgarten.core.data.licenses.LibraryLicense
import de.dtonal.sprachgarten.core.data.licenses.ThirdPartyLibrary
import de.dtonal.sprachgarten.core.model.LexiconSource
import de.dtonal.sprachgarten.core.ui.garden.Sprout
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import java.util.Locale

/**
 * About the app: versions of the app and the lexicon (SG-52), sources of the lexicon data and
 * licenses of the shipped libraries (SG-32). The licenses of the lexicon sources require naming
 * them wherever the data is passed on (doc-6).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicensesScreen(
    state: LicensesUiState,
    onToggleLibrary: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.licenses_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.navigate_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = 24.dp,
                    end = 24.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!state.loading) {
                versionSection(state.appVersion, state.lexiconVersion)
                if (state.releases.isNotEmpty()) {
                    item(key = "releases") { ReleaseHistory(state) }
                }
                lexiconSection(state.lexiconSources)
                librarySection(state.libraries, state.expandedLibraryId, onToggleLibrary)
            }
        }
    }
}

private fun LazyListScope.versionSection(
    appVersion: AppVersion?,
    lexiconVersion: Int?,
) {
    item(key = "version-heading") {
        SectionHeading(
            title = stringResource(R.string.licenses_version_heading),
            intro = stringResource(R.string.licenses_version_intro),
        )
    }
    item(key = "version") {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            appVersion?.let {
                Text(
                    text = stringResource(R.string.licenses_app_version, it.name, it.code),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            lexiconVersion?.let {
                Text(
                    text = stringResource(R.string.licenses_lexicon_version, it),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun ReleaseHistory(state: LicensesUiState) {
    var visible by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { visible = !visible }) {
            Text(stringResource(if (visible) R.string.releases_close else R.string.releases_open))
        }
        if (visible) {
            state.releases.forEach { release ->
                var expanded by rememberSaveable(release.version.code) {
                    mutableStateOf(release.version == state.appVersion)
                }
                HorizontalDivider()
                TextButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(R.string.release_title, release.version.name, release.date),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(stringResource(if (expanded) R.string.release_hide else R.string.release_show))
                }
                if (expanded) {
                    release.changes.forEach { change ->
                        Text(
                            stringResource(R.string.release_change, change),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}

private fun LazyListScope.lexiconSection(groups: List<LexiconSourceGroup>) {
    item(key = "lexicon-heading") {
        SectionHeading(
            title = stringResource(R.string.licenses_lexicon_heading),
            intro = stringResource(R.string.licenses_lexicon_intro),
            modifier = Modifier.padding(top = 16.dp),
        )
    }
    if (groups.isEmpty()) {
        item(key = "lexicon-none") {
            Text(
                text = stringResource(R.string.licenses_lexicon_none),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
    groups.forEach { group ->
        item(key = "lexicon-${group.language}") {
            Text(
                text = remember(group.language) { languageName(group.language) },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        items(group.sources, key = { "lexicon-${it.language}-${it.name}" }) { source ->
            LexiconSourceItem(source)
        }
    }
}

private fun LazyListScope.librarySection(
    libraries: List<ThirdPartyLibrary>,
    expandedLibraryId: String?,
    onToggleLibrary: (String) -> Unit,
) {
    item(key = "libraries-heading") {
        SectionHeading(
            title = stringResource(R.string.licenses_libraries_heading),
            intro = stringResource(R.string.licenses_libraries_intro),
            modifier = Modifier.padding(top = 16.dp),
        )
    }
    if (libraries.isEmpty()) {
        item(key = "libraries-none") {
            Text(
                text = stringResource(R.string.licenses_libraries_none),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
    items(libraries, key = { "library-${it.id}" }) { library ->
        LibraryItem(
            library = library,
            expanded = library.id == expandedLibraryId,
            onToggle = { onToggleLibrary(library.id) },
        )
    }
}

@Composable
private fun SectionHeading(
    title: String,
    intro: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Sprout(size = 28.dp)
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        Text(text = intro, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun LexiconSourceItem(
    source: LexiconSource,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = source.name, style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.licenses_license, source.license),
            style = MaterialTheme.typography.bodyMedium,
        )
        source.url?.let { LinkText(url = it) }
        source.citation?.let {
            Text(
                text = stringResource(R.string.licenses_citation, it),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun LibraryItem(
    library: ThirdPartyLibrary,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val licenseNames =
        library.licenses
            .joinToString { it.name }
            .ifEmpty { stringResource(R.string.licenses_library_license_unknown) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        HorizontalDivider()
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(
                        onClickLabel =
                            stringResource(
                                if (expanded) R.string.licenses_hide_text else R.string.licenses_show_text,
                            ),
                        role = Role.Button,
                        onClick = onToggle,
                    ).padding(vertical = 4.dp),
        ) {
            Text(
                text =
                    library.version?.let { stringResource(R.string.licenses_library_version, library.name, it) }
                        ?: library.name,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(text = licenseNames, style = MaterialTheme.typography.bodyMedium)
        }
        if (expanded) {
            library.website?.let { LinkText(url = it) }
            library.licenses.forEach { LicenseText(it) }
        }
    }
}

@Composable
private fun LicenseText(
    license: LibraryLicense,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        license.url?.let { LinkText(url = it) }
        Text(
            text = license.text ?: stringResource(R.string.licenses_library_text_missing, license.name),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/** [url] as a link that opens in the browser; the app itself has no internet access. */
@Composable
private fun LinkText(
    url: String,
    modifier: Modifier = Modifier,
) {
    val linkColor = MaterialTheme.colorScheme.primary
    val text =
        remember(url, linkColor) {
            buildAnnotatedString {
                withLink(
                    LinkAnnotation.Url(
                        url = url,
                        styles =
                            TextLinkStyles(
                                SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline),
                            ),
                    ),
                ) { append(url) }
            }
        }
    Text(text = text, modifier = modifier, style = MaterialTheme.typography.bodyMedium)
}

/** Name of the exchange-format language code [language] in the device language. */
private fun languageName(language: String): String =
    Locale.forLanguageTag(language).getDisplayLanguage(Locale.getDefault()).ifEmpty { language }

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LicensesScreenPreview() {
    SprachgartenTheme {
        LicensesScreen(
            state =
                LicensesUiState(
                    loading = false,
                    appVersion = AppVersion(name = "1.2", code = 3),
                    lexiconVersion = 2,
                    lexiconSources =
                        listOf(
                            LexiconSourceGroup(
                                language = "es",
                                sources =
                                    listOf(
                                        LexiconSource(
                                            language = "es",
                                            name = "ELELex",
                                            license = "CC BY-NC-SA 4.0",
                                            url = "https://cental.uclouvain.be/cefrlex/elelex/download/",
                                            citation = "ELELex, CEFRLex-Projekt, CENTAL, UCLouvain",
                                        ),
                                    ),
                            ),
                        ),
                    libraries =
                        listOf(
                            ThirdPartyLibrary(
                                id = "open-spaced-repetition:py-fsrs",
                                name = "py-fsrs",
                                version = "6.3.4",
                                licenses = listOf(LibraryLicense("MIT License", text = "MIT License …")),
                            ),
                        ),
                    expandedLibraryId = "open-spaced-repetition:py-fsrs",
                ),
            onToggleLibrary = {},
            onBack = {},
        )
    }
}
