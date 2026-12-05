package de.dtonal.sprachgarten.core.data.licenses

import android.content.Context
import com.mikepenz.aboutlibraries.Libs
import dagger.hilt.android.qualifiers.ApplicationContext
import de.dtonal.sprachgarten.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** A license of a [ThirdPartyLibrary]; [text] is the full license text, if the build found it. */
data class LibraryLicense(
    val name: String,
    val url: String? = null,
    val text: String? = null,
)

/**
 * A library or other third-party code shipped with the app.
 *
 * @property id unique id, for libraries the Maven coordinate without version
 * @property version version shipped, if known
 * @property website link to the project, if known
 */
data class ThirdPartyLibrary(
    val id: String,
    val name: String,
    val version: String? = null,
    val website: String? = null,
    val licenses: List<LibraryLicense> = emptyList(),
)

/** Licenses of the libraries the app ships (SG-32). */
interface LibraryLicenseRepository {
    /** All libraries, sorted by name. */
    suspend fun libraries(): List<ThirdPartyLibrary>
}

/**
 * Reads the library definitions the AboutLibraries Gradle plugin writes into the app resources on
 * every build (`res/raw/aboutlibraries.json`, see `app/build.gradle.kts`). They follow the
 * resolved dependencies, so a new dependency shows up without manual work.
 */
internal class AboutLibrariesLicenseRepository
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
    ) : LibraryLicenseRepository {
        override suspend fun libraries(): List<ThirdPartyLibrary> =
            withContext(Dispatchers.IO) {
                val json =
                    context.resources
                        .openRawResource(R.raw.aboutlibraries)
                        .bufferedReader()
                        .use { it.readText() }
                parseLibraries(json)
            }
    }

/** Maps the JSON written by the AboutLibraries plugin to [ThirdPartyLibrary], sorted by name. */
internal fun parseLibraries(json: String): List<ThirdPartyLibrary> =
    Libs
        .Builder()
        .withJson(json)
        .build()
        .libraries
        .map { library ->
            ThirdPartyLibrary(
                id = library.uniqueId,
                name = library.name,
                version = library.artifactVersion?.takeIf { it.isNotBlank() },
                website = library.website?.takeIf { it.isNotBlank() },
                licenses =
                    library.licenses
                        .map { license ->
                            LibraryLicense(
                                name = license.name,
                                url = license.url?.takeIf { it.isNotBlank() },
                                text = license.licenseContent?.takeIf { it.isNotBlank() },
                            )
                        }.sortedBy { it.name },
            )
        }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER, ThirdPartyLibrary::name).thenBy { it.id })
