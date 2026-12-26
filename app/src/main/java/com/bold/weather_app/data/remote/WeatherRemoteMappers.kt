package com.bold.weather_app.data.remote

import com.bold.weather_app.domain.model.ForecastDay
import com.bold.weather_app.domain.model.WeatherForecast
import com.bold.weather_app.domain.model.WeatherLocation

fun LocationDto.toDomain() = WeatherLocation(
    id = id,
    name = name,
    region = region,
    country = country,
)

fun ForecastResponseDto.toDomain(locationId: Int, updatedAt: Long) = WeatherForecast(
    locationId = locationId,
    currentTempC = current.tempC,
    currentConditionText = current.condition.text,
    currentConditionIconUrl = current.condition.icon.toHttpsIconUrl(),
    updatedAt = updatedAt,
    days = forecast.forecastDays.map { day ->
        ForecastDay(
            date = day.date,
            averageTempC = day.day.averageTempC,
            conditionText = day.day.condition.text,
            conditionIconUrl = day.day.condition.icon.toHttpsIconUrl(),
        )
    },
)

fun String.toHttpsIconUrl(): String = when {
    startsWith("//") -> "https:$this"
    startsWith("http://") -> replaceFirst("http://", "https://")
    else -> this
}
