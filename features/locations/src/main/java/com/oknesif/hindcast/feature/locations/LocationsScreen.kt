package com.oknesif.hindcast.feature.locations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oknesif.hindcast.domain.model.City
import com.oknesif.hindcast.domain.model.CachedWeather
import com.oknesif.hindcast.feature.locations.ui.LocationRow
import com.oknesif.hindcast.feature.locations.ui.SearchField
import com.oknesif.hindcast.feature.locations.ui.SearchResultRow
import com.oknesif.hindcast.feature.locations.ui.SectionOverline
import com.oknesif.hindcast.feature.locations.R
import kotlinx.coroutines.flow.Flow

@Composable
@Suppress("LongParameterList", "LongMethod")
fun LocationsScreen(
    uiState: LocationsUiState,
    weatherProvider: (String) -> Flow<CachedWeather?>,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onSelect: (String) -> Unit,
    onAddCity: (City) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.locations_back)
                )
            }
            Text(stringResource(R.string.locations_title), style = MaterialTheme.typography.titleMedium)
        }
        SearchField(query = uiState.query, onQueryChange = onQueryChange, onClear = onClearQuery)

        if (uiState.isSearching) {
            if (uiState.searchResults.isEmpty()) {
                if (uiState.searchSettled) EmptyResults(uiState.query)
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(uiState.searchResults, key = { it.id }) { city ->
                        SearchResultRow(city = city, onAdd = { onAddCity(city) })
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val current = uiState.currentLocation
                if (current != null) {
                    item { SectionOverline(stringResource(R.string.locations_current)) }
                    item {
                        WeatherRow(
                            current,
                            weatherProvider,
                            selected = uiState.selectedId == City.CURRENT_LOCATION_ID,
                            isCurrent = true
                        ) {
                            onSelect(City.CURRENT_LOCATION_ID)
                        }
                    }
                }
                if (uiState.savedCities.isNotEmpty()) {
                    item { SectionOverline(stringResource(R.string.locations_saved)) }
                    items(uiState.savedCities, key = { it.id }) { city ->
                        WeatherRow(
                            city,
                            weatherProvider,
                            selected = uiState.selectedId == city.id,
                            isCurrent = false
                        ) {
                            onSelect(city.id)
                        }
                    }
                }
            }
        }
    }
}

/** Collects per-row cached weather lazily, keyed by city id. */
@Composable
private fun WeatherRow(
    city: City,
    weatherProvider: (String) -> Flow<CachedWeather?>,
    selected: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    val weatherFlow = remember(city.id) { weatherProvider(city.id) }
    val weather by weatherFlow.collectAsStateWithLifecycle(initialValue = null)
    LocationRow(
        city = city,
        weather = weather,
        selected = selected,
        isCurrent = isCurrent,
        onClick = onClick
    )
}

@Composable
private fun EmptyResults(query: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.locations_no_matches, query),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 48.dp),
        )
    }
}
