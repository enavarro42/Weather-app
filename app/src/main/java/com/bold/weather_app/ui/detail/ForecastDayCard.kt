package com.bold.weather_app.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bold.weather_app.R
import com.bold.weather_app.domain.model.ForecastDay

@Composable
fun ForecastDayCard(
    day: ForecastDay,
    isToday: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isToday) stringResource(R.string.today) else day.date,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = day.conditionText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.temperature_celsius, day.averageTempC),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = stringResource(R.string.average_temperature),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            AsyncWeatherIconForDay(day)
        }
    }
}

@Composable
private fun AsyncWeatherIconForDay(day: ForecastDay) {
    com.bold.weather_app.ui.components.AsyncWeatherIcon(
        url = day.conditionIconUrl,
        contentDescription = stringResource(R.string.location_weather_icon, day.conditionText),
        modifier = Modifier.padding(start = 8.dp).size(48.dp),
    )
}
