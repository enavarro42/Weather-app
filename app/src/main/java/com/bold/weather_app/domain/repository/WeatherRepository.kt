package com.bold.weather_app.domain.repository

import com.bold.weather_app.domain.model.LocationSearchResult
import com.bold.weather_app.domain.model.WeatherForecast
import com.bold.weather_app.domain.model.WeatherLocation
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    fun observeRecentLocations(): Flow<List<WeatherLocation>>

    suspend fun searchLocations(query: String): LocationSearchResult

    suspend fun saveRecentLocation(location: WeatherLocation)

    fun observeForecast(locationId: Int): Flow<WeatherForecast?>

    suspend fun refreshForecast(location: WeatherLocation)
}
