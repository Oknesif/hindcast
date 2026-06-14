package com.oknesif.hindcast.data.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.annotation.RequiresApi
import com.oknesif.hindcast.domain.model.City
import com.oknesif.hindcast.domain.model.LocationSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume

class AndroidLocationGeocoder @Inject constructor(
    @ApplicationContext private val context: Context,
) : LocationGeocoder {

    override suspend fun search(query: String): List<City> {
        if (query.isBlank()) return emptyList()
        val geocoder = Geocoder(context, Locale.getDefault())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            searchAsync(geocoder, query)
        } else {
            searchBlocking(geocoder, query)
        }
    }

    /** API 33+: the non-blocking callback API. */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private suspend fun searchAsync(geocoder: Geocoder, query: String): List<City> =
        suspendCancellableCoroutine { cont ->
            geocoder.getFromLocationName(query, MAX_RESULTS, object : Geocoder.GeocodeListener {
                override fun onGeocode(addresses: MutableList<Address>) {
                    if (cont.isActive) cont.resume(addresses.toCities(query))
                }

                override fun onError(errorMessage: String?) {
                    if (cont.isActive) cont.resume(emptyList())
                }
            })
        }

    /** API 26–32: the deprecated blocking API, off the main thread. */
    @Suppress("DEPRECATION")
    private suspend fun searchBlocking(geocoder: Geocoder, query: String): List<City> =
        withContext(Dispatchers.IO) {
            try {
                geocoder.getFromLocationName(query, MAX_RESULTS).orEmpty().toCities(query)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emptyList()
            }
        }

    private fun List<Address>.toCities(query: String): List<City> =
        filter { it.hasLatitude() && it.hasLongitude() }.map { addr ->
            City(
                id = "${addr.latitude},${addr.longitude}",
                name = addr.locality ?: addr.subAdminArea ?: addr.featureName ?: query,
                region = addr.adminArea ?: addr.countryName.orEmpty(),
                latitude = addr.latitude,
                longitude = addr.longitude,
                source = LocationSource.SAVED,
            )
        }

    private companion object {
        const val MAX_RESULTS = 3
    }
}
