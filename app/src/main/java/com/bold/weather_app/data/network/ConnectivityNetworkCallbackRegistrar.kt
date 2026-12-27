package com.bold.weather_app.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ConnectivityNetworkCallbackRegistrar @Inject constructor(
    @ApplicationContext context: Context,
) : NetworkCallbackRegistrar {
    private val connectivityManager = context.getSystemService(ConnectivityManager::class.java)

    override fun currentOnlineStatus(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    override fun register(listener: (Boolean) -> Unit): () -> Unit {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = listener(currentOnlineStatus())

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                listener(networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
            }

            override fun onLost(network: Network) = listener(currentOnlineStatus())
        }
        connectivityManager.registerDefaultNetworkCallback(callback)
        return { connectivityManager.unregisterNetworkCallback(callback) }
    }
}
