package com.bold.weather_app.domain.model

data class WeatherLocation(
    val id: Int,
    val name: String,
    val region: String,
    val country: String,
)

data class ForecastDay(
    val date: String,
    val averageTempC: Double,
    val conditionText: String,
    val conditionIconUrl: String,
)

data class WeatherForecast(
    val locationId: Int,
    val currentTempC: Double,
    val currentConditionText: String,
    val currentConditionIconUrl: String,
    val updatedAt: Long,
    val days: List<ForecastDay>,
) {
    init {
        require(days.size == FORECAST_DAYS) { "A forecast must contain exactly $FORECAST_DAYS days" }
    }
}

data class LocationSearchResult(
    val locations: List<WeatherLocation>,
    val fromCache: Boolean,
)

const val FORECAST_DAYS = 3
