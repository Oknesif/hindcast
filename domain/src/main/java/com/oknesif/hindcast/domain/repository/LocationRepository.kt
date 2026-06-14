package com.oknesif.hindcast.domain.repository

import com.oknesif.hindcast.domain.model.City
import kotlinx.coroutines.flow.Flow

/**
 * Owns saved cities, the selected-location id, and the live (non-persisted) current location.
 * The current location is resolved from IP (no permission required).
 */
interface LocationRepository {
    fun observeSavedCities(): Flow<List<City>>
    fun observeSelectedLocationId(): Flow<String?>
    fun observeCurrentLocation(): Flow<City?>

    suspend fun selectLocation(id: String)
    suspend fun addSavedCity(city: City)
    suspend fun removeSavedCity(id: String)
    suspend fun getSavedCity(id: String): City?

    /** Forward-geocode a search query into candidate cities. */
    suspend fun searchCities(query: String): List<City>

    /** Resolve the approximate current location via IP (no permission).
     *  Updates the current-location holder; returns it. */
    suspend fun resolveCurrentLocationViaIp(): City?
}
