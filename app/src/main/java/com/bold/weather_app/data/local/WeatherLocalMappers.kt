package com.bold.weather_app.data.local

import com.bold.weather_app.domain.model.WeatherForecast
import com.bold.weather_app.domain.model.WeatherLocation

fun LocationEntity.toDomain() = WeatherLocation(id, name, region, country)

fun WeatherLocation.toEntity(lastSearchedAt: Long) = LocationEntity(
    id = id,
    name = name,
    region = region,
    country = country,
    lastSearchedAt = lastSearchedAt,
)

fun WeatherForecast.toEntity() = ForecastEntity(
    locationId = locationId,
    currentTempC = currentTempC,
    currentConditionText = currentConditionText,
    currentConditionIconUrl = currentConditionIconUrl,
    updatedAt = updatedAt,
)

fun WeatherForecast.toDayEntities() = days.map { day ->
    ForecastDayEntity(
        locationId = locationId,
        date = day.date,
        averageTempC = day.averageTempC,
        conditionText = day.conditionText,
        conditionIconUrl = day.conditionIconUrl,
    )
}

fun ForecastWithDays.toDomain() = WeatherForecast(
    locationId = forecast.locationId,
    currentTempC = forecast.currentTempC,
    currentConditionText = forecast.currentConditionText,
    currentConditionIconUrl = forecast.currentConditionIconUrl,
    updatedAt = forecast.updatedAt,
    days = days.map { day ->
        com.bold.weather_app.domain.model.ForecastDay(
            date = day.date,
            averageTempC = day.averageTempC,
            conditionText = day.conditionText,
            conditionIconUrl = day.conditionIconUrl,
        )
    },
)
