package com.bold.weather_app.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bold.weather_app.domain.model.WeatherException
import com.bold.weather_app.domain.model.WeatherLocation
import com.bold.weather_app.domain.repository.NetworkMonitor
import com.bold.weather_app.domain.usecase.ObserveWeatherForecastUseCase
import com.bold.weather_app.domain.usecase.RefreshWeatherForecastUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DetailViewModel @Inject constructor(
    observeWeatherForecast: ObserveWeatherForecastUseCase,
    private val refreshWeatherForecast: RefreshWeatherForecastUseCase,
    networkMonitor: NetworkMonitor,
) : ViewModel() {
    private val location = MutableStateFlow<WeatherLocation?>(null)
    private val isRefreshing = MutableStateFlow(false)
    private val error = MutableStateFlow<DetailError?>(null)
    private var refreshJob: Job? = null

    private val forecast = location.filterNotNull().flatMapLatest { currentLocation ->
        observeWeatherForecast(currentLocation.id)
    }

    val uiState = combine(
        location,
        forecast,
        networkMonitor.isOnline,
        isRefreshing,
        error,
    ) { currentLocation, currentForecast, isOnline, refreshing, currentError ->
        DetailUiState(
            location = currentLocation,
            forecast = currentForecast,
            isRefreshing = refreshing,
            isOffline = !isOnline,
            error = currentError,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetailUiState(),
    )

    fun load(newLocation: WeatherLocation) {
        if (location.value?.id == newLocation.id) return
        refreshJob?.cancel()
        error.value = null
        location.value = newLocation
        refresh()
    }

    fun retry() = refresh()

    private fun refresh() {
        val currentLocation = location.value ?: return
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            isRefreshing.value = true
            error.value = null
            try {
                refreshWeatherForecast(currentLocation)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: WeatherException.Network) {
                error.value = DetailError.NETWORK
            } catch (_: Throwable) {
                error.value = DetailError.SERVICE
            } finally {
                isRefreshing.value = false
            }
        }
    }
}
