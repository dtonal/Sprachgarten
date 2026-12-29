package de.dtonal.sprachgarten

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dagger.hilt.android.AndroidEntryPoint
import de.dtonal.sprachgarten.core.data.app.TrainingEffects
import de.dtonal.sprachgarten.core.data.photo.PhotoMode
import de.dtonal.sprachgarten.core.ui.ai.AiSettingsActions
import de.dtonal.sprachgarten.core.ui.ai.AiSettingsScreen
import de.dtonal.sprachgarten.core.ui.ai.AiSettingsViewModel
import de.dtonal.sprachgarten.core.ui.anki.AnkiReviewActions
import de.dtonal.sprachgarten.core.ui.anki.AnkiReviewScreen
import de.dtonal.sprachgarten.core.ui.anki.AnkiReviewViewModel
import de.dtonal.sprachgarten.core.ui.anki.AnkiSettingsActions
import de.dtonal.sprachgarten.core.ui.anki.AnkiSettingsScreen
import de.dtonal.sprachgarten.core.ui.anki.AnkiSettingsViewModel
import de.dtonal.sprachgarten.core.ui.appearance.AppearanceViewModel
import de.dtonal.sprachgarten.core.ui.garden.GardenScreen
import de.dtonal.sprachgarten.core.ui.garden.GardenViewModel
import de.dtonal.sprachgarten.core.ui.licenses.LicensesScreen
import de.dtonal.sprachgarten.core.ui.licenses.LicensesViewModel
import de.dtonal.sprachgarten.core.ui.licenses.UpdateNotice
import de.dtonal.sprachgarten.core.ui.licenses.UpdateNoticeViewModel
import de.dtonal.sprachgarten.core.ui.photo.PhotoActions
import de.dtonal.sprachgarten.core.ui.photo.PhotoLessonList
import de.dtonal.sprachgarten.core.ui.photo.PhotoLessonsActions
import de.dtonal.sprachgarten.core.ui.photo.PhotoLessonsViewModel
import de.dtonal.sprachgarten.core.ui.photo.PhotoModeSwitch
import de.dtonal.sprachgarten.core.ui.photo.PhotoPracticeActions
import de.dtonal.sprachgarten.core.ui.photo.PhotoPracticeScreen
import de.dtonal.sprachgarten.core.ui.photo.PhotoPracticeViewModel
import de.dtonal.sprachgarten.core.ui.photo.PhotoReviewScreen
import de.dtonal.sprachgarten.core.ui.photo.PhotoScreen
import de.dtonal.sprachgarten.core.ui.photo.PhotoStep
import de.dtonal.sprachgarten.core.ui.photo.PhotoViewModel
import de.dtonal.sprachgarten.core.ui.photo.TextReaderActions
import de.dtonal.sprachgarten.core.ui.photo.TextReaderScreen
import de.dtonal.sprachgarten.core.ui.photo.TextReaderViewModel
import de.dtonal.sprachgarten.core.ui.photo.TextReadingActions
import de.dtonal.sprachgarten.core.ui.photo.TextReadingScreen
import de.dtonal.sprachgarten.core.ui.photo.TextReadingViewModel
import de.dtonal.sprachgarten.core.ui.reading.ListeningActions
import de.dtonal.sprachgarten.core.ui.reading.ReadingActions
import de.dtonal.sprachgarten.core.ui.reading.ReadingScreen
import de.dtonal.sprachgarten.core.ui.reading.ReadingViewModel
import de.dtonal.sprachgarten.core.ui.start.StartActions
import de.dtonal.sprachgarten.core.ui.start.StartScreen
import de.dtonal.sprachgarten.core.ui.start.StartViewModel
import de.dtonal.sprachgarten.core.ui.training.EffectsViewModel
import de.dtonal.sprachgarten.core.ui.training.TrainingActions
import de.dtonal.sprachgarten.core.ui.training.TrainingScreen
import de.dtonal.sprachgarten.core.ui.training.TrainingUiState
import de.dtonal.sprachgarten.core.ui.training.TrainingViewModel
import de.dtonal.sprachgarten.core.ui.words.LexiconWishesActions
import de.dtonal.sprachgarten.core.ui.words.LexiconWishesScreen
import de.dtonal.sprachgarten.core.ui.words.LexiconWishesViewModel
import de.dtonal.sprachgarten.core.ui.words.SearchScreen
import de.dtonal.sprachgarten.core.ui.words.SearchViewModel
import de.dtonal.sprachgarten.core.ui.words.WordDraft
import de.dtonal.sprachgarten.core.ui.words.WordEditorActions
import de.dtonal.sprachgarten.core.ui.words.WordsScreen
import de.dtonal.sprachgarten.core.ui.words.WordsViewModel
import de.dtonal.sprachgarten.ui.theme.SprachgartenTheme
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val updateNotice: UpdateNoticeViewModel by viewModels()
    private val startViewModel: StartViewModel by viewModels()
    private val licensesViewModel: LicensesViewModel by viewModels()
    private val trainingViewModel: TrainingViewModel by viewModels()
    private val searchViewModel: SearchViewModel by viewModels()
    private val wordsViewModel: WordsViewModel by viewModels()
    private val wishesViewModel: LexiconWishesViewModel by viewModels()
    private val aiSettingsViewModel: AiSettingsViewModel by viewModels()
    private val ankiSettingsViewModel: AnkiSettingsViewModel by viewModels()
    private val ankiReviewViewModel: AnkiReviewViewModel by viewModels()
    private val readingViewModel: ReadingViewModel by viewModels()
    private val photoViewModel: PhotoViewModel by viewModels()
    private val photoLessonsViewModel: PhotoLessonsViewModel by viewModels()
    private val photoPracticeViewModel: PhotoPracticeViewModel by viewModels()
    private val textReadingViewModel: TextReadingViewModel by viewModels()
    private val textReaderViewModel: TextReaderViewModel by viewModels()
    private val effectsViewModel: EffectsViewModel by viewModels()
    private val appearanceViewModel: AppearanceViewModel by viewModels()
    private val gardenViewModel: GardenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Created now, so the garden is loaded before the first swipe (SG-109).
        gardenViewModel.state
        setContent {
            val storedEffects by effectsViewModel.effects.collectAsState()
            val soundsAvailable by effectsViewModel.soundsAvailable.collectAsState()
            val effects = storedEffects ?: TrainingEffects(animations = false, sounds = false)
            val themeMode by appearanceViewModel.mode.collectAsState()
            val darkTheme = themeMode.isDark(systemDark = isSystemInDarkTheme())
            // The bar icons follow the chosen appearance, not the device (SG-104).
            DisposableEffect(darkTheme) {
                val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            SprachgartenTheme(darkTheme = darkTheme) {
                val release by updateNotice.state.collectAsState()
                release?.let { UpdateNotice(it, updateNotice::acknowledge) }
                var showSearch by rememberSaveable { mutableStateOf(false) }
                var showLicenses by rememberSaveable { mutableStateOf(false) }
                var showWords by rememberSaveable { mutableStateOf(false) }
                var showWishes by rememberSaveable { mutableStateOf(false) }
                var showAiSettings by rememberSaveable { mutableStateOf(false) }
                var showAnkiSettings by rememberSaveable { mutableStateOf(false) }
                var showAnkiReview by rememberSaveable { mutableStateOf(false) }
                var showReading by rememberSaveable { mutableStateOf(false) }
                var showPhoto by rememberSaveable { mutableStateOf(false) }
                val training by trainingViewModel.state.collectAsState()
                // Start screen and garden view side by side (SG-109); kept while other screens are open.
                val pages = rememberPagerState(pageCount = { HOME_PAGES })
                val scope = rememberCoroutineScope()
                when {
                    training != TrainingUiState.Idle -> {
                        val viewModel = trainingViewModel
                        // Back on the start screen the progress includes the session just ended.
                        val close = {
                            viewModel.close()
                            startViewModel.refreshProgress()
                        }
                        BackHandler {
                            if (training is TrainingUiState.Finished ||
                                training is TrainingUiState.Rules
                            ) {
                                close()
                            } else {
                                viewModel.end()
                            }
                        }
                        TrainingScreen(
                            state = training,
                            effects = effects,
                            actions =
                                TrainingActions(
                                    onChoose = viewModel::choose,
                                    onIntroduce = viewModel::introduce,
                                    onExample = viewModel::readExample,
                                    onReadWord = viewModel::readWord,
                                    onKnownAlready = viewModel::knownAlready,
                                    onSubmit = viewModel::submit,
                                    onNext = viewModel::next,
                                    onReport = viewModel::report,
                                    onReadAloud = viewModel::readAloud,
                                    onEnd = viewModel::end,
                                    onClose = close,
                                    onSetSoundOff = viewModel::setSoundOff,
                                    onPauseWord = viewModel::pauseWord,
                                    onBlockWord = viewModel::blockWord,
                                    pauseDurationsDays = viewModel.pauseDurationsDays,
                                ),
                        )
                    }

                    showLicenses -> {
                        BackHandler { showLicenses = false }
                        val state by licensesViewModel.state.collectAsState()
                        LicensesScreen(
                            state = state,
                            onToggleLibrary = licensesViewModel::toggleLibrary,
                            onBack = { showLicenses = false },
                        )
                    }

                    showAiSettings -> {
                        BackHandler { showAiSettings = false }
                        LaunchedEffect(Unit) { aiSettingsViewModel.refresh() }
                        val state by aiSettingsViewModel.state.collectAsState()
                        AiSettingsScreen(
                            state = state,
                            actions =
                                AiSettingsActions(
                                    onSaveKey = aiSettingsViewModel::saveKey,
                                    onRemoveKey = aiSettingsViewModel::removeKey,
                                    onTestConnection = aiSettingsViewModel::testConnection,
                                    onBack = { showAiSettings = false },
                                ),
                        )
                    }

                    // The form for own words opens above the review list (SG-81.3).
                    showAnkiReview && !showSearch -> {
                        BackHandler { showAnkiReview = false }
                        // Read again each time the list is shown: a note may have been linked meanwhile.
                        LaunchedEffect(Unit) { ankiReviewViewModel.refresh() }
                        val state by ankiReviewViewModel.state.collectAsState()
                        AnkiReviewScreen(
                            state = state,
                            actions =
                                AnkiReviewActions(
                                    onSwap = ankiReviewViewModel::swap,
                                    onChoose = ankiReviewViewModel::choose,
                                    onOwnWord = { guid ->
                                        ankiReviewViewModel.item(guid)?.let { item ->
                                            searchViewModel.takeOverPhotoWord(
                                                WordDraft.fromAnki(item.spanish, item.german),
                                            ) { id ->
                                                ankiReviewViewModel.ownWordSaved(guid, id)
                                            }
                                            showSearch = true
                                        }
                                    },
                                    onSkip = ankiReviewViewModel::skip,
                                    onBack = { showAnkiReview = false },
                                ),
                        )
                    }

                    showAnkiSettings -> {
                        val closeAnki = {
                            ankiSettingsViewModel.close()
                            showAnkiSettings = false
                        }
                        BackHandler(onBack = closeAnki)
                        // Checked each time the settings open: AnkiDroid may have been installed or updated.
                        LaunchedEffect(Unit) { ankiSettingsViewModel.open() }
                        val state by ankiSettingsViewModel.state.collectAsState()
                        AnkiSettingsScreen(
                            state = state,
                            actions =
                                AnkiSettingsActions(
                                    onSetEnabled = ankiSettingsViewModel::setEnabled,
                                    onRequestPermission = ankiSettingsViewModel::requestPermission,
                                    onPermissionAnswered = ankiSettingsViewModel::permissionAnswered,
                                    onChooseDeck = ankiSettingsViewModel::setDeckChosen,
                                    onImport = ankiSettingsViewModel::importNow,
                                    onBack = closeAnki,
                                ),
                        )
                    }

                    showReading -> {
                        val model = readingViewModel
                        val state by model.state.collectAsState()
                        // Loaded each time the area is shown: progress, key, network and archive may have changed.
                        LaunchedEffect(Unit) { model.refresh() }
                        val back = {
                            model.cancelRequest()
                            showReading = false
                        }
                        BackHandler { if (state.open != null) model.close() else back() }
                        ReadingScreen(
                            state = state,
                            actions =
                                ReadingActions(
                                    onNewStory = model::newStory,
                                    onCancelRequest = model::cancelRequest,
                                    onOpen = model::open,
                                    onClose = model::close,
                                    onBack = back,
                                    onTapWord = model::tapWord,
                                    onDismissWord = model::dismissWord,
                                    onToggleTranslation = model::toggleTranslation,
                                    onReadAloud = model::readAloud,
                                    onScrolledToEnd = model::scrolledToEnd,
                                    onAnswer = model::answer,
                                    onStartReport = model::startReport,
                                    onCancelReport = model::cancelReport,
                                    onReport = model::report,
                                    onListen = { id -> model.open(id, listen = true) },
                                    onStartListening = model::startListening,
                                    listening =
                                        ListeningActions(
                                            onPrevious = model::previousSentence,
                                            onRepeat = model::repeatSentence,
                                            onNext = model::nextSentence,
                                            onToggleSlow = model::toggleSlow,
                                            onReveal = model::reveal,
                                        ),
                                ),
                        )
                    }

                    // The form for own words opens above the result of a photo lesson (doc-13 P4.3).
                    showPhoto && !showSearch -> {
                        val model = photoViewModel
                        val lessonsModel = photoLessonsViewModel
                        val state by model.state.collectAsState()
                        val lessonsState by lessonsModel.state.collectAsState()
                        val practiceModel = photoPracticeViewModel
                        val practiceState by practiceModel.state.collectAsState()
                        val readingModel = textReadingViewModel
                        val readingState by readingModel.state.collectAsState()
                        val readerModel = textReaderViewModel
                        val readerState by readerModel.state.collectAsState()
                        // Asked each time the area is shown: key, daily limit and network may have changed (doc-13 P8),
                        // and an own word may have been saved for the open result.
                        LaunchedEffect(Unit) {
                            model.refresh()
                            lessonsModel.refresh()
                            readingModel.refresh()
                            // The list offers "Erst hören" only with a voice (doc-15 T4.4).
                            readerModel.checkSpeech()
                        }
                        // A new reading text opens in the reading view (doc-15 T1 step 6).
                        LaunchedEffect(readingState.opening) {
                            val id = readingState.opening ?: return@LaunchedEffect
                            readingModel.openingShown()
                            readerModel.open(id)
                        }
                        // "Als eigenes Wort übernehmen" opens the form, filled from the text (doc-15 T5.3).
                        LaunchedEffect(readerState.ownWord) {
                            val request = readerState.ownWord ?: return@LaunchedEffect
                            readerModel.ownWordShown()
                            val word = request.word
                            val draft =
                                WordDraft.fromFinding(
                                    word.lemma,
                                    word.partOfSpeech,
                                    word.gender,
                                    word.meaning,
                                    word.example,
                                )
                            searchViewModel.takeOverPhotoWord(draft) { id -> readerModel.ownWordSaved(request, id) }
                            showSearch = true
                        }
                        // A new lesson opens with its result (doc-13 P1 step 6).
                        LaunchedEffect(state.step) {
                            (state.step as? PhotoStep.Done)?.let {
                                lessonsModel.open(it.lesson.id)
                                model.again()
                            }
                        }
                        LaunchedEffect(lessonsState.ownWord) {
                            val request = lessonsState.ownWord ?: return@LaunchedEffect
                            lessonsModel.ownWordShown()
                            val draft =
                                WordDraft.fromFinding(
                                    request.lemma,
                                    request.partOfSpeech,
                                    request.gender,
                                    request.meaning,
                                    request.sentence,
                                )
                            searchViewModel.takeOverPhotoWord(draft) { id ->
                                lessonsModel.ownWordSaved(request.lessonId, request.number, id)
                            }
                            showSearch = true
                        }
                        // "Übungen starten" begins the practice from the beginning (doc-13 P7.3).
                        LaunchedEffect(lessonsState.practice) {
                            val lessonId = lessonsState.practice ?: return@LaunchedEffect
                            lessonsModel.practiceShown()
                            practiceModel.start(lessonId)
                        }
                        // Leaving the area deletes a photo still kept (doc-13 P9.2).
                        val back = {
                            model.leave()
                            readingModel.leave()
                            readerModel.close()
                            readerModel.goneShown()
                            showPhoto = false
                        }
                        // The switch of the mode; leaving one mode deletes a photo it still keeps (doc-15 T1).
                        val modeSwitch: @Composable () -> Unit = {
                            PhotoModeSwitch(readingState.mode, onSelect = { mode ->
                                if (mode == PhotoMode.READING) model.leave() else readingModel.leave()
                                readerModel.goneShown()
                                readingModel.setMode(mode)
                            })
                        }
                        val lessonActions =
                            remember(lessonsModel) {
                                PhotoLessonsActions(
                                    onOpen = lessonsModel::open,
                                    onClose = lessonsModel::close,
                                    onDismissMessage = lessonsModel::dismissMessage,
                                    onPractised = lessonsModel::setPractised,
                                    onReserve = lessonsModel::setReserve,
                                    onCollect = lessonsModel::setCollect,
                                    onChoose = lessonsModel::choose,
                                    onOwnWord = lessonsModel::takeOverOwnWord,
                                    onStartPractice = lessonsModel::startPractice,
                                    onLater = lessonsModel::later,
                                    onToggleTranslation = lessonsModel::toggleTranslation,
                                    onReadAloud = lessonsModel::readAloud,
                                    onTapWord = lessonsModel::tapWord,
                                    onDismissWord = lessonsModel::dismissWord,
                                    onReportLesson = lessonsModel::reportLesson,
                                )
                            }
                        val practiceActions =
                            remember(practiceModel, model, lessonsModel) {
                                PhotoPracticeActions(
                                    onChoose = practiceModel::choose,
                                    onSubmit = practiceModel::submit,
                                    onNext = practiceModel::next,
                                    onReadAloud = practiceModel::readAloud,
                                    onReport = practiceModel::report,
                                    // Key, daily limit and network may have changed meanwhile (doc-13 P8).
                                    onClose = {
                                        practiceModel.close()
                                        model.refresh()
                                        lessonsModel.refresh()
                                    },
                                )
                            }
                        val open = lessonsState.open
                        val openText = readerState.open
                        if (readingState.mode == PhotoMode.READING && openText != null) {
                            val closeText = {
                                readerModel.close()
                                readingModel.refresh()
                            }
                            BackHandler(onBack = closeText)
                            TextReaderScreen(
                                open = openText,
                                state = readerState,
                                actions =
                                    TextReaderActions(
                                        onClose = closeText,
                                        onToggleTranslation = readerModel::toggleTranslation,
                                        onToggleAll = readerModel::toggleAll,
                                        onTapWord = readerModel::tapWord,
                                        onDismissWord = readerModel::dismissWord,
                                        onAct = readerModel::act,
                                        onOwnWord = readerModel::takeOverOwn,
                                        onOwnWordSuggestion = readerModel::takeOverOwnSuggestion,
                                        onReadAloud = readerModel::readAloud,
                                        onScrolledToEnd = readerModel::scrolledToEnd,
                                        onStartReport = readerModel::startReport,
                                        onCancelReport = readerModel::cancelReport,
                                        onReport = readerModel::report,
                                        onStartDelete = readerModel::startDelete,
                                        onCancelDelete = readerModel::cancelDelete,
                                        onDelete = { readerModel.delete { readingModel.refresh() } },
                                        onStartListening = readerModel::startListening,
                                        listening =
                                            ListeningActions(
                                                onPrevious = readerModel::previousSentence,
                                                onRepeat = readerModel::repeatSentence,
                                                onNext = readerModel::nextSentence,
                                                onToggleSlow = readerModel::toggleSlow,
                                                onReveal = readerModel::reveal,
                                            ),
                                    ),
                            )
                        } else if (readingState.mode == PhotoMode.READING) {
                            BackHandler(onBack = back)
                            TextReadingScreen(
                                state = readingState,
                                actions =
                                    TextReadingActions(
                                        onChoose = readingModel::choose,
                                        onAcknowledgeNotice = readingModel::acknowledgeNotice,
                                        onDismissNotice = readingModel::dismissNotice,
                                        onLaunched = readingModel::launched,
                                        onCaptured = readingModel::captured,
                                        onPicked = readingModel::picked,
                                        onPasted = readingModel::pasted,
                                        onEditText = readingModel::editText,
                                        onSend = readingModel::send,
                                        onCancel = readingModel::cancel,
                                        onAgain = readingModel::again,
                                        onOpen = { id ->
                                            readerModel.goneShown()
                                            readerModel.open(id)
                                        },
                                        onDelete = readingModel::delete,
                                        onBack = back,
                                        onListen = { id ->
                                            readerModel.goneShown()
                                            readerModel.open(id, listen = true)
                                        },
                                    ),
                                locale = readerState.locale,
                                speech = readerState.speech,
                                gone = readerState.gone,
                                header = modeSwitch,
                            )
                        } else if (practiceState.lessonId != null) {
                            BackHandler(onBack = practiceActions.onClose)
                            PhotoPracticeScreen(state = practiceState, actions = practiceActions)
                        } else if (open != null) {
                            BackHandler(onBack = lessonsModel::close)
                            PhotoReviewScreen(open = open, actions = lessonActions)
                        } else {
                            BackHandler(onBack = back)
                            PhotoScreen(
                                state = state,
                                actions =
                                    PhotoActions(
                                        onChoose = model::choose,
                                        onAcknowledgeNotice = model::acknowledgeNotice,
                                        onDismissNotice = model::dismissNotice,
                                        onLaunched = model::launched,
                                        onCaptured = model::captured,
                                        onPicked = model::picked,
                                        onSend = model::send,
                                        onCancel = model::cancel,
                                        onAgain = model::again,
                                        onBack = back,
                                    ),
                                header = modeSwitch,
                            ) {
                                PhotoLessonList(state = lessonsState, actions = lessonActions)
                            }
                        }
                    }

                    showSearch -> {
                        val model = searchViewModel
                        val state by model.state.collectAsState()
                        LaunchedEffect(model) { model.refresh() }
                        val back: () -> Unit = { if (state.editing) model.edit(false) else showSearch = false }
                        BackHandler(onBack = back)
                        val assistState by model.assist.state.collectAsState()
                        val assist = model.assist
                        val editorActions =
                            remember(model) {
                                WordEditorActions(
                                    onDraft = { if (!model.state.value.busy) assist.update(it) },
                                    onQuick = model::setQuick,
                                    dailyLimit = model.dailyLimit,
                                    onSubmit = { if (!model.state.value.busy) assist.submit() },
                                    onNext = { assist.start("") },
                                    onSave = model::save,
                                    onAsk = assist::ask,
                                    onRevoke = assist::revoke,
                                    onChoose = assist::choose,
                                    onDismiss = assist::dismiss,
                                    onSend = assist::send,
                                    onCancel = assist::cancel,
                                    onAccept = assist::accept,
                                    onClose = assist::close,
                                    onChooseSense = { if (!model.state.value.busy) assist.chooseSense(it) },
                                    onSkipSenses = assist::skipSenses,
                                )
                            }
                        SearchScreen(state, assistState, model::search, model::edit, model::toggle, editorActions, back)
                    }

                    showWishes -> {
                        BackHandler { showWishes = false }
                        // Loaded each time the list is shown: an own word may have been taken over meanwhile.
                        LaunchedEffect(Unit) { wishesViewModel.refresh() }
                        val state by wishesViewModel.state.collectAsState()
                        LexiconWishesScreen(
                            state = state,
                            actions =
                                LexiconWishesActions(
                                    onDelete = wishesViewModel::delete,
                                    onTakeOver = { wish ->
                                        searchViewModel.takeOver(wish)
                                        showSearch = true
                                    },
                                    onExport = wishesViewModel::export,
                                    onConsumeShare = wishesViewModel::consumeShare,
                                    onBack = { showWishes = false },
                                ),
                        )
                    }

                    showWords -> {
                        BackHandler { showWords = false }
                        // Loaded each time the overview is shown, so it includes the sessions since,
                        // also when the screen comes back after the process was killed.
                        LaunchedEffect(Unit) { wordsViewModel.refresh() }
                        val state by wordsViewModel.state.collectAsState()
                        WordsScreen(
                            state = state,
                            onSelectWord = wordsViewModel::selectWord,
                            onSelectFilter = wordsViewModel::selectFilter,
                            onRelease = wordsViewModel::release,
                            onBack = { showWords = false },
                            onShowWishes = { showWishes = true },
                        )
                    }

                    else -> {
                        val toPage: (Int) -> Unit = { page -> scope.launch { pages.animateScrollToPage(page) } }
                        BackHandler(enabled = pages.currentPage == GARDEN_PAGE) { toPage(START_PAGE) }
                        // Counted each time the garden comes into view, so it shows what has grown since.
                        LaunchedEffect(pages.settledPage) {
                            if (pages.settledPage ==
                                GARDEN_PAGE
                            ) {
                                gardenViewModel.open()
                            }
                        }
                        HorizontalPager(state = pages) { page ->
                            if (page == GARDEN_PAGE) {
                                val garden by gardenViewModel.state.collectAsState()
                                GardenScreen(
                                    state = garden,
                                    animations = effects.animations,
                                    onBack = { toPage(START_PAGE) },
                                )
                            } else {
                                val state by startViewModel.state.collectAsState()
                                StartScreen(
                                    state = state,
                                    themeMode = themeMode,
                                    effects = effects,
                                    soundsAvailable = soundsAvailable,
                                    effectsLoaded = storedEffects != null,
                                    onEffectsChange = effectsViewModel::select,
                                    actions =
                                        StartActions(
                                            onSelectBudget = startViewModel::selectBudget,
                                            onSetSoundOff = startViewModel::setSoundOff,
                                            onStartSession = { trainingViewModel.start(state.selectedBudgetMinutes) },
                                            onShowWords = { showWords = true },
                                            onSearch = { showSearch = true },
                                            onRules = trainingViewModel::showRules,
                                            onShowLicenses = { showLicenses = true },
                                            onShowAiSettings = { showAiSettings = true },
                                            onShowAnkiSettings = { showAnkiSettings = true },
                                            onShowAnkiReview = { showAnkiReview = true },
                                            onShowReading = { showReading = true },
                                            onShowPhoto = { showPhoto = true },
                                            onSelectThemeMode = appearanceViewModel::select,
                                            onShowGarden = { toPage(GARDEN_PAGE) },
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Only time in the foreground counts for the session (doc-8 S1, S6). A voice may have been
    // installed or removed in the settings meanwhile, so both screens check it again (SG-37).
    override fun onStart() {
        super.onStart()
        startViewModel.onForeground()
        trainingViewModel.onForeground()
        readingViewModel.onForeground()
        photoViewModel.onForeground()
        textReadingViewModel.onForeground()
        textReaderViewModel.onForeground()
        ankiSettingsViewModel.onForeground()
    }

    override fun onStop() {
        trainingViewModel.onBackground()
        readingViewModel.onBackground()
        textReaderViewModel.onBackground()
        super.onStop()
    }
}

private const val START_PAGE = 0
private const val GARDEN_PAGE = 1
private const val HOME_PAGES = 2
