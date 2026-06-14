package com.oknesif.hindcast.domain.model

/** Where a [City]'s coordinates came from. */
enum class LocationSource {
    /** A user-added saved city. */
    SAVED,

    /** The approximate current location resolved from IP geolocation (no permission). */
    IP,
}
