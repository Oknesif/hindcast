package com.oknesif.hindcast.domain.model

/** Cached weather plus when it was fetched. */
data class CachedWeather(
    val snapshot: WeatherSnapshot,
    val fetchedAt: Long,
)
