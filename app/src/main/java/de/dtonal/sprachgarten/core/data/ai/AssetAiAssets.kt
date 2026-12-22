package de.dtonal.sprachgarten.core.data.ai

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import de.dtonal.sprachgarten.core.ai.AiAssets
import java.io.FileNotFoundException
import javax.inject.Inject

/** Reads the working instructions of the AI functions from the app's assets (doc-12 I5). */
internal class AssetAiAssets
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : AiAssets {
        override fun read(path: String): String? =
            try {
                context.assets
                    .open(path)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
            } catch (_: FileNotFoundException) {
                null
            }
    }
