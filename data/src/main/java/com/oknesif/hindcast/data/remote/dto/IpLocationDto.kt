package com.oknesif.hindcast.data.remote.dto

import kotlinx.serialization.Serializable

/** ipwho.is response (verified fields). `success=false` indicates a failed lookup. */
@Serializable
data class IpLocationDto(
    val success: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val city: String? = null,
    val region: String? = null,
    val country: String? = null,
)
