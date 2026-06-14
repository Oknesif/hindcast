package com.oknesif.hindcast.domain.model

import com.oknesif.hindcast.domain.model.City.Companion.CURRENT_LOCATION_ID

/**
 * A location the app can show weather for. The current location is a single slot with the
 * fixed id [CURRENT_LOCATION_ID]; saved cities have their own ids.
 */
data class City(
    val id: String,
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val source: LocationSource,
) {
    companion object {
        /** The id of the single current-location slot (IP-sourced). */
        const val CURRENT_LOCATION_ID = "current"
    }
}
