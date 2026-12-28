package com.bold.weather_app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.bold.weather_app.presentation.detail.DetailViewModel
import com.bold.weather_app.presentation.search.SearchViewModel
import com.bold.weather_app.ui.detail.DetailScreen
import com.bold.weather_app.ui.search.SearchScreen

@Composable
fun WeatherNavHost() {
    val backStack = rememberNavBackStack(SearchRoute)
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<SearchRoute> {
                val viewModel = hiltViewModel<SearchViewModel>()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                SearchScreen(
                    state = state,
                    onQueryChange = viewModel::onQueryChange,
                    onLocationClick = { location ->
                        viewModel.onLocationSelected(location)
                        backStack.add(location.toDetailRoute())
                    },
                    onRetry = viewModel::retry,
                )
            }
            entry<DetailRoute> { route ->
                val viewModel = hiltViewModel<DetailViewModel>()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(route) { viewModel.load(route.toLocation()) }
                DetailScreen(
                    state = state,
                    onBack = { backStack.removeLastOrNull() },
                    onRetry = viewModel::retry,
                )
            }
        },
    )
}
