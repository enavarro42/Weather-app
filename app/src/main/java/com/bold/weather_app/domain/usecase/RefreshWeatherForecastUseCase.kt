package com.bold.weather_app.domain.usecase

import com.bold.weather_app.domain.model.WeatherLocation
import com.bold.weather_app.domain.repository.WeatherRepository
import javax.inject.Inject

class RefreshWeatherForecastUseCase @Inject constructor(
    private val repository: WeatherRepository,
) {
    suspend operator fun invoke(location: WeatherLocation) = repository.refreshForecast(location)
}
