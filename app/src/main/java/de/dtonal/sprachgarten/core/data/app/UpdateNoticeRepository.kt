package de.dtonal.sprachgarten.core.data.app

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal suspend fun pendingRelease(
    version: AppVersion,
    handledCode: Long?,
    firstInstallTime: Long,
    lastUpdateTime: Long,
    acknowledge: (AppVersion) -> Unit,
    releases: suspend () -> List<AppRelease>,
): AppRelease? {
    // Older APKs never stored a build. Remember a fresh install to ignore same-build reinstalls.
    if (handledCode == null && lastUpdateTime <= firstInstallTime) {
        acknowledge(version)
        return null
    }
    if (handledCode != null && version.code <= handledCode) return null
    return releases().firstOrNull { it.version == version && it.changes.isNotEmpty() }
}

class UpdateNoticeRepository
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val versions: AppVersionRepository,
    ) {
        private val preferences by lazy { context.getSharedPreferences("update_notice", Context.MODE_PRIVATE) }

        suspend fun pending(): AppRelease? =
            withContext(Dispatchers.IO) {
                val info =
                    context.packageManager.getPackageInfo(
                        context.packageName,
                        PackageManager.PackageInfoFlags.of(0),
                    )
                val version = AppVersion(info.versionName.orEmpty(), info.longVersionCode)
                val handled = preferences.getLong(HANDLED_BUILD, -1).takeIf { it >= 0 }
                pendingRelease(
                    version,
                    handled,
                    info.firstInstallTime,
                    info.lastUpdateTime,
                    ::acknowledge,
                    versions::releases,
                )
            }

        fun acknowledge(version: AppVersion) {
            preferences.edit { putLong(HANDLED_BUILD, version.code) }
        }

        private companion object {
            const val HANDLED_BUILD = "handled_build"
        }
    }
