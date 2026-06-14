package com.oknesif.hindcast.data.remote

import com.oknesif.hindcast.domain.model.City
import com.oknesif.hindcast.domain.model.LocationSource
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 * Resolves an approximate current location from the device's IP — no Android permission
 * needed. Returns a [City] in the [City.CURRENT_LOCATION_ID] slot with [LocationSource.IP],
 * or null if the lookup fails or lacks coordinates (caller falls back to the Empty state).
 */
@Suppress("ReturnCount")
class IpLocationDataSource @Inject constructor(
    private val api: IpLocationApi,
) {
    suspend fun currentLocation(): City? {
        val dto = try {
            api.lookup()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return null
        }
        if (!dto.success) return null
        val lat = dto.latitude ?: return null
        val lon = dto.longitude ?: return null
        return City(
            id = City.CURRENT_LOCATION_ID,
            name = dto.city ?: "Current location",
            region = dto.region ?: dto.country.orEmpty(),
            latitude = lat,
            longitude = lon,
            source = LocationSource.IP,
        )
    }
}
