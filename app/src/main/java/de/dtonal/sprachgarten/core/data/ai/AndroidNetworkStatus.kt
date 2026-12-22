package de.dtonal.sprachgarten.core.data.ai

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import de.dtonal.sprachgarten.core.ai.NetworkStatus
import javax.inject.Inject

/** Asks the system whether the active network reaches the internet. */
internal class AndroidNetworkStatus
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : NetworkStatus {
        override fun isOnline(): Boolean {
            val manager = context.getSystemService(ConnectivityManager::class.java) ?: return false
            val capabilities = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
    }
