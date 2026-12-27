package com.bold.weather_app.di

import com.bold.weather_app.data.network.AndroidNetworkMonitor
import com.bold.weather_app.data.network.ConnectivityNetworkCallbackRegistrar
import com.bold.weather_app.data.network.NetworkCallbackRegistrar
import com.bold.weather_app.data.repository.WeatherRepositoryImpl
import com.bold.weather_app.domain.repository.NetworkMonitor
import com.bold.weather_app.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindWeatherRepository(repository: WeatherRepositoryImpl): WeatherRepository

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(monitor: AndroidNetworkMonitor): NetworkMonitor

    @Binds
    @Singleton
    abstract fun bindNetworkCallbackRegistrar(
        registrar: ConnectivityNetworkCallbackRegistrar,
    ): NetworkCallbackRegistrar
}
