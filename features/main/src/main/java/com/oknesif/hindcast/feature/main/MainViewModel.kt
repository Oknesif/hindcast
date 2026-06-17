package com.oknesif.hindcast.feature.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oknesif.hindcast.domain.model.City
import com.oknesif.hindcast.domain.repository.LocationRepository
import com.oknesif.hindcast.domain.repository.WeatherRepository
import com.oknesif.hindcast.feature.main.ui.freshness
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MainViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val weatherRepository: WeatherRepository,
    private val clock: Clock,
    private val ticks: Flow<Unit>,
) : ViewModel() {

    private val bootstrapping = MutableStateFlow(true)

    /** The id of the city whose last refresh failed (or null). Scoping failure to its own
     *  city means a previous city's failure never appears on a newly-selected one. */
    private val failedCityId = MutableStateFlow<String?>(null)

    /** The location whose weather is currently shown: the selected saved city, or the current location. */
    private val activeCity: Flow<City?> = combine(
        locationRepository.observeSelectedLocationId(),
        locationRepository.observeSavedCities(),
        locationRepository.observeCurrentLocation(),
    ) { selectedId, saved, current ->
        when (selectedId) {
            null, City.CURRENT_LOCATION_ID -> current
            else -> saved.firstOrNull { it.id == selectedId }
        }
    }

    val uiState: StateFlow<MainUiState> =
        combine(activeCity, bootstrapping, failedCityId) { city, booting, failedId ->
            Triple(city, booting, failedId)
        }.flatMapLatest { (city, booting, failedId) ->
            when {
                city == null && booting -> flowOf(MainUiState.Loading)
                city == null -> flowOf(MainUiState.Empty)
                // [ticks] re-runs this on a timer so the relative "X min ago" stays current.
                else -> combine(weatherRepository.observeWeather(city.id), ticks) { cached, _ ->
                    val failed = failedId == city.id
                    when {
                        cached != null -> {
                            val f = freshness(cached.fetchedAt, clock.millis())
                            MainUiState.Content(
                                cityName = city.name,
                                weather = cached.snapshot,
                                elapsed = f.elapsed,
                                date = f.date,
                                stale = failed,
                            )
                        }

                        failed -> MainUiState.Error(city.name)
                        else -> MainUiState.Loading
                    }
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState.Loading)

    /** Cached weather older than this is silently refreshed when its city becomes active. */
    private val staleAfter = 30.minutes

    init {
        viewModelScope.launch {
            val selectedId = locationRepository.observeSelectedLocationId().first()
            val current = locationRepository.observeCurrentLocation().first()
            // When the current-location slot is active, refresh it via IP (online) and persist it.
            // Offline, resolution returns null and the persisted current city remains as the
            // fallback, so we can still select it and show its cached weather.
            if (selectedId == null || selectedId == City.CURRENT_LOCATION_ID) {
                val ipCity = locationRepository.resolveCurrentLocationViaIp()
                if (ipCity != null || current != null) {
                    locationRepository.selectLocation(City.CURRENT_LOCATION_ID)
                }
            }
            bootstrapping.value = false
            refresh()

            // Then keep watching: when the user switches to a city whose cached weather is stale
            // (> [staleAfter]), refresh it silently — the stale cache stays on screen, no spinner.
            activeCity
                .filterNotNull()
                .distinctUntilChangedBy { it.id }
                .drop(1) // the initial city is handled by the bootstrap refresh above
                .collect { city ->
                    val cached = weatherRepository.observeWeather(city.id).first()
                    val outdated = cached != null &&
                        (clock.millis() - cached.fetchedAt).milliseconds >= staleAfter
                    if (cached == null || outdated) refresh() // silent (showIndicator defaults to false)
                }
        }
    }

    private val refreshing = AtomicBoolean(false)
    private val _isRefreshing = MutableStateFlow(false)

    /** True only while a *user-initiated* refresh is in flight — drives the pull-to-refresh
     *  indicator. The bootstrap/retry refresh runs silently so the spinner isn't shown on launch. */
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    /** Fetch fresh weather for the active city; ignores re-entrant calls while one is in flight.
     *  [showIndicator] is true for pull-to-refresh so the indicator appears; false otherwise. */
    fun refresh(showIndicator: Boolean = false) {
        if (!refreshing.compareAndSet(false, true)) return
        if (showIndicator) _isRefreshing.value = true
        viewModelScope.launch {
            try {
                val city = activeCity.first() ?: return@launch
                val result = weatherRepository.refresh(city.id, city.latitude, city.longitude)
                failedCityId.value = if (result.isFailure) city.id else null
            } finally {
                refreshing.set(false)
                _isRefreshing.value = false
            }
        }
    }
}

private val FRESHNESS_TICK = 30.seconds

/** Provides the heartbeat that keeps the Main footer's relative time ("X min ago") current.
 *  Co-located with [MainViewModel] (no qualifier — it's the only `Flow<Unit>` binding). */
@Module
@InstallIn(ViewModelComponent::class)
internal object FreshnessTickerModule {
    @Provides
    fun freshnessTicker(): Flow<Unit> = flow {
        while (true) {
            emit(Unit)
            delay(FRESHNESS_TICK)
        }
    }
}
