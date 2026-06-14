package com.oknesif.hindcast.feature.main

import com.oknesif.hindcast.domain.model.City
import com.oknesif.hindcast.domain.model.Condition
import com.oknesif.hindcast.domain.model.LocationSource
import com.oknesif.hindcast.domain.model.WeatherSnapshot
import com.oknesif.hindcast.domain.model.CachedWeather
import com.oknesif.hindcast.domain.repository.LocationRepository
import com.oknesif.hindcast.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

private val snapshot =
    WeatherSnapshot(17, 16, Condition.PARTLY_CLOUDY, true, 13, 20, 14, emptyList())

class FakeLocationRepository(
    selectedId: String? = null,
    savedCities: List<City> = emptyList(),
) : LocationRepository {
    val selected = MutableStateFlow(selectedId)
    val saved = MutableStateFlow(savedCities)
    val current = MutableStateFlow<City?>(null)
    var ipResult: City? = null

    override fun observeSavedCities() = saved
    override fun observeSelectedLocationId() = selected
    override fun observeCurrentLocation() = current
    override suspend fun selectLocation(id: String) {
        selected.value = id
    }

    override suspend fun addSavedCity(city: City) {
        saved.value = saved.value + city
    }

    override suspend fun removeSavedCity(id: String) {
        saved.value = saved.value.filterNot { it.id == id }
    }

    override suspend fun getSavedCity(id: String) = saved.value.firstOrNull { it.id == id }
    override suspend fun searchCities(query: String) = emptyList<City>()
    override suspend fun resolveCurrentLocationViaIp(): City? =
        ipResult?.also { current.value = it }
}

class FakeWeatherRepository : WeatherRepository {
    val cache = MutableStateFlow<Map<String, CachedWeather>>(emptyMap())
    var refreshResult: Result<Unit> = Result.success(Unit)
    var snapshotToCache: WeatherSnapshot? = snapshot
    val refreshedCityIds = mutableListOf<String>()
    override fun observeWeather(cityId: String): Flow<CachedWeather?> = cache.map { it[cityId] }
    override suspend fun refresh(
        cityId: String,
        latitude: Double,
        longitude: Double
    ): Result<Unit> {
        refreshedCityIds += cityId
        if (refreshResult.isSuccess) {
            snapshotToCache?.let {
                cache.value = cache.value + (cityId to CachedWeather(it, 1000L))
            }
        }
        return refreshResult
    }
}

class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Fixed 5 minutes after the cached fetchedAt (1000L) so freshness renders "Updated 5 min ago".
    private val fixedClock = Clock.fixed(Instant.ofEpochMilli(1000L + 5 * 60_000L), ZoneOffset.UTC)

    /** Single tick → combine emits once and `advanceUntilIdle()` still terminates. */
    private fun viewModel(location: LocationRepository, weather: WeatherRepository) =
        MainViewModel(location, weather, fixedClock, flowOf(Unit))

    private val ipCity =
        City(City.CURRENT_LOCATION_ID, "Barcelona", "Catalunya", 41.39, 2.17, LocationSource.IP)

    @Test
    fun bootstrapResolvesIpThenShowsContent() = runTest {
        val location = FakeLocationRepository().apply { ipResult = ipCity }
        val weather = FakeWeatherRepository()
        val vm = viewModel(location, weather)

        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state is MainUiState.Content)
        assertEquals("Barcelona", (state as MainUiState.Content).cityName)
        assertEquals(17, state.weather.currentTemp)
        // Freshness is computed from the injected clock (fetchedAt 1000L, clock +5min) → 5 min ago.
        assertEquals(5L, state.elapsed.inWholeMinutes)
        assertTrue(!state.stale)
        job.cancel()
    }

    @Test
    fun bootstrapIpFailureShowsEmpty() = runTest {
        val location = FakeLocationRepository().apply { ipResult = null }
        val vm = viewModel(location, FakeWeatherRepository())

        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()

        assertEquals(MainUiState.Empty, vm.uiState.value)
        job.cancel()
    }

    @Test
    fun selectedSavedCityShowsItsContent() = runTest {
        val tokyo = City("tokyo", "Tokyo", "Japan", 35.7, 139.7, LocationSource.SAVED)
        val location = FakeLocationRepository(selectedId = "tokyo", savedCities = listOf(tokyo))
        val vm = viewModel(location, weather = FakeWeatherRepository())

        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state is MainUiState.Content)
        assertEquals("Tokyo", (state as MainUiState.Content).cityName)
        job.cancel()
    }

    @Test
    fun refreshFailureWithCacheShowsStaleContent() = runTest {
        val tokyo = City("tokyo", "Tokyo", "Japan", 35.7, 139.7, LocationSource.SAVED)
        val location = FakeLocationRepository(selectedId = "tokyo", savedCities = listOf(tokyo))
        val weather = FakeWeatherRepository()
        weather.cache.value = mapOf("tokyo" to CachedWeather(snapshot, 1000L))
        weather.refreshResult = Result.failure(RuntimeException("offline"))
        val vm = viewModel(location, weather)

        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state is MainUiState.Content)
        assertTrue((state as MainUiState.Content).stale)
        job.cancel()
    }

    @Test
    fun refreshFailureNoCacheShowsError() = runTest {
        val tokyo = City("tokyo", "Tokyo", "Japan", 35.7, 139.7, LocationSource.SAVED)
        val location = FakeLocationRepository(selectedId = "tokyo", savedCities = listOf(tokyo))
        val weather = FakeWeatherRepository().apply {
            refreshResult = Result.failure(RuntimeException("offline"))
            snapshotToCache = null
        }
        val vm = viewModel(location, weather)

        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()

        assertTrue(vm.uiState.value is MainUiState.Error)
        job.cancel()
    }

    @Test
    fun switchingCityClearsPreviousCitysStaleFlag() = runTest {
        val a = City("a", "A", "", 1.0, 1.0, LocationSource.SAVED)
        val b = City("b", "B", "", 2.0, 2.0, LocationSource.SAVED)
        val location = FakeLocationRepository(selectedId = "a", savedCities = listOf(a, b))
        val weather = FakeWeatherRepository()
        weather.cache.value = mapOf("a" to CachedWeather(snapshot, 1000L)) // A has cache
        weather.refreshResult = Result.failure(RuntimeException("offline")) // refresh fails
        val vm = viewModel(location, weather)

        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()
        assertTrue((vm.uiState.value as MainUiState.Content).stale) // A: cache + failed → stale

        location.selected.value = "b" // switch to B (no cache)
        advanceUntilIdle()
        assertEquals(MainUiState.Loading, vm.uiState.value) // B must NOT show A's failure as Error
        job.cancel()
    }

    @Test
    fun relaunchWithCurrentSelectedButNotInMemoryResolvesIpAndShowsContent() = runTest {
        // Relaunch state: "current" persisted as selection, but the in-memory current City is gone.
        val location = FakeLocationRepository(selectedId = City.CURRENT_LOCATION_ID).apply {
            ipResult = ipCity
        }
        val vm = viewModel(location, FakeWeatherRepository())

        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state is MainUiState.Content)
        assertEquals("Barcelona", (state as MainUiState.Content).cityName)
        job.cancel()
    }

    @Test
    fun offlineWithPersistedCurrentShowsStaleContentNotEmpty() = runTest {
        // Relaunch offline: "current" selected, the persisted current city is present, IP fails.
        val persisted =
            City(City.CURRENT_LOCATION_ID, "Berlin", "Germany", 52.5, 13.4, LocationSource.IP)
        val location = FakeLocationRepository(selectedId = City.CURRENT_LOCATION_ID).apply {
            current.value = persisted // persisted current row survives offline
            ipResult = null // offline: IP resolution fails
        }
        val weather = FakeWeatherRepository()
        weather.cache.value = mapOf(City.CURRENT_LOCATION_ID to CachedWeather(snapshot, 1000L))
        weather.refreshResult = Result.failure(RuntimeException("offline"))
        val vm = viewModel(location, weather)

        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state is MainUiState.Content) // NOT Empty
        assertEquals("Berlin", (state as MainUiState.Content).cityName)
        assertTrue(state.stale)
        job.cancel()
    }

    @Test
    fun onlineReResolvesIpEvenWhenCurrentAlreadyPersisted() = runTest {
        // A stale persisted current exists, but online bootstrap must still refresh it via IP.
        val stale =
            City(City.CURRENT_LOCATION_ID, "OldTown", "", 0.0, 0.0, LocationSource.IP)
        val location = FakeLocationRepository(selectedId = City.CURRENT_LOCATION_ID).apply {
            current.value = stale
            ipResult = ipCity // fresh resolution → Barcelona
        }
        val vm = viewModel(location, FakeWeatherRepository())

        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state is MainUiState.Content)
        assertEquals("Barcelona", (state as MainUiState.Content).cityName) // refreshed, not stale persisted
        job.cancel()
    }

    @Test
    fun selectingStaleSavedCityRefreshesSilently() = runTest {
        val a = City("a", "A", "", 1.0, 1.0, LocationSource.SAVED)
        val b = City("b", "B", "", 2.0, 2.0, LocationSource.SAVED)
        val location = FakeLocationRepository(selectedId = "a", savedCities = listOf(a, b))
        val weather = FakeWeatherRepository()
        // Both cached at 1000L; under a clock at 2_000_000L that's ~33 min old (> 30 min stale).
        weather.cache.value = mapOf(
            "a" to CachedWeather(snapshot, 1000L),
            "b" to CachedWeather(snapshot, 1000L),
        )
        val staleClock = Clock.fixed(Instant.ofEpochMilli(2_000_000L), ZoneOffset.UTC)
        val vm = MainViewModel(location, weather, staleClock, flowOf(Unit))

        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()
        weather.refreshedCityIds.clear() // ignore the bootstrap refresh of "a"

        location.selected.value = "b" // switch to the stale city
        advanceUntilIdle()

        assertTrue(weather.refreshedCityIds.contains("b")) // refreshed
        assertTrue(!vm.isRefreshing.value) // ...silently — no pull indicator
        assertTrue(vm.uiState.value is MainUiState.Content) // stale cache still shown
        job.cancel()
    }

    @Test
    fun selectingFreshSavedCityDoesNotRefresh() = runTest {
        val a = City("a", "A", "", 1.0, 1.0, LocationSource.SAVED)
        val b = City("b", "B", "", 2.0, 2.0, LocationSource.SAVED)
        val location = FakeLocationRepository(selectedId = "a", savedCities = listOf(a, b))
        val weather = FakeWeatherRepository()
        // fixedClock is 301000L; b cached at 301000L → age 0 (fresh, < 30 min).
        weather.cache.value = mapOf(
            "a" to CachedWeather(snapshot, 1000L),
            "b" to CachedWeather(snapshot, 301000L),
        )
        val vm = viewModel(location, weather)

        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()
        weather.refreshedCityIds.clear()

        location.selected.value = "b"
        advanceUntilIdle()

        assertTrue(!weather.refreshedCityIds.contains("b")) // fresh → not refreshed
        job.cancel()
    }
}
