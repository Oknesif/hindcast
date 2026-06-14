package com.oknesif.hindcast.domain.repository

import com.oknesif.hindcast.domain.model.CachedWeather
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    /** Emits the cached weather for [cityId] (null until first cached), updating on every refresh. */
    fun observeWeather(cityId: String): Flow<CachedWeather?>

    /**
     * Fetches fresh weather for the given coordinates and upserts the cache under [cityId].
     * Returns success/failure; on failure the existing cache is left untouched.
     */
    suspend fun refresh(cityId: String, latitude: Double, longitude: Double): Result<Unit>
}
