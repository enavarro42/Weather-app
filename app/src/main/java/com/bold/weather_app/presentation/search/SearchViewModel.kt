package com.bold.weather_app.presentation.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bold.weather_app.domain.model.WeatherException
import com.bold.weather_app.domain.model.WeatherLocation
import com.bold.weather_app.domain.repository.NetworkMonitor
import com.bold.weather_app.domain.usecase.ObserveRecentLocationsUseCase
import com.bold.weather_app.domain.usecase.SaveRecentLocationUseCase
import com.bold.weather_app.domain.usecase.SearchLocationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    observeRecentLocations: ObserveRecentLocationsUseCase,
    private val searchLocations: SearchLocationsUseCase,
    private val saveRecentLocation: SaveRecentLocationUseCase,
    networkMonitor: NetworkMonitor,
) : ViewModel() {
    private val query = savedStateHandle.getStateFlow(KEY_QUERY, "")
    private val retryRequests = MutableSharedFlow<String>(extraBufferCapacity = 1)

    private val content = merge(
        query.map { it.trim() }.distinctUntilChanged().debounce(SEARCH_DEBOUNCE_MS),
        retryRequests,
    ).flatMapLatest { requestedQuery ->
        search(requestedQuery)
    }.scan(SearchContent()) { previous, event ->
        when (event) {
            SearchEvent.Idle -> SearchContent()
            is SearchEvent.Loading -> previous.copy(
                query = event.query,
                isLoading = true,
                error = null,
            )
            is SearchEvent.Success -> SearchContent(
                query = event.query,
                locations = event.locations,
                fromCache = event.fromCache,
            )
            is SearchEvent.Failure -> previous.copy(
                query = event.query,
                isLoading = false,
                error = event.error,
            )
        }
    }

    val uiState = combine(
        query,
        observeRecentLocations(),
        networkMonitor.isOnline,
        content,
    ) { currentQuery, recentLocations, isOnline, currentContent ->
        currentQuery.toUiState(recentLocations, isOnline, currentContent)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun onQueryChange(value: String) {
        savedStateHandle[KEY_QUERY] = value
    }

    fun retry() {
        val value = query.value.trim()
        if (value.length >= MIN_QUERY_LENGTH) retryRequests.tryEmit(value)
    }

    fun onLocationSelected(location: WeatherLocation) {
        viewModelScope.launch { saveRecentLocation(location) }
    }

    private fun search(requestedQuery: String): Flow<SearchEvent> {
        if (requestedQuery.length < MIN_QUERY_LENGTH) return flowOf(SearchEvent.Idle)
        return flow {
            emit(SearchEvent.Loading(requestedQuery))
            try {
                val result = searchLocations(requestedQuery)
                emit(SearchEvent.Success(requestedQuery, result.locations, result.fromCache))
            } catch (error: CancellationException) {
                throw error
            } catch (error: WeatherException.Network) {
                emit(SearchEvent.Failure(requestedQuery, SearchError.NETWORK))
            } catch (_: Throwable) {
                emit(SearchEvent.Failure(requestedQuery, SearchError.SERVICE))
            }
        }
    }

    private fun String.toUiState(
        recentLocations: List<WeatherLocation>,
        isOnline: Boolean,
        currentContent: SearchContent,
    ): SearchUiState {
        val normalizedQuery = trim()
        if (normalizedQuery.length < MIN_QUERY_LENGTH) {
            return SearchUiState(
                query = this,
                locations = recentLocations,
                isOffline = !isOnline,
                showRecents = true,
            )
        }
        val isCurrentContent = currentContent.query == normalizedQuery
        return SearchUiState(
            query = this,
            locations = currentContent.locations,
            isLoading = currentContent.isLoading || !isCurrentContent,
            isOffline = !isOnline,
            fromCache = currentContent.fromCache,
            error = currentContent.error.takeIf { isCurrentContent },
            showRecents = false,
        )
    }

    private companion object {
        const val KEY_QUERY = "search_query"
        const val MIN_QUERY_LENGTH = 2
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}

private data class SearchContent(
    val query: String = "",
    val locations: List<WeatherLocation> = emptyList(),
    val isLoading: Boolean = false,
    val fromCache: Boolean = false,
    val error: SearchError? = null,
)

private sealed interface SearchEvent {
    data object Idle : SearchEvent
    data class Loading(val query: String) : SearchEvent
    data class Success(
        val query: String,
        val locations: List<WeatherLocation>,
        val fromCache: Boolean,
    ) : SearchEvent
    data class Failure(val query: String, val error: SearchError) : SearchEvent
}
