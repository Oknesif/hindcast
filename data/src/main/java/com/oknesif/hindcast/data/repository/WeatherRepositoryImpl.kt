package com.oknesif.hindcast.data.repository

import com.oknesif.hindcast.data.local.WeatherCacheDao
import com.oknesif.hindcast.data.local.WeatherCacheEntity
import com.oknesif.hindcast.data.local.model.toCache
import com.oknesif.hindcast.data.local.model.toDomain
import com.oknesif.hindcast.data.remote.OpenMeteoApi
import com.oknesif.hindcast.data.remote.assembleWeatherSnapshot
import com.oknesif.hindcast.domain.model.CachedWeather
import com.oknesif.hindcast.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val api: OpenMeteoApi,
    private val cacheDao: WeatherCacheDao,
    private val clock: Clock,
) : WeatherRepository {

    override fun observeWeather(cityId: String): Flow<CachedWeather?> =
        cacheDao.observe(cityId).map { entity ->
            entity?.let { CachedWeather(it.snapshot.toDomain(), it.fetchedAt) }
        }

    override suspend fun refresh(
        cityId: String,
        latitude: Double,
        longitude: Double
    ): Result<Unit> =
        try {
            val dto = api.getForecast(latitude = latitude, longitude = longitude)
            val snapshot = assembleWeatherSnapshot(dto)
            cacheDao.upsert(WeatherCacheEntity(cityId, snapshot.toCache(), clock.millis()))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e // never swallow cancellation — keep structured concurrency intact
        } catch (e: Exception) {
            Result.failure(e)
        }
}
