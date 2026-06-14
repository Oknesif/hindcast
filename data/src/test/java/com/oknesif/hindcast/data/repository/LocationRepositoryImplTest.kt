package com.oknesif.hindcast.data.repository

import com.oknesif.hindcast.data.local.AppStateDao
import com.oknesif.hindcast.data.local.AppStateEntity
import com.oknesif.hindcast.data.local.CityDao
import com.oknesif.hindcast.data.local.CityEntity
import com.oknesif.hindcast.data.location.LocationGeocoder
import com.oknesif.hindcast.domain.model.City
import com.oknesif.hindcast.domain.model.LocationSource
import com.oknesif.hindcast.data.remote.IpLocationDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocationRepositoryImplTest {

    private class FakeCityDao : CityDao {
        val rows = MutableStateFlow<Map<String, CityEntity>>(emptyMap())
        override fun observeCities(): Flow<List<CityEntity>> =
            rows.map { it.values.sortedBy { c -> c.name } }

        override suspend fun getById(id: String): CityEntity? = rows.value[id]
        override fun observeById(id: String): Flow<CityEntity?> = rows.map { it[id] }
        override suspend fun upsert(city: CityEntity) {
            rows.value = rows.value + (city.id to city)
        }

        override suspend fun deleteById(id: String) {
            rows.value = rows.value - id
        }
    }

    private class FakeAppStateDao : AppStateDao {
        val selected = MutableStateFlow<String?>(null)
        override fun observeSelectedId(): Flow<String?> = selected
        override suspend fun upsert(state: AppStateEntity) {
            selected.value = state.selectedLocationId
        }
    }

    private class FakeGeocoder(val results: List<City> = emptyList()) : LocationGeocoder {
        override suspend fun search(query: String): List<City> = results
    }

    // IpLocationDataSource is a concrete class wrapping IpLocationApi; build one via a fake api
    // that reports `city` (or a failed lookup when null).
    private fun ipFake(city: City?): IpLocationDataSource {
        val api = object : com.oknesif.hindcast.data.remote.IpLocationApi {
            override suspend fun lookup() = com.oknesif.hindcast.data.remote.dto.IpLocationDto(
                success = city != null,
                latitude = city?.latitude,
                longitude = city?.longitude,
                city = city?.name,
                region = city?.region,
            )
        }
        return IpLocationDataSource(api)
    }

    @Test
    fun savedCitiesCrudFlowsThroughDao() = runTest {
        val cityDao = FakeCityDao()
        val r = LocationRepositoryImpl(
            cityDao,
            FakeAppStateDao(),
            FakeGeocoder(),
            ipFake(null)
        )
        assertEquals(emptyList<City>(), r.observeSavedCities().first())

        r.addSavedCity(City("paris", "Paris", "France", 48.8, 2.35, LocationSource.SAVED))
        assertEquals(listOf("Paris"), r.observeSavedCities().first().map { it.name })
        assertEquals("Paris", r.getSavedCity("paris")?.name)

        r.removeSavedCity("paris")
        assertEquals(emptyList<City>(), r.observeSavedCities().first())
    }

    @Test
    fun selectLocationWritesAppState() = runTest {
        val appState = FakeAppStateDao()
        val r = LocationRepositoryImpl(
            FakeCityDao(),
            appState,
            FakeGeocoder(),
            ipFake(null)
        )
        r.selectLocation("current")
        assertEquals("current", r.observeSelectedLocationId().first())
    }

    @Test
    fun resolveViaIpUpdatesCurrentLocation() = runTest {
        val city =
            City(City.CURRENT_LOCATION_ID, "Barcelona", "Catalunya", 41.39, 2.17, LocationSource.IP)
        val r = LocationRepositoryImpl(
            FakeCityDao(),
            FakeAppStateDao(),
            FakeGeocoder(),
            ipFake(city)
        )
        assertNull(r.observeCurrentLocation().first())
        val resolved = r.resolveCurrentLocationViaIp()
        assertEquals(city, resolved)
        assertEquals(city, r.observeCurrentLocation().first())
    }

    @Test
    fun persistedCurrentLocationSurvivesWithoutResolving() = runTest {
        // A previously-resolved current row is already in the cities table (e.g. relaunch/offline).
        val cityDao = FakeCityDao().apply {
            rows.value = mapOf(
                City.CURRENT_LOCATION_ID to CityEntity(
                    City.CURRENT_LOCATION_ID, "Berlin", "Germany", 52.5, 13.4
                )
            )
        }
        val r = LocationRepositoryImpl(cityDao, FakeAppStateDao(), FakeGeocoder(), ipFake(null))

        // No IP resolution; the persisted city is returned, reconstructed with the IP source.
        assertEquals(
            City(City.CURRENT_LOCATION_ID, "Berlin", "Germany", 52.5, 13.4, LocationSource.IP),
            r.observeCurrentLocation().first(),
        )
    }

    @Test
    fun savedCitiesExcludeTheCurrentLocationRow() = runTest {
        val cityDao = FakeCityDao()
        val r = LocationRepositoryImpl(cityDao, FakeAppStateDao(), FakeGeocoder(), ipFake(null))
        r.addSavedCity(City("paris", "Paris", "France", 48.8, 2.35, LocationSource.SAVED))
        cityDao.rows.value = cityDao.rows.value + (
            City.CURRENT_LOCATION_ID to CityEntity(
                City.CURRENT_LOCATION_ID, "Berlin", "Germany", 52.5, 13.4
            )
            )

        assertEquals(listOf("Paris"), r.observeSavedCities().first().map { it.name })
        assertEquals("Berlin", r.observeCurrentLocation().first()?.name)
    }
}
