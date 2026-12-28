package de.dtonal.sprachgarten.core.ui.photo

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.data.content.ArchivedReadingText
import de.dtonal.sprachgarten.core.data.content.TextReadingBlock
import de.dtonal.sprachgarten.core.data.content.TextReadingResult
import de.dtonal.sprachgarten.core.data.content.TextReadingService
import de.dtonal.sprachgarten.core.data.photo.CameraTarget
import de.dtonal.sprachgarten.core.data.photo.PendingPhoto
import de.dtonal.sprachgarten.core.data.photo.PhotoMode
import de.dtonal.sprachgarten.core.data.photo.PhotoStore
import de.dtonal.sprachgarten.core.data.photo.TextReadingPreferences
import de.dtonal.sprachgarten.core.learner.PastedTextScrubber
import de.dtonal.sprachgarten.core.learner.ReadingPlaceholders
import de.dtonal.sprachgarten.core.learner.ReadingRules
import de.dtonal.sprachgarten.core.ui.LearningLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Where a reading text comes from (doc-15 T1 step 3); sharing from other apps follows in SG-116. */
enum class ReadingInputSource {
    CAMERA,
    GALLERY,
    PASTE,
}

/** What the screen is asked to open: the camera app, the photo picker or the clipboard. */
sealed interface ReadingLaunch {
    data class Camera(
        val target: CameraTarget,
    ) : ReadingLaunch

    data object Gallery : ReadingLaunch

    /** Read the clipboard, only now that Person A tapped "Text einfügen" (T10). */
    data object Clipboard : ReadingLaunch
}

/** Why no reading text came of an image or a text (doc-15 T7). */
enum class ReadingProblem {
    /** The image could not be read; choose another one. */
    UNREADABLE,

    /** `nothing_found`, or no sentence passed the check; no retry. */
    NOTHING_FOUND,

    /** `unsuitable` (T6.1); no retry. */
    UNSUITABLE,

    /** No valid answer, also after the automatic retry; "Nochmal versuchen". */
    INVALID_ANSWER,

    /** The network went away during the request; "Nochmal versuchen". */
    NO_CONNECTION,

    /** Time limit, 429 or a server error; "Nochmal versuchen". */
    SERVICE_FAILED,
    ;

    /** The image or text is kept so it can be sent again. */
    val retry: Boolean get() = this == INVALID_ANSWER || this == NO_CONNECTION || this == SERVICE_FAILED
}

/** The image or the text on its way to the service. */
sealed interface ReadingInput {
    data class Image(
        val photo: PendingPhoto,
    ) : ReadingInput

    /** Pasted text after the replacement of T6.2. */
    data class Text(
        val text: String,
    ) : ReadingInput
}

/** The steps of "Text lesen" from choosing a source to the stored text (doc-15 T1 steps 3 to 5). */
sealed interface TextReadingStep {
    /** The sources and the list of reading texts. */
    data object Choose : TextReadingStep

    /** The image is being read and scaled down. */
    data object Preparing : TextReadingStep

    /** The image with "Text lesen" and "Anderes Foto"; nothing is sent yet. */
    data class Preview(
        val photo: PendingPhoto,
    ) : TextReadingStep

    /**
     * The field of "Text einfügen" with "Text lesen" and "Abbrechen" (T1 step 4).
     *
     * @property text the content after the replacement of e-mail addresses and phone numbers (T6.2)
     */
    data class Paste(
        val text: String,
        val maxChars: Int,
    ) : TextReadingStep {
        val chars: Int get() = text.length

        /** Placeholders the app put in for e-mail addresses and phone numbers. */
        val replacements: Int get() = REPLACED.findAll(text).count()

        val tooLong: Boolean get() = chars > maxChars

        val canSend: Boolean get() = text.isNotBlank() && !tooLong

        private companion object {
            val REPLACED =
                Regex(
                    listOf(ReadingPlaceholders.EMAIL, ReadingPlaceholders.PHONE).joinToString("|") { Regex.escape(it) },
                )
        }
    }

    /** The request runs; "Abbrechen" only stops waiting. */
    data object Waiting : TextReadingStep

    /** No reading text; [input] is kept for "Nochmal versuchen" if [ReadingProblem.retry]. */
    data class Problem(
        val problem: ReadingProblem,
        val input: ReadingInput? = null,
        val fromText: Boolean = false,
    ) : TextReadingStep
}

/**
 * What the mode "Text lesen" of the area "Foto" shows (doc-15 T1).
 *
 * @property mode the mode chosen last, kept on the device (T1 step 1)
 * @property block why the sources are disabled now (T7); null if sending is possible
 * @property checked the block was asked for at least once; until then the sources wait
 * @property notice the notice before the first reading text (T6.4) is shown
 * @property texts the reading texts, opened last first (T8); null until loaded
 * @property opening a text that passed the checks, to open in the reading view now; the screen
 *   reports back with [TextReadingViewModel.openingShown]
 */
data class TextReadingUiState(
    val mode: PhotoMode = PhotoMode.LESSONS,
    val block: TextReadingBlock? = null,
    val checked: Boolean = false,
    val step: TextReadingStep = TextReadingStep.Choose,
    val notice: Boolean = false,
    val launch: ReadingLaunch? = null,
    val texts: List<ArchivedReadingText>? = null,
    val opening: String? = null,
)

/**
 * The mode "Text lesen" up to the stored text (doc-15 T1 steps 1 to 5, T6.4, T7, T8): the switch
 * of the mode, the notice before the first text, photo, gallery and pasted text, the preview, waiting
 * and cancelling, the problems of T7 and the list of reading texts with deleting. The reading view
 * is [TextReaderViewModel].
 *
 * The image lives only as long as T6.3 allows, like in [PhotoViewModel]: [TextReadingService]
 * deletes the picture of the camera right after scaling it and the copy after a final result; a
 * kept copy goes with "Anderes Foto", "Abbrechen" on a problem and when the area is left ([leave]).
 * The pasted raw text is never stored (T6.3).
 */
@HiltViewModel
class TextReadingViewModel
    @Inject
    constructor(
        private val texts: TextReadingService,
        private val photos: PhotoStore,
        private val preferences: TextReadingPreferences,
        private val rules: ReadingRules,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(TextReadingUiState(mode = preferences.mode()))
        val state: StateFlow<TextReadingUiState> = mutableState.asStateFlow()

        private var pendingSource: ReadingInputSource? = null
        private var cameraTarget: CameraTarget? = null

        /** Number of the request whose result is shown; cancelling or a new request moves it on. */
        private var shownRequest = 0

        /** Asks again whether something can be sent (T7) and loads the list, also without network (T8). */
        fun refresh() {
            viewModelScope.launch {
                val block = texts.block()
                val list = texts.texts(LearningLanguage.TAG)
                mutableState.update { it.copy(block = block, checked = true, texts = list) }
            }
        }

        /** The app came back; the network may have changed (T7). */
        fun onForeground() {
            if (mutableState.value.checked) refresh()
        }

        /** The switch at the top of the area; the device keeps the choice (T1 step 1). */
        fun setMode(mode: PhotoMode) {
            if (mode == mutableState.value.mode) return
            preferences.setMode(mode)
            mutableState.update { it.copy(mode = mode) }
            if (mode == PhotoMode.READING) refresh()
        }

        /** "Foto aufnehmen", "Aus der Galerie" or "Text einfügen"; first the notice, once per device (T6.4). */
        fun choose(source: ReadingInputSource) {
            val current = mutableState.value
            if (current.block != null || !current.checked || current.step !is TextReadingStep.Choose) return
            if (!preferences.noticeAcknowledged()) {
                pendingSource = source
                mutableState.update { it.copy(notice = true) }
                return
            }
            open(source)
        }

        /** "Verstanden": the notice does not come again on this device, the chosen source opens. */
        fun acknowledgeNotice() {
            preferences.acknowledgeNotice()
            mutableState.update { it.copy(notice = false) }
            pendingSource?.let(::open)
            pendingSource = null
        }

        /** The notice was closed without "Verstanden": nothing opens, it comes again next time. */
        fun dismissNotice() {
            pendingSource = null
            mutableState.update { it.copy(notice = false) }
        }

        private fun open(source: ReadingInputSource) {
            viewModelScope.launch {
                val launch =
                    when (source) {
                        ReadingInputSource.CAMERA -> {
                            ReadingLaunch.Camera(photos.newCameraTarget().also { cameraTarget = it })
                        }

                        ReadingInputSource.GALLERY -> {
                            ReadingLaunch.Gallery
                        }

                        ReadingInputSource.PASTE -> {
                            ReadingLaunch.Clipboard
                        }
                    }
                mutableState.update { it.copy(launch = launch) }
            }
        }

        /** The screen opened [TextReadingUiState.launch]. */
        fun launched() {
            mutableState.update { it.copy(launch = null) }
        }

        /** The camera app is back; [taken] if it wrote a photo. */
        fun captured(taken: Boolean) {
            val target = cameraTarget ?: return
            cameraTarget = null
            viewModelScope.launch {
                if (taken) prepare(target.uri, target) else photos.discard(target)
            }
        }

        /** The picker is back with an image, or null if none was chosen. */
        fun picked(uri: Uri?) {
            if (uri == null) return
            viewModelScope.launch { prepare(uri, null) }
        }

        /** The clipboard was read for "Text einfügen": its text, or null if there was none (T1 step 3). */
        fun pasted(clipboard: String?) {
            if (mutableState.value.step !is TextReadingStep.Choose) return
            mutableState.update {
                it.copy(step = TextReadingStep.Paste(scrub(clipboard.orEmpty()), rules.readingMaxPastedChars))
            }
        }

        /**
         * Person A changed the field; e-mail addresses and phone numbers are replaced as soon as they
         * are complete (T6.2). The word being typed, after the last space, stays as it is, so an
         * address is not cut off half-way. A replacement in front of it only counts if the whole text
         * gives the same one: a phone number typed in groups is replaced once it is complete, never
         * group by group with a rest left over. "Text lesen" replaces what is left ([send]).
         */
        fun editText(text: String) {
            val step = mutableState.value.step as? TextReadingStep.Paste ?: return
            val typing = openTail(text)
            val done = scrub(text.substring(0, typing))
            val shown = if (scrub(text).startsWith(done)) done + text.substring(typing) else text
            mutableState.update { it.copy(step = step.copy(text = shown)) }
        }

        /**
         * Where the part still being typed starts: the last word, and in front of it every group of
         * digits at the end, which may still grow into a longer phone number.
         */
        private fun openTail(text: String): Int {
            var start = text.indexOfLast(Char::isWhitespace) + 1
            val last = text.substring(start)
            if (last.isNotEmpty() && !NUMBER_GROUP.matches(last)) return start
            while (true) {
                val before = text.substring(0, start).trimEnd()
                val group = before.substring(before.indexOfLast(Char::isWhitespace) + 1)
                if (group.isEmpty() || !NUMBER_GROUP.matches(group)) return start
                start = before.length - group.length
            }
        }

        private fun scrub(text: String): String = PastedTextScrubber.scrub(text).text

        private suspend fun prepare(
            uri: Uri,
            target: CameraTarget?,
        ) {
            mutableState.update { it.copy(step = TextReadingStep.Preparing) }
            val photo = texts.prepareImage(uri, target)
            // Left or "Anderes Foto" meanwhile: the copy is not shown, so it goes at once (T6.3).
            if (mutableState.value.step != TextReadingStep.Preparing) {
                photo?.let { texts.discardImage(it) }
                return
            }
            val step = photo?.let(TextReadingStep::Preview) ?: TextReadingStep.Problem(ReadingProblem.UNREADABLE)
            mutableState.update { it.copy(step = step) }
        }

        /**
         * "Text lesen" on the preview or the field, or "Nochmal versuchen" with the kept input:
         * starts the request. Not while a block is known (T7); a block found only by the service
         * keeps the input and its step, so it can be sent once the block is gone.
         */
        fun send() {
            if (mutableState.value.block != null) return
            val previous = mutableState.value.step
            val input =
                when (val step = previous) {
                    is TextReadingStep.Preview -> {
                        ReadingInput.Image(step.photo)
                    }

                    is TextReadingStep.Paste -> {
                        // Nothing goes out that the field did not show replaced first (T6.2).
                        val scrubbed = scrub(step.text)
                        if (scrubbed != step.text) {
                            mutableState.update { it.copy(step = step.copy(text = scrubbed)) }
                            return
                        }
                        if (step.canSend) ReadingInput.Text(step.text) else null
                    }

                    is TextReadingStep.Problem -> {
                        step.input?.takeIf { step.problem.retry }
                    }

                    else -> {
                        null
                    }
                } ?: return
            val id = ++shownRequest
            mutableState.update { it.copy(step = TextReadingStep.Waiting) }
            viewModelScope.launch {
                val result =
                    when (input) {
                        is ReadingInput.Image -> texts.sendImage(LearningLanguage.TAG, input.photo)
                        is ReadingInput.Text -> texts.sendText(LearningLanguage.TAG, input.text)
                    }
                val shown = id == shownRequest
                if (shown) {
                    val step = result.step(input, previous)
                    mutableState.update {
                        it.copy(
                            step = step,
                            opening = (result as? TextReadingResult.Ready)?.text?.id,
                        )
                    }
                } else if (input is ReadingInput.Image && result.keepsInput) {
                    // Nobody waits for it any more: the kept copy goes (T6.3).
                    texts.discardImage(input.photo)
                }
                // The request counted against the daily limit; the key may have been rejected.
                refresh()
            }
        }

        /** The text of [TextReadingUiState.opening] is open in the reading view. */
        fun openingShown() {
            mutableState.update { it.copy(opening = null) }
        }

        /**
         * "Abbrechen" while waiting: stops waiting. The request runs on, a text that passes lands in
         * the list unopened, and the image is deleted when it is done (T1 step 5).
         */
        fun cancel() {
            if (mutableState.value.step !is TextReadingStep.Waiting) return
            shownRequest++
            mutableState.update { it.copy(step = TextReadingStep.Choose) }
            refresh()
        }

        /** "Anderes Foto", "Abbrechen" on the field or closing a problem: the input goes, back to the choice. */
        fun again() {
            when (val step = mutableState.value.step) {
                is TextReadingStep.Waiting -> return cancel()
                is TextReadingStep.Preview -> discard(step.photo)
                is TextReadingStep.Problem -> (step.input as? ReadingInput.Image)?.let { discard(it.photo) }
                else -> Unit
            }
            mutableState.update { it.copy(step = TextReadingStep.Choose) }
        }

        /** "Löschen" in the list: the text goes at once, reservations, wishes and own words stay (T8). */
        fun delete(id: String) {
            viewModelScope.launch {
                texts.delete(id)
                refresh()
            }
        }

        /** The area is left or the mode switched: stop waiting and delete an image that is still kept (T6.3). */
        fun leave() {
            if (mutableState.value.step is TextReadingStep.Waiting) cancel() else again()
            mutableState.update { it.copy(notice = false, launch = null) }
            pendingSource = null
            cameraTarget?.let { target -> viewModelScope.launch { photos.discard(target) } }
            cameraTarget = null
        }

        override fun onCleared() {
            // The scope is gone; delete what is kept without it. A running request deletes its own image.
            val kept =
                when (val step = mutableState.value.step) {
                    is TextReadingStep.Preview -> step.photo
                    is TextReadingStep.Problem -> (step.input as? ReadingInput.Image)?.photo
                    else -> null
                }
            kept?.file?.delete()
            cameraTarget?.file?.delete()
        }

        private fun discard(photo: PendingPhoto) {
            viewModelScope.launch { texts.discardImage(photo) }
        }

        private fun TextReadingResult.step(
            input: ReadingInput,
            previous: TextReadingStep,
        ): TextReadingStep {
            val fromText = input is ReadingInput.Text
            return when (this) {
                is TextReadingResult.Ready -> {
                    TextReadingStep.Choose
                }

                // Nothing was sent: the preview or the field stays, the block shows why (T7).
                is TextReadingResult.Blocked, is TextReadingResult.TooLong -> {
                    previous
                }

                TextReadingResult.NothingFound, TextReadingResult.NoSentences -> {
                    TextReadingStep.Problem(ReadingProblem.NOTHING_FOUND, fromText = fromText)
                }

                TextReadingResult.Unsuitable -> {
                    TextReadingStep.Problem(ReadingProblem.UNSUITABLE, fromText = fromText)
                }

                TextReadingResult.InvalidAnswer -> {
                    TextReadingStep.Problem(ReadingProblem.INVALID_ANSWER, input, fromText)
                }

                is TextReadingResult.Failed -> {
                    TextReadingStep.Problem(
                        if (error ==
                            AiError.NO_NETWORK
                        ) {
                            ReadingProblem.NO_CONNECTION
                        } else {
                            ReadingProblem.SERVICE_FAILED
                        },
                        input,
                        fromText,
                    )
                }
            }
        }
    }

/** A word that may be part of a phone number typed in groups: only digits and their separators. */
private val NUMBER_GROUP = Regex("[+(]?[0-9][0-9()./-]*")
