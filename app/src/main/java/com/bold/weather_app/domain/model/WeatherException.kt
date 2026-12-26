package com.bold.weather_app.domain.model

sealed class WeatherException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class Network(cause: Throwable? = null) : WeatherException("Network connection failed", cause)
    class Http(val code: Int, cause: Throwable? = null) : WeatherException("Weather service returned HTTP $code", cause)
    class Unknown(cause: Throwable? = null) : WeatherException("Unexpected weather error", cause)
}
