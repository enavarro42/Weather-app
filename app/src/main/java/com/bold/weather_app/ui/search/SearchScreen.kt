package com.bold.weather_app.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bold.weather_app.R
import com.bold.weather_app.domain.model.WeatherLocation
import com.bold.weather_app.presentation.search.SearchError
import com.bold.weather_app.presentation.search.SearchUiState
import com.bold.weather_app.ui.components.LoadingContent
import com.bold.weather_app.ui.components.StatusContent
import com.bold.weather_app.ui.theme.ToolbarBlue
import com.bold.weather_app.ui.theme.WeatherappTheme

@Composable
fun SearchScreen(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onLocationClick: (WeatherLocation) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
        ) {
            Text(
                text = stringResource(R.string.search_title),
                modifier = Modifier.padding(top = 24.dp),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = ToolbarBlue,
            )
            Text(
                text = stringResource(R.string.search_subtitle),
                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().testTag("search_query_field"),
                placeholder = { Text(stringResource(R.string.search_placeholder)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("search_clear_button"),
                        ) {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription = stringResource(R.string.search_clear),
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                shape = MaterialTheme.shapes.large,
            )

            if (state.isOffline) ConnectivityBanner(stringResource(R.string.offline))
            if (state.fromCache && !state.isOffline) {
                ConnectivityBanner(stringResource(R.string.cached_results))
            }

            Text(
                text = stringResource(
                    if (state.showRecents) R.string.search_recent_title else R.string.search_results_title,
                ),
                modifier = Modifier.padding(top = 20.dp, bottom = 10.dp),
                style = MaterialTheme.typography.titleMedium,
            )

            SearchContent(state, onLocationClick, onRetry)
        }
    }
}

@Composable
private fun SearchContent(
    state: SearchUiState,
    onLocationClick: (WeatherLocation) -> Unit,
    onRetry: () -> Unit,
) {
    when {
        state.error != null && state.locations.isEmpty() -> {
            val isNetwork = state.error == SearchError.NETWORK
            StatusContent(
                title = stringResource(
                    if (isNetwork) R.string.network_error_title else R.string.service_error_title,
                ),
                body = stringResource(
                    if (isNetwork) R.string.network_error_body else R.string.service_error_body,
                ),
                actionLabel = stringResource(R.string.retry),
                actionTag = "search_retry_button",
                onAction = onRetry,
            )
        }
        state.isLoading && state.locations.isEmpty() -> LoadingContent(stringResource(R.string.refreshing))
        state.locations.isNotEmpty() -> Column {
            state.error?.let { error ->
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(
                                if (error == SearchError.NETWORK) {
                                    R.string.network_error_title
                                } else {
                                    R.string.service_error_title
                                },
                            ),
                            modifier = Modifier.weight(1f).padding(start = 12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        TextButton(
                            onClick = onRetry,
                            modifier = Modifier.testTag("search_inline_retry_button"),
                        ) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }
            }
            LocationList(
                locations = state.locations,
                onLocationClick = onLocationClick,
                modifier = Modifier.testTag(
                    if (state.showRecents) "search_recent_list" else "search_results_list",
                ),
            )
        }
        state.showRecents -> StatusContent(
            title = stringResource(R.string.search_prompt_title),
            body = stringResource(R.string.search_prompt_body),
        )
        else -> StatusContent(
            title = stringResource(R.string.search_empty_title),
            body = stringResource(R.string.search_empty_body, state.query.trim()),
        )
    }
}

@Composable
private fun ConnectivityBanner(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.CloudOff, contentDescription = null)
            Text(
                text = text,
                modifier = Modifier.padding(start = 8.dp),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenPreview() {
    WeatherappTheme {
        SearchScreen(
            state = SearchUiState(
                locations = listOf(WeatherLocation(1, "Bogotá", "", "Colombia")),
            ),
            onQueryChange = {},
            onLocationClick = {},
            onRetry = {},
        )
    }
}
