package com.oknesif.hindcast.feature.main.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oknesif.hindcast.core.designsystem.icon.weatherIcon
import com.oknesif.hindcast.core.designsystem.theme.HindcastTextStyles
import com.oknesif.hindcast.domain.model.WeatherSnapshot
import com.oknesif.hindcast.feature.main.R

/** Centered hero: weather glyph, big temperature, condition, and the Low·High line. */
@Composable
fun Hero(weather: WeatherSnapshot, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            painter = weatherIcon(weather.condition),
            contentDescription = weather.condition.label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(92.dp),
        )
        Row(verticalAlignment = Alignment.Top) {
            Text(text = "${weather.currentTemp}", style = HindcastTextStyles.heroTemp)
            Text(
                text = "°",
                style = HindcastTextStyles.heroDegree,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(text = weather.condition.label, style = HindcastTextStyles.condition)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LowHigh(stringResource(R.string.main_low), weather.todayLow)
            Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
            LowHigh(stringResource(R.string.main_high), weather.todayHigh)
        }
    }
}

@Composable
private fun LowHigh(label: String, value: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "$value°",
            fontSize = 14.sp,
            fontWeight = FontWeight.W500,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
