package com.bold.weather_app.presentation.search

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.bold.weather_app.domain.model.LocationSearchResult
import com.bold.weather_app.domain.model.WeatherException
import com.bold.weather_app.domain.model.WeatherLocation
import com.bold.weather_app.domain.repository.NetworkMonitor
import com.bold.weather_app.domain.repository.WeatherRepository
import com.bold.weather_app.domain.usecase.ObserveRecentLocationsUseCase
import com.bold.weather_app.domain.usecase.SaveRecentLocationUseCase
import com.bold.weather_app.domain.usecase.SearchLocationsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<WeatherRepository>()
    private val networkMonitor = mockk<NetworkMonitor>()
    private val recentLocations = MutableStateFlow<List<WeatherLocation>>(emptyList())
    private val online = MutableStateFlow(true)
    private val queries = mutableListOf<String>()
    private val cancelledQueries = mutableListOf<String>()
    private var searchHandler: suspend (String) -> LocationSearchResult = {
        LocationSearchResult(emptyList(), fromCache = false)
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { repository.observeRecentLocations() } returns recentLocations
        every { networkMonitor.isOnline } returns online
        coEvery { repository.searchLocations(any()) } coAnswers {
            val query = firstArg<String>()
            queries += query
            searchHandler(query)
        }
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `blank query displays recent locations`() = runTest(dispatcher) {
        recentLocations.value = listOf(location(1, "Bogotá"))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            runCurrent()
            val state = expectMostRecentItem()
            assertTrue(state.showRecents)
            assertEquals(listOf("Bogotá"), state.locations.map { it.name })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `search waits four hundred milliseconds and ignores short query`() = runTest(dispatcher) {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onQueryChange("B")
            advanceTimeBy(500)
            assertTrue(queries.isEmpty())

            viewModel.onQueryChange("Bog")
            advanceTimeBy(399)
            assertTrue(queries.isEmpty())
            advanceTimeBy(2)
            assertEquals(listOf("Bog"), queries)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `new query cancels obsolete search`() = runTest(dispatcher) {
        searchHandler = { query ->
            try {
                awaitCancellation()
            } finally {
                cancelledQueries += query
            }
            @Suppress("UNREACHABLE_CODE")
            LocationSearchResult(emptyList(), false)
        }
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onQueryChange("Bog")
            advanceTimeBy(401)
            viewModel.onQueryChange("Bogo")
            advanceTimeBy(401)

            assertEquals(listOf("Bog"), cancelledQueries)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `successful search exposes result and cache source`() = runTest(dispatcher) {
        searchHandler = { LocationSearchResult(listOf(location(1, "Bogotá")), fromCache = true) }
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onQueryChange("  Bog  ")
            advanceTimeBy(401)
            runCurrent()
            val state = expectMostRecentItem()

            assertEquals("  Bog  ", state.query)
            assertEquals(listOf("Bogotá"), state.locations.map { it.name })
            assertTrue(state.fromCache)
            assertFalse(state.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `retry repeats failed valid query`() = runTest(dispatcher) {
        var attempts = 0
        searchHandler = {
            attempts++
            if (attempts == 1) throw WeatherException.Network()
            LocationSearchResult(listOf(location(1, "Bogotá")), fromCache = false)
        }
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onQueryChange("Bog")
            advanceTimeBy(401)
            runCurrent()
            assertNotNull(expectMostRecentItem().error)

            viewModel.retry()
            runCurrent()

            assertEquals(listOf("Bog", "Bog"), queries)
            assertEquals(listOf("Bogotá"), expectMostRecentItem().locations.map { it.name })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `selecting location saves only that location as recent`() = runTest(dispatcher) {
        val selectedLocation = location(7, "Bogotá")
        coEvery { repository.saveRecentLocation(selectedLocation) } returns Unit
        val viewModel = createViewModel()

        viewModel.onLocationSelected(selectedLocation)
        runCurrent()

        coVerify(exactly = 1) { repository.saveRecentLocation(selectedLocation) }
    }

    private fun createViewModel() = SearchViewModel(
        savedStateHandle = SavedStateHandle(),
        observeRecentLocations = ObserveRecentLocationsUseCase(repository),
        searchLocations = SearchLocationsUseCase(repository),
        saveRecentLocation = SaveRecentLocationUseCase(repository),
        networkMonitor = networkMonitor,
    )
}

private fun location(id: Int, name: String) = WeatherLocation(id, name, "", "Colombia")
