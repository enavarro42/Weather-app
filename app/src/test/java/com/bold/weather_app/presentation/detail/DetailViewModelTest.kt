package com.bold.weather_app.presentation.detail

import com.bold.weather_app.domain.model.ForecastDay
import com.bold.weather_app.domain.model.WeatherException
import com.bold.weather_app.domain.model.WeatherForecast
import com.bold.weather_app.domain.model.WeatherLocation
import com.bold.weather_app.domain.repository.NetworkMonitor
import com.bold.weather_app.domain.repository.WeatherRepository
import com.bold.weather_app.domain.usecase.ObserveWeatherForecastUseCase
import com.bold.weather_app.domain.usecase.RefreshWeatherForecastUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<WeatherRepository>()
    private val networkMonitor = mockk<NetworkMonitor>()
    private val location = WeatherLocation(1, "Bogotá", "", "Colombia")
    private val forecast = MutableStateFlow<WeatherForecast?>(null)
    private var refreshHandler: suspend () -> Unit = {}
    private var refreshCount = 0

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { repository.observeForecast(location.id) } returns forecast
        every { networkMonitor.isOnline } returns MutableStateFlow(true)
        coEvery { repository.refreshForecast(location) } coAnswers {
            refreshCount++
            refreshHandler()
        }
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `cached forecast is exposed before refresh finishes`() = runTest(dispatcher) {
        forecast.value = forecastFixture()
        refreshHandler = { awaitCancellation() }
        val viewModel = createViewModel()

        viewModel.load(location)
        backgroundScope.launch { viewModel.uiState.collect { } }
        runCurrent()

        val state = viewModel.uiState.value
        assertEquals(forecastFixture(), state.forecast)
        assertTrue(state.hasCache)
        assertTrue(state.isRefreshing)
    }

    @Test
    fun `refresh failure keeps cached forecast visible`() = runTest(dispatcher) {
        forecast.value = forecastFixture()
        refreshHandler = { throw WeatherException.Network() }
        val viewModel = createViewModel()

        viewModel.load(location)
        backgroundScope.launch { viewModel.uiState.collect { } }
        runCurrent()

        val state = viewModel.uiState.value
        assertEquals(forecastFixture(), state.forecast)
        assertTrue(state.hasCache)
        assertEquals(DetailError.NETWORK, state.error)
        assertFalse(state.isRefreshing)
    }

    @Test
    fun `network failure without cache exposes full screen error state`() = runTest(dispatcher) {
        refreshHandler = { throw WeatherException.Network() }
        val viewModel = createViewModel()

        viewModel.load(location)
        backgroundScope.launch { viewModel.uiState.collect { } }
        runCurrent()

        val state = viewModel.uiState.value
        assertNull(state.forecast)
        assertFalse(state.hasCache)
        assertEquals(DetailError.NETWORK, state.error)
    }

    @Test
    fun `retry refreshes and clears previous error`() = runTest(dispatcher) {
        refreshHandler = { throw WeatherException.Network() }
        val viewModel = createViewModel()
        viewModel.load(location)
        backgroundScope.launch { viewModel.uiState.collect { } }
        runCurrent()
        assertNotNull(viewModel.uiState.value.error)

        refreshHandler = { forecast.value = forecastFixture() }
        viewModel.retry()
        runCurrent()

        assertNull(viewModel.uiState.value.error)
        assertEquals(forecastFixture(), viewModel.uiState.value.forecast)
        assertEquals(2, refreshCount)
    }

    private fun createViewModel() = DetailViewModel(
        observeWeatherForecast = ObserveWeatherForecastUseCase(repository),
        refreshWeatherForecast = RefreshWeatherForecastUseCase(repository),
        networkMonitor = networkMonitor,
    )
}

private fun forecastFixture() = WeatherForecast(
    locationId = 1,
    currentTempC = 18.5,
    currentConditionText = "Nublado",
    currentConditionIconUrl = "https://icon",
    updatedAt = 100L,
    days = List(3) { index ->
        ForecastDay("2026-12-2${index + 6}", 16.0 + index, "Soleado", "https://icon")
    },
)
