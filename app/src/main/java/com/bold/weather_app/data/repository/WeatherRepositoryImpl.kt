package com.bold.weather_app.data.repository

import com.bold.weather_app.data.local.WeatherDao
import com.bold.weather_app.data.local.toDayEntities
import com.bold.weather_app.data.local.toDomain
import com.bold.weather_app.data.local.toEntity
import com.bold.weather_app.data.remote.WeatherApiService
import com.bold.weather_app.data.remote.toDomain
import com.bold.weather_app.domain.model.FORECAST_DAYS
import com.bold.weather_app.domain.model.LocationSearchResult
import com.bold.weather_app.domain.model.WeatherException
import com.bold.weather_app.domain.model.WeatherForecast
import com.bold.weather_app.domain.model.WeatherLocation
import com.bold.weather_app.domain.repository.WeatherRepository
import java.io.IOException
import java.util.concurrent.CancellationException
import javax.inject.Inject
import javax.inject.Named
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

class WeatherRepositoryImpl @Inject constructor(
    private val api: WeatherApiService,
    private val dao: WeatherDao,
    @param:Named("weatherApiKey") private val apiKey: String,
) : WeatherRepository {
    override fun observeRecentLocations(): Flow<List<WeatherLocation>> =
        dao.observeRecentLocations().map { entities -> entities.map { it.toDomain() } }

    override suspend fun searchLocations(query: String): LocationSearchResult {
        return try {
            val locations = api.searchLocations(apiKey, query).map { it.toDomain() }
            LocationSearchResult(locations, fromCache = false)
        } catch (error: IOException) {
            LocationSearchResult(
                locations = dao.searchCachedLocations(query).map { it.toDomain() },
                fromCache = true,
            )
        } catch (error: Throwable) {
            throw error.toWeatherException()
        }
    }

    override suspend fun saveRecentLocation(location: WeatherLocation) {
        try {
            dao.upsertLocations(listOf(location.toEntity(System.currentTimeMillis())))
        } catch (error: Throwable) {
            throw error.toWeatherException()
        }
    }

    override fun observeForecast(locationId: Int): Flow<WeatherForecast?> =
        dao.observeForecast(locationId).map { it?.toDomain() }

    override suspend fun refreshForecast(location: WeatherLocation) {
        try {
            val response = api.forecast(apiKey, location.name, FORECAST_DAYS)
            val forecast = response.toDomain(location.id, System.currentTimeMillis())
            dao.replaceForecast(forecast.toEntity(), forecast.toDayEntities())
        } catch (error: Throwable) {
            throw error.toWeatherException()
        }
    }

    private fun Throwable.toWeatherException(): WeatherException = when (this) {
        is CancellationException -> throw this
        is WeatherException -> this
        is IOException -> WeatherException.Network(this)
        is HttpException -> WeatherException.Http(code(), this)
        else -> WeatherException.Unknown(this)
    }
}
