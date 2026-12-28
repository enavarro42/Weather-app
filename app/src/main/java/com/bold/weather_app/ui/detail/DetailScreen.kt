package com.bold.weather_app.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bold.weather_app.R
import com.bold.weather_app.presentation.detail.DetailError
import com.bold.weather_app.presentation.detail.DetailUiState
import com.bold.weather_app.ui.components.LoadingContent
import com.bold.weather_app.ui.components.StatusContent
import com.bold.weather_app.ui.theme.ToolbarBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    state: DetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ToolbarBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White,
                ),
                title = {
                    Column {
                        Text(state.location?.name.orEmpty())
                        state.location?.let {
                            Text(
                                text = it.country,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state.isRefreshing) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            when {
                state.forecast == null && state.error != null -> StatusContent(
                    title = stringResource(
                        if (state.error == DetailError.NETWORK) {
                            R.string.network_error_title
                        } else {
                            R.string.service_error_title
                        },
                    ),
                    body = stringResource(
                        if (state.error == DetailError.NETWORK) {
                            R.string.network_error_body
                        } else {
                            R.string.service_error_body
                        },
                    ),
                    actionLabel = stringResource(R.string.retry),
                    actionTag = "detail_retry_button",
                    onAction = onRetry,
                    modifier = Modifier.testTag("detail_connection_error"),
                )
                state.forecast == null -> LoadingContent(stringResource(R.string.loading_weather))
                else -> ForecastContent(state, onRetry)
            }
        }
    }
}

@Composable
private fun ForecastContent(state: DetailUiState, onRetry: () -> Unit) {
    val forecast = requireNotNull(state.forecast)
    Column(modifier = Modifier.fillMaxSize()) {
        if (state.error != null || state.isOffline) {
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("detail_cached_warning"),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Text(
                    text = stringResource(R.string.cached_warning),
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            if (maxWidth >= 600.dp) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .testTag("detail_current_pane"),
                    ) {
                        CurrentWeatherContent(forecast)
                    }
                    ForecastDays(
                        state = state,
                        onRetry = onRetry,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .testTag("detail_forecast_pane"),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                        .testTag("detail_forecast_list"),
                ) {
                    CurrentWeatherContent(
                        forecast = forecast,
                        modifier = Modifier.testTag("detail_current_pane"),
                    )
                    ForecastDays(state = state, onRetry = onRetry)
                }
            }
        }
    }
}

@Composable
private fun ForecastDays(
    state: DetailUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.forecast_title),
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        requireNotNull(state.forecast).days.forEachIndexed { index, day ->
            ForecastDayCard(
                day = day,
                isToday = index == 0,
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .testTag("forecast_day_$index"),
            )
        }
        if (state.error != null) {
            androidx.compose.material3.TextButton(
                onClick = onRetry,
                modifier = Modifier.testTag("detail_cached_retry_button"),
            ) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}
