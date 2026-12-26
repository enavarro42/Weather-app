package com.bold.weather_app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LocationDto(
    val id: Int,
    val name: String,
    val region: String = "",
    val country: String,
)

@Serializable
data class ConditionDto(
    val text: String,
    val icon: String,
)

@Serializable
data class CurrentDto(
    @SerialName("temp_c") val tempC: Double,
    val condition: ConditionDto,
)

@Serializable
data class DayDto(
    @SerialName("avgtemp_c") val averageTempC: Double,
    val condition: ConditionDto,
)

@Serializable
data class ForecastDayDto(
    val date: String,
    val day: DayDto,
)

@Serializable
data class ForecastDto(
    @SerialName("forecastday") val forecastDays: List<ForecastDayDto>,
)

@Serializable
data class ForecastResponseDto(
    val current: CurrentDto,
    val forecast: ForecastDto,
)
