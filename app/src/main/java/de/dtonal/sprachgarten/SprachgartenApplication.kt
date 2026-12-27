package de.dtonal.sprachgarten

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import de.dtonal.sprachgarten.core.data.photo.PhotoStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class SprachgartenApplication :
    Application(),
    Configuration.Provider {
    @Inject lateinit var workerFactory: HiltWorkerFactory

    @Inject lateinit var photos: PhotoStore

    override fun onCreate() {
        super.onCreate()
        // A photo left over, e.g. after a crash, goes on app start (doc-13 P9.2).
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch { photos.clear() }
    }

    /** WorkManager builds the workers through Hilt, e.g. the background generation (SG-78). */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()
}
