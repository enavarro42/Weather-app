package com.bold.weather_app.domain.usecase

import com.bold.weather_app.domain.model.LocationSearchResult
import com.bold.weather_app.domain.repository.WeatherRepository
import javax.inject.Inject

class SearchLocationsUseCase @Inject constructor(
    private val repository: WeatherRepository,
) {
    suspend operator fun invoke(query: String): LocationSearchResult =
        repository.searchLocations(query)
}
