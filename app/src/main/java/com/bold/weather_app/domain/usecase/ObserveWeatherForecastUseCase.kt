package com.bold.weather_app.domain.usecase

import com.bold.weather_app.domain.model.WeatherForecast
import com.bold.weather_app.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveWeatherForecastUseCase @Inject constructor(
    private val repository: WeatherRepository,
) {
    operator fun invoke(locationId: Int): Flow<WeatherForecast?> =
        repository.observeForecast(locationId)
}
