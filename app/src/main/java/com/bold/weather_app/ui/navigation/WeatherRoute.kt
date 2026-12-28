package com.bold.weather_app.ui.navigation

import androidx.navigation3.runtime.NavKey
import com.bold.weather_app.domain.model.WeatherLocation
import kotlinx.serialization.Serializable

@Serializable
data object SearchRoute : NavKey

@Serializable
data class DetailRoute(
    val locationId: Int,
    val name: String,
    val region: String,
    val country: String,
) : NavKey

fun WeatherLocation.toDetailRoute() = DetailRoute(
    locationId = id,
    name = name,
    region = region,
    country = country,
)

fun DetailRoute.toLocation() = WeatherLocation(
    id = locationId,
    name = name,
    region = region,
    country = country,
)
