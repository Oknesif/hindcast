package com.oknesif.hindcast.feature.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oknesif.hindcast.core.designsystem.theme.HindcastTheme
import com.oknesif.hindcast.domain.model.Condition
import com.oknesif.hindcast.domain.model.ForecastDay
import com.oknesif.hindcast.domain.model.WeatherSnapshot
import com.oknesif.hindcast.feature.main.ui.EmptyState
import com.oknesif.hindcast.feature.main.ui.ErrorState
import com.oknesif.hindcast.feature.main.ui.FeelsBlock
import com.oknesif.hindcast.feature.main.ui.ForecastCard
import com.oknesif.hindcast.feature.main.ui.Hero
import com.oknesif.hindcast.feature.main.ui.LoadingState
import com.oknesif.hindcast.feature.main.ui.LocationPill
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: MainUiState,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onOpenLocations: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        MainUiState.Loading -> LoadingState(modifier)
        MainUiState.Empty -> EmptyState(onAddLocation = onOpenLocations, modifier = modifier)
        is MainUiState.Error -> Column(modifier.fillMaxSize()) {
            LocationPill(
                cityName = state.cityName,
                onClick = onOpenLocations,
                modifier = Modifier.padding(8.dp)
            )
            ErrorState(onRetry = onRetry)
        }

        is MainUiState.Content -> PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LocationPill(
                    cityName = state.cityName,
                    onClick = onOpenLocations,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .padding(top = 8.dp)
                )
                Hero(weather = state.weather, modifier = Modifier.padding(top = 8.dp))
                FeelsBlock(feelsLike = state.weather.feelsLike, delta = state.weather.delta)
                ForecastCard(days = state.weather.days)
                Text(
                    text = freshnessLabel(state.elapsed, state.date, state.stale),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/** Builds "Updated 5 min ago · Mon, Jun 8 [· offline]" from string resources. */
@Composable
private fun freshnessLabel(elapsed: Duration, date: String, stale: Boolean): String {
    val relative = when {
        elapsed < 1.minutes -> stringResource(R.string.main_freshness_just_now)
        elapsed < 1.hours -> stringResource(R.string.main_freshness_minutes, elapsed.inWholeMinutes.toInt())
        else -> stringResource(R.string.main_freshness_hours, elapsed.inWholeHours.toInt())
    }
    val line = stringResource(R.string.main_freshness_line, relative, date)
    return if (stale) stringResource(R.string.main_freshness_offline, line) else line
}

@Preview(showBackground = true)
@Composable
private fun MainScreenContentPreview() {
    HindcastTheme {
        MainScreen(
            state = MainUiState.Content(
                cityName = "Barcelona",
                weather = WeatherSnapshot(
                    currentTemp = 25,
                    feelsLike = 26,
                    condition = Condition.OVERCAST,
                    isDay = true,
                    todayLow = 18,
                    todayHigh = 29,
                    yesterdayTempSameHour = 29, // delta = -4 → "4° cooler than yesterday"
                    days = listOf(
                        ForecastDay("Today", Condition.RAIN_SHOWERS, 18, 29),
                        ForecastDay("Sun", Condition.RAIN_SHOWERS, 13, 20),
                        ForecastDay("Mon", Condition.RAIN, 12, 21),
                        ForecastDay("Tue", Condition.RAIN_SHOWERS, 13, 20),
                        ForecastDay("Wed", Condition.RAIN_SHOWERS, 12, 20),
                    ),
                ),
                elapsed = Duration.ZERO,
                date = "Mon, Jun 8",
                stale = false,
            ),
            isRefreshing = false,
            onRefresh = {},
            onOpenLocations = {},
            onRetry = {},
        )
    }
}
