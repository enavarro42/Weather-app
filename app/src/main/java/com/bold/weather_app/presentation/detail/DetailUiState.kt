package com.bold.weather_app.presentation.detail

import com.bold.weather_app.domain.model.WeatherForecast
import com.bold.weather_app.domain.model.WeatherLocation

data class DetailUiState(
    val location: WeatherLocation? = null,
    val forecast: WeatherForecast? = null,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val error: DetailError? = null,
) {
    val hasCache: Boolean get() = forecast != null
}

enum class DetailError {
    NETWORK,
    SERVICE,
}
