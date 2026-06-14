package com.oknesif.hindcast.data.location

import com.oknesif.hindcast.domain.model.City

/** Forward (search) geocoding for the locations search field. */
interface LocationGeocoder {
    /** Forward search; returns candidate saved-style cities (id = lat,lon). */
    suspend fun search(query: String): List<City>
}
