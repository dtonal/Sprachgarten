package de.dtonal.sprachgarten.core.data.app

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

/**
 * Version of the installed app (SG-52), as set in `app/build.gradle.kts`.
 *
 * @property name `versionName`, the version the change log names (CHANGELOG.md)
 * @property code `versionCode`, raised for every APK that goes to a device
 */
data class AppVersion(
    val name: String,
    val code: Long,
)

/** Reads the version of the installed app. */
interface AppVersionRepository {
    fun appVersion(): AppVersion

    suspend fun releases(): List<AppRelease>
}

internal class PackageAppVersionRepository
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
    ) : AppVersionRepository {
        override suspend fun releases(): List<AppRelease> =
            withContext(Dispatchers.IO) {
                try {
                    context.assets
                        .open("CHANGELOG.md")
                        .bufferedReader()
                        .useLines(::parseReleases)
                } catch (_: IOException) {
                    emptyList()
                }
            }

        override fun appVersion(): AppVersion {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            return AppVersion(name = info.versionName.orEmpty(), code = info.longVersionCode)
        }
    }
