package com.bold.weather_app.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("search.json")
    suspend fun searchLocations(
        @Query("key") key: String,
        @Query("q") query: String,
    ): List<LocationDto>

    @GET("forecast.json")
    suspend fun forecast(
        @Query("key") key: String,
        @Query("q") query: String,
        @Query("days") days: Int,
    ): ForecastResponseDto
}
