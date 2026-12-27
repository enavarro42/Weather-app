package com.bold.weather_app.data.network

interface NetworkCallbackRegistrar {
    fun currentOnlineStatus(): Boolean

    fun register(listener: (Boolean) -> Unit): () -> Unit
}
