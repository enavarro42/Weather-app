package com.bold.weather_app.data.network

import com.bold.weather_app.domain.repository.NetworkMonitor
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class AndroidNetworkMonitor @Inject constructor(
    private val registrar: NetworkCallbackRegistrar,
) : NetworkMonitor {
    override val isOnline: Flow<Boolean> = callbackFlow {
        trySend(registrar.currentOnlineStatus())
        val unregister = registrar.register { online -> trySend(online) }
        awaitClose(unregister)
    }.distinctUntilChanged()
}
