package com.bold.weather_app.presentation.search

import com.bold.weather_app.domain.model.WeatherLocation

data class SearchUiState(
    val query: String = "",
    val locations: List<WeatherLocation> = emptyList(),
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    val fromCache: Boolean = false,
    val error: SearchError? = null,
    val showRecents: Boolean = true,
)

enum class SearchError {
    NETWORK,
    SERVICE,
}
