package com.bold.weather_app.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bold.weather_app.R
import com.bold.weather_app.domain.model.WeatherForecast
import com.bold.weather_app.ui.components.AsyncWeatherIcon
import java.text.DateFormat
import java.util.Date

@Composable
fun CurrentWeatherContent(forecast: WeatherForecast, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.current_weather),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        ElevatedCard(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AsyncWeatherIcon(
                    url = forecast.currentConditionIconUrl,
                    contentDescription = stringResource(
                        R.string.location_weather_icon,
                        forecast.currentConditionText,
                    ),
                    modifier = Modifier.size(96.dp),
                )
                Text(
                    text = stringResource(R.string.temperature_celsius, forecast.currentTempC),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Light,
                )
                Text(
                    text = forecast.currentConditionText,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.last_updated, forecast.updatedAt.toDisplayDate()),
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Long.toDisplayDate(): String = remember(this) {
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(this))
}
