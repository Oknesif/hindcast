package com.oknesif.hindcast.data.repository

import com.oknesif.hindcast.data.local.AppStateDao
import com.oknesif.hindcast.data.local.AppStateEntity
import com.oknesif.hindcast.data.local.CityDao
import com.oknesif.hindcast.data.local.toCity
import com.oknesif.hindcast.data.local.toEntity
import com.oknesif.hindcast.data.location.LocationGeocoder
import com.oknesif.hindcast.data.remote.IpLocationDataSource
import com.oknesif.hindcast.domain.model.City
import com.oknesif.hindcast.domain.model.LocationSource
import com.oknesif.hindcast.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationRepositoryImpl @Inject constructor(
    private val cityDao: CityDao,
    private val appStateDao: AppStateDao,
    private val geocoder: LocationGeocoder,
    private val ipLocation: IpLocationDataSource,
) : LocationRepository {

    // Saved cities exclude the current-location row, which shares the `cities` table but is
    // surfaced separately via observeCurrentLocation().
    override fun observeSavedCities(): Flow<List<City>> =
        cityDao.observeCities().map { list ->
            list.filterNot { it.id == City.CURRENT_LOCATION_ID }.map { it.toCity() }
        }

    override fun observeSelectedLocationId(): Flow<String?> = appStateDao.observeSelectedId()

    // The current location is persisted in the `cities` table under CURRENT_LOCATION_ID so it
    // survives relaunch and is selectable offline; it is read back with the IP source.
    override fun observeCurrentLocation(): Flow<City?> =
        cityDao.observeById(City.CURRENT_LOCATION_ID)
            .map { it?.toCity()?.copy(source = LocationSource.IP) }

    override suspend fun selectLocation(id: String) =
        appStateDao.upsert(AppStateEntity(selectedLocationId = id))

    override suspend fun addSavedCity(city: City) = cityDao.upsert(city.toEntity())

    override suspend fun removeSavedCity(id: String) = cityDao.deleteById(id)

    override suspend fun getSavedCity(id: String): City? =
        if (id == City.CURRENT_LOCATION_ID) null else cityDao.getById(id)?.toCity()

    override suspend fun searchCities(query: String): List<City> = geocoder.search(query)

    override suspend fun resolveCurrentLocationViaIp(): City? =
        ipLocation.currentLocation()?.also { cityDao.upsert(it.toEntity()) }
}
