package com.oknesif.hindcast.feature.locations

import com.oknesif.hindcast.domain.model.City
import com.oknesif.hindcast.domain.model.LocationSource
import com.oknesif.hindcast.domain.model.CachedWeather
import com.oknesif.hindcast.domain.repository.LocationRepository
import com.oknesif.hindcast.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FakeLocationRepository(
    saved: List<City> = emptyList(),
    var searchResult: List<City> = emptyList(),
) : LocationRepository {
    val savedFlow = MutableStateFlow(saved)
    val selected = MutableStateFlow<String?>(null)
    val current = MutableStateFlow<City?>(null)
    var ipResult: City? = null

    override fun observeSavedCities() = savedFlow
    override fun observeSelectedLocationId() = selected
    override fun observeCurrentLocation() = current
    override suspend fun selectLocation(id: String) {
        selected.value = id
    }

    override suspend fun addSavedCity(city: City) {
        savedFlow.value = savedFlow.value + city
    }

    override suspend fun removeSavedCity(id: String) {
        savedFlow.value = savedFlow.value.filterNot { it.id == id }
    }

    override suspend fun getSavedCity(id: String) = savedFlow.value.firstOrNull { it.id == id }
    override suspend fun searchCities(query: String) = searchResult
    override suspend fun resolveCurrentLocationViaIp(): City? = ipResult?.also { current.value = it }
}

class FakeWeatherRepository : WeatherRepository {
    override fun observeWeather(cityId: String): Flow<CachedWeather?> = flowOf(null)
    override suspend fun refresh(cityId: String, latitude: Double, longitude: Double) =
        Result.success(Unit)
}

class LocationsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun city(id: String, name: String) = City(id, name, "", 0.0, 0.0, LocationSource.SAVED)

    @Test
    fun searchAfterDebounceExcludesAlreadySaved() = runTest {
        val tokyo = city("tokyo", "Tokyo")
        val paris = city("paris", "Paris")
        val location =
            FakeLocationRepository(saved = listOf(tokyo), searchResult = listOf(tokyo, paris))
        val vm = LocationsViewModel(location, FakeWeatherRepository())
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onQueryChange("p")
        advanceTimeBy(300)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state.isSearching)
        assertEquals(
            listOf("Paris"),
            state.searchResults.map { it.name }
        ) // tokyo excluded (already saved)
        job.cancel()
    }

    @Test
    fun selectCityWritesSelection() = runTest {
        val location = FakeLocationRepository()
        val vm = LocationsViewModel(location, FakeWeatherRepository())
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.selectCity("tokyo")
        advanceUntilIdle()

        assertEquals("tokyo", vm.uiState.value.selectedId)
        job.cancel()
    }

    @Test
    fun addAndSelectAddsThenSelects() = runTest {
        val paris = city("paris", "Paris")
        val location = FakeLocationRepository()
        val vm = LocationsViewModel(location, FakeWeatherRepository())
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.addAndSelect(paris)
        advanceUntilIdle()

        assertEquals(listOf("Paris"), vm.uiState.value.savedCities.map { it.name })
        assertEquals("paris", vm.uiState.value.selectedId)
        job.cancel()
    }

    @Test
    fun autoResolvesCurrentLocationOnOpenWhenUnresolved() = runTest {
        val ip =
            City(City.CURRENT_LOCATION_ID, "Barcelona", "Catalunya", 41.39, 2.17, LocationSource.IP)
        // A saved city is selected and the current location isn't hydrated (relaunch scenario).
        val location = FakeLocationRepository().apply {
            selected.value = "tokyo"
            ipResult = ip
        }
        val vm = LocationsViewModel(location, FakeWeatherRepository())
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        advanceUntilIdle()

        assertEquals(ip, vm.uiState.value.currentLocation) // row now appears
        assertEquals("tokyo", vm.uiState.value.selectedId) // selection unchanged (no auto-select)
        job.cancel()
    }

    @Test
    fun doesNotReResolveWhenCurrentAlreadySet() = runTest {
        val existing =
            City(City.CURRENT_LOCATION_ID, "Barcelona", "Catalunya", 41.39, 2.17, LocationSource.IP)
        val other =
            City(City.CURRENT_LOCATION_ID, "London", "England", 51.5, -0.12, LocationSource.IP)
        val location = FakeLocationRepository().apply {
            current.value = existing
            ipResult = other // would overwrite if init re-resolved
        }
        val vm = LocationsViewModel(location, FakeWeatherRepository())
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        advanceUntilIdle()

        assertEquals(existing, vm.uiState.value.currentLocation)
        job.cancel()
    }
}
