package com.bold.weather_app.domain.usecase

import com.bold.weather_app.domain.model.WeatherLocation
import com.bold.weather_app.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveRecentLocationsUseCase @Inject constructor(
    private val repository: WeatherRepository,
) {
    operator fun invoke(): Flow<List<WeatherLocation>> = repository.observeRecentLocations()
}
