package com.oknesif.hindcast.feature.locations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oknesif.hindcast.domain.model.City
import com.oknesif.hindcast.domain.model.LocationSource
import com.oknesif.hindcast.domain.model.CachedWeather
import com.oknesif.hindcast.domain.repository.LocationRepository
import com.oknesif.hindcast.domain.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class LocationsViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val weatherRepository: WeatherRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")

    private val search: Flow<Pair<String, List<City>>> = query
        .debounce(250)
        .flatMapLatest { q ->
            if (q.isBlank()) {
                flowOf(q to emptyList())
            } else {
                flow { emit(q to locationRepository.searchCities(q)) }
            }
        }

    val uiState: StateFlow<LocationsUiState> = combine(
        query,
        search,
        locationRepository.observeSavedCities(),
        locationRepository.observeCurrentLocation(),
        locationRepository.observeSelectedLocationId(),
    ) { query, search, saved, current, selectedId ->
        val (resultsQuery, results) = search
        val savedIds = saved.mapTo(HashSet()) { it.id }
        LocationsUiState(
            query = query,
            searchResults = results.filterNot { it.id in savedIds },
            savedCities = saved,
            currentLocation = current,
            selectedId = selectedId,
            searchSettled = resultsQuery == query, // results correspond to the current query
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LocationsUiState())

    init {
        // If the current location isn't hydrated yet (e.g. a saved city was selected and the app
        // relaunched), resolve it via IP so the current-location row appears. Does NOT change the
        // selection — the user taps the row to select it.
        viewModelScope.launch {
            if (locationRepository.observeCurrentLocation().first() == null) {
                locationRepository.resolveCurrentLocationViaIp()
            }
        }
    }

    /** Cached weather for a row (lazy, per visible row). Null until that city has been fetched. */
    fun weatherFor(cityId: String): Flow<CachedWeather?> = weatherRepository.observeWeather(cityId)

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun clearQuery() {
        query.value = ""
    }

    fun selectCity(id: String) {
        viewModelScope.launch { locationRepository.selectLocation(id) }
    }

    /** Add a searched city to saved, select it. */
    fun addAndSelect(city: City) {
        viewModelScope.launch {
            locationRepository.addSavedCity(city.copy(source = LocationSource.SAVED))
            locationRepository.selectLocation(city.id)
        }
    }
}
