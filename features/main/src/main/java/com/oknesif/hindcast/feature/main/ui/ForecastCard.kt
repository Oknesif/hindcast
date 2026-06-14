package com.oknesif.hindcast.feature.main.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.oknesif.hindcast.core.designsystem.icon.weatherIcon
import com.oknesif.hindcast.core.designsystem.theme.HindcastTextStyles
import com.oknesif.hindcast.core.designsystem.theme.HindcastTheme
import com.oknesif.hindcast.domain.model.Condition
import com.oknesif.hindcast.feature.main.R
import com.oknesif.hindcast.domain.model.ForecastDay

/** The 7-day forecast card. Row 0 ("Today") is emphasized in primary. */
@Composable
fun ForecastCard(days: List<ForecastDay>, modifier: Modifier = Modifier) {
    if (days.isEmpty()) return
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 12.dp
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 36.dp),
            ) {
                Icon(
                    Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.main_forecast_header),
                    style = HindcastTextStyles.overline,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            days.forEachIndexed { index, day ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ForecastRow(day, isToday = index == 0)
            }
        }
    }
}

@Composable
private fun ForecastRow(day: ForecastDay, isToday: Boolean) {
    val accent =
        if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = day.dayLabel,
            modifier = Modifier.width(52.dp),
            fontSize = 15.sp,
            fontWeight = if (isToday) FontWeight.W700 else FontWeight.W500,
            color = accent,
        )
        Icon(
            painter = weatherIcon(day.condition),
            contentDescription = day.condition.label,
            modifier = Modifier
                .size(30.dp)
                .padding(end = 8.dp),
            tint = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = day.condition.label,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "${day.low}°",
            modifier = Modifier.widthIn(min = 26.dp),
            fontSize = 15.sp,
            fontWeight = FontWeight.W500,
            textAlign = TextAlign.End,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "  ${day.high}°",
            fontSize = 16.sp,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ForecastCardPreview() {
    HindcastTheme {
        ForecastCard(
            days = listOf(
                ForecastDay("Today", Condition.RAIN_SHOWERS, 18, 29),
                ForecastDay("Sun", Condition.RAIN_SHOWERS, 13, 20),
                ForecastDay("Mon", Condition.RAIN, 12, 21),
                ForecastDay("Tue", Condition.PARTLY_CLOUDY, 13, 20),
                ForecastDay("Wed", Condition.CLEAR, 12, 20),
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}
