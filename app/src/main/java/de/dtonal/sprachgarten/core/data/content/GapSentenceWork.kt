package de.dtonal.sprachgarten.core.data.content

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import de.dtonal.sprachgarten.core.data.learner.AiRequestOccasion
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Occasions for AI content in the background (doc-12 I4.1). The screens report them; what runs and
 * when is up to the implementation, so the training never waits for it (I9).
 */
fun interface AiContentTrigger {
    fun onOccasion(
        languageTag: String,
        occasion: AiRequestOccasion,
    )
}

/**
 * Starts the background generation of gap sentences (doc-12 I4.1) after a session ends and when the
 * app opens. WorkManager runs it only with a network; the generator itself checks key and limits.
 * Only one run waits at a time: an occasion while another one waits adds nothing (one request per
 * occasion at most).
 */
@Singleton
class GapSentenceScheduler
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : AiContentTrigger {
        override fun onOccasion(
            languageTag: String,
            occasion: AiRequestOccasion,
        ) {
            val request =
                OneTimeWorkRequestBuilder<GapSentenceWorker>()
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .setInputData(workDataOf(KEY_LANGUAGE to languageTag, KEY_OCCASION to occasion.name))
                    .build()
            WorkManager.getInstance(context).enqueueUniqueWork(UNIQUE_NAME, ExistingWorkPolicy.KEEP, request)
        }

        companion object {
            const val UNIQUE_NAME = "gap-sentences"
            internal const val KEY_LANGUAGE = "language"
            internal const val KEY_OCCASION = "occasion"
        }
    }

/**
 * Runs one generation. Always succeeds for WorkManager: a failed request is not retried at once, the
 * next occasion tries again (doc-12 I9).
 */
@HiltWorker
class GapSentenceWorker
    @AssistedInject
    constructor(
        @Assisted context: Context,
        @Assisted params: WorkerParameters,
        private val generator: GapSentenceGenerator,
    ) : CoroutineWorker(context, params) {
        private companion object {
            const val TAG = "GapSentences"
        }

        override suspend fun doWork(): Result {
            val language = inputData.getString(GapSentenceScheduler.KEY_LANGUAGE) ?: return Result.success()
            val occasion =
                inputData
                    .getString(GapSentenceScheduler.KEY_OCCASION)
                    ?.let { name -> AiRequestOccasion.entries.find { it.name == name } }
                    ?: return Result.success()
            val result = generator.generate(language, occasion)
            // Only the outcome, never content or a key (doc-3 E16).
            Log.i(TAG, "Gap sentences on $occasion: $result")
            return Result.success()
        }
    }
