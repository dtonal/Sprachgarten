package de.dtonal.sprachgarten.core.ui.photo

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.dtonal.sprachgarten.core.ai.AiError
import de.dtonal.sprachgarten.core.data.content.ArchivedPhotoLesson
import de.dtonal.sprachgarten.core.data.content.PhotoLessonBlock
import de.dtonal.sprachgarten.core.data.content.PhotoLessonResult
import de.dtonal.sprachgarten.core.data.content.PhotoLessonService
import de.dtonal.sprachgarten.core.data.photo.CameraTarget
import de.dtonal.sprachgarten.core.data.photo.PendingPhoto
import de.dtonal.sprachgarten.core.data.photo.PhotoNotice
import de.dtonal.sprachgarten.core.data.photo.PhotoStore
import de.dtonal.sprachgarten.core.ui.LearningLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Where a photo comes from (doc-13 P1 step 3). */
enum class PhotoSource {
    CAMERA,
    GALLERY,
}

/** What the screen is asked to open: the camera app with its target or the photo picker. */
sealed interface PhotoLaunch {
    data class Camera(
        val target: CameraTarget,
    ) : PhotoLaunch

    data object Gallery : PhotoLaunch
}

/** Why no lesson came of a photo (doc-13 P8). */
enum class PhotoProblem {
    /** The photo could not be read, e.g. no image; choose another one. */
    UNREADABLE,

    /** `nothing_found`, or every word failed the check; no retry. */
    NOTHING_FOUND,

    /** `unsuitable` (P9.4); no retry. */
    UNSUITABLE,

    /** No valid answer, also after the automatic retry; "Nochmal versuchen". */
    INVALID_ANSWER,

    /** The network went away during the request; "Nochmal versuchen". */
    NO_CONNECTION,

    /** Time limit, 429 or a server error; "Nochmal versuchen". */
    SERVICE_FAILED,
    ;

    /** The photo is kept so the same one can be sent again. */
    val retry: Boolean get() = this == INVALID_ANSWER || this == NO_CONNECTION || this == SERVICE_FAILED
}

/** The steps of the area "Foto" from choosing a photo to the stored lesson (doc-13 P1 steps 1 to 5). */
sealed interface PhotoStep {
    /** "Foto aufnehmen" and "Aus der Galerie". */
    data object Choose : PhotoStep

    /** The photo is being read and scaled down. */
    data object Preparing : PhotoStep

    /** The photo with "Senden" and "Anderes Foto"; nothing is sent yet. */
    data class Preview(
        val photo: PendingPhoto,
    ) : PhotoStep

    /** The request runs; "Abbrechen" only stops waiting. */
    data object Waiting : PhotoStep

    /** No lesson; [photo] is kept for "Nochmal versuchen" if [PhotoProblem.retry]. */
    data class Problem(
        val problem: PhotoProblem,
        val photo: PendingPhoto? = null,
    ) : PhotoStep

    /** The lesson passed the checks and lies in the archive, not opened yet (the result follows in SG-95.4). */
    data class Done(
        val lesson: ArchivedPhotoLesson,
    ) : PhotoStep
}

/**
 * What the area "Foto" shows.
 *
 * @property block why taking or choosing a photo is disabled now (P8); null if it is possible
 * @property checked the block was asked for at least once; until then both buttons wait
 * @property notice the privacy notice before the first photo is shown (P9.3)
 * @property launch the camera app or the picker to open now; the screen reports back with
 *   [PhotoViewModel.launched]
 */
data class PhotoUiState(
    val block: PhotoLessonBlock? = null,
    val checked: Boolean = false,
    val step: PhotoStep = PhotoStep.Choose,
    val notice: Boolean = false,
    val launch: PhotoLaunch? = null,
)

/**
 * The area "Foto" (doc-13 P1 steps 1 to 5, P8, P9): the notice before the first photo, taking a
 * photo with the camera app or choosing one from the gallery, the preview, sending through
 * [PhotoLessonService] with waiting and cancelling, and the problems of P8.
 *
 * The photo lives only as long as P9.2 allows: [PhotoStore.prepare] deletes the picture of the
 * camera right after scaling it, the copy is deleted after a lesson, after a final problem, with
 * "Anderes Foto" and when the area is left ([leave]). A request the learner stopped waiting for runs
 * on (P1 step 5); its photo goes when it is done.
 */
@HiltViewModel
class PhotoViewModel
    @Inject
    constructor(
        private val lessons: PhotoLessonService,
        private val photos: PhotoStore,
        private val notice: PhotoNotice,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(PhotoUiState())
        val state: StateFlow<PhotoUiState> = mutableState.asStateFlow()

        private var pendingSource: PhotoSource? = null
        private var cameraTarget: CameraTarget? = null

        /** Number of the request whose result is shown; cancelling or a new request moves it on. */
        private var shownRequest = 0

        /** Asks again whether a photo can be sent: key, daily limit and network (P8). */
        fun refresh() {
            viewModelScope.launch {
                val block = lessons.block()
                mutableState.update { it.copy(block = block, checked = true) }
            }
        }

        /** The app came back; the network may have changed (P8). */
        fun onForeground() {
            if (mutableState.value.checked) refresh()
        }

        /** "Foto aufnehmen" or "Aus der Galerie"; first the notice, once per device (P9.3). */
        fun choose(source: PhotoSource) {
            val current = mutableState.value
            if (current.block != null || !current.checked || current.step !is PhotoStep.Choose) return
            if (!notice.acknowledged()) {
                pendingSource = source
                mutableState.update { it.copy(notice = true) }
                return
            }
            open(source)
        }

        /** "Verstanden": the notice does not come again on this device, the chosen source opens. */
        fun acknowledgeNotice() {
            notice.acknowledge()
            mutableState.update { it.copy(notice = false) }
            pendingSource?.let(::open)
            pendingSource = null
        }

        /** The notice was closed without "Verstanden": nothing opens, it comes again next time. */
        fun dismissNotice() {
            pendingSource = null
            mutableState.update { it.copy(notice = false) }
        }

        private fun open(source: PhotoSource) {
            viewModelScope.launch {
                val launch =
                    when (source) {
                        PhotoSource.CAMERA -> PhotoLaunch.Camera(photos.newCameraTarget().also { cameraTarget = it })
                        PhotoSource.GALLERY -> PhotoLaunch.Gallery
                    }
                mutableState.update { it.copy(launch = launch) }
            }
        }

        /** The screen opened [PhotoUiState.launch]. */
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

        /** The picker is back with a photo, or null if none was chosen. */
        fun picked(uri: Uri?) {
            if (uri == null) return
            viewModelScope.launch { prepare(uri, null) }
        }

        private suspend fun prepare(
            uri: Uri,
            target: CameraTarget?,
        ) {
            mutableState.update { it.copy(step = PhotoStep.Preparing) }
            val photo = photos.prepare(uri, target)
            // Left or "Anderes Foto" meanwhile: the copy is not shown, so it goes at once (P9.2).
            if (mutableState.value.step != PhotoStep.Preparing) {
                photo?.let { photos.delete(it) }
                return
            }
            val step = photo?.let(PhotoStep::Preview) ?: PhotoStep.Problem(PhotoProblem.UNREADABLE)
            mutableState.update { it.copy(step = step) }
        }

        /**
         * "Senden" on the preview, or "Nochmal versuchen" with the kept photo: starts the request.
         * Not while a block is known (P8); a block found only by the service keeps the photo and its
         * step, so it can be sent once the block is gone.
         */
        fun send() {
            if (mutableState.value.block != null) return
            val previous = mutableState.value.step
            val photo =
                when (val step = previous) {
                    is PhotoStep.Preview -> step.photo
                    is PhotoStep.Problem -> step.photo?.takeIf { step.problem.retry }
                    else -> null
                } ?: return
            val id = ++shownRequest
            mutableState.update { it.copy(step = PhotoStep.Waiting) }
            viewModelScope.launch {
                var keep = false
                try {
                    val result = lessons.send(LearningLanguage.TAG, photo.image)
                    val shown = id == shownRequest
                    val step = if (result is PhotoLessonResult.Blocked) previous else result.step(photo)
                    keep = shown && (step is PhotoStep.Preview || (step is PhotoStep.Problem && step.photo != null))
                    if (shown) mutableState.update { it.copy(step = step) }
                } finally {
                    if (!keep) photos.delete(photo)
                }
                // The request counted against the daily limit; the key may have been rejected.
                refresh()
            }
        }

        /**
         * "Abbrechen": stops waiting. The request runs on, a lesson that passes lands in the archive
         * unopened, and the photo is deleted when it is done (P1 step 5).
         */
        fun cancel() {
            if (mutableState.value.step !is PhotoStep.Waiting) return
            shownRequest++
            mutableState.update { it.copy(step = PhotoStep.Choose) }
        }

        /** "Anderes Foto", or closing a problem or a stored lesson: the photo goes, back to the choice. */
        fun again() {
            when (val step = mutableState.value.step) {
                is PhotoStep.Waiting -> return cancel()
                is PhotoStep.Preview -> discard(step.photo)
                is PhotoStep.Problem -> step.photo?.let(::discard)
                else -> Unit
            }
            mutableState.update { it.copy(step = PhotoStep.Choose) }
        }

        /** The area is left: stop waiting and delete a photo that is still kept (P9.2). */
        fun leave() {
            if (mutableState.value.step is PhotoStep.Waiting) cancel() else again()
            mutableState.update { it.copy(notice = false, launch = null) }
            pendingSource = null
            cameraTarget?.let { target -> viewModelScope.launch { photos.discard(target) } }
            cameraTarget = null
        }

        override fun onCleared() {
            // The scope is gone; delete what is kept without it. A running request deletes its own photo.
            val kept =
                when (val step = mutableState.value.step) {
                    is PhotoStep.Preview -> step.photo
                    is PhotoStep.Problem -> step.photo
                    else -> null
                }
            if (kept != null) kept.file.delete()
            cameraTarget?.file?.delete()
        }

        private fun discard(photo: PendingPhoto) {
            viewModelScope.launch { photos.delete(photo) }
        }

        private fun PhotoLessonResult.step(photo: PendingPhoto): PhotoStep =
            when (this) {
                is PhotoLessonResult.Ready -> {
                    PhotoStep.Done(lesson)
                }

                // Handled in send: the step before stays.
                is PhotoLessonResult.Blocked -> {
                    PhotoStep.Choose
                }

                PhotoLessonResult.NothingFound, PhotoLessonResult.NoWords -> {
                    PhotoStep.Problem(PhotoProblem.NOTHING_FOUND)
                }

                PhotoLessonResult.Unsuitable -> {
                    PhotoStep.Problem(PhotoProblem.UNSUITABLE)
                }

                PhotoLessonResult.InvalidAnswer -> {
                    PhotoStep.Problem(PhotoProblem.INVALID_ANSWER, photo)
                }

                is PhotoLessonResult.Failed -> {
                    PhotoStep.Problem(
                        if (error == AiError.NO_NETWORK) PhotoProblem.NO_CONNECTION else PhotoProblem.SERVICE_FAILED,
                        photo,
                    )
                }
            }
    }
