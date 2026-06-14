package com.oknesif.hindcast.data.repository

import com.oknesif.hindcast.data.local.WeatherCacheDao
import com.oknesif.hindcast.data.local.WeatherCacheEntity
import com.oknesif.hindcast.data.remote.OpenMeteoApi
import com.oknesif.hindcast.data.remote.dto.CurrentDto
import com.oknesif.hindcast.data.remote.dto.DailyDto
import com.oknesif.hindcast.data.remote.dto.HourlyDto
import com.oknesif.hindcast.data.remote.dto.OpenMeteoResponseDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class WeatherRepositoryImplTest {

    private val sampleResponse = OpenMeteoResponseDto(
        current = CurrentDto("2026-06-11T14:00", 17.4, 16.2, 2, 1),
        hourly = HourlyDto(listOf("2026-06-10T14:00", "2026-06-11T14:00"), listOf(14.0, 17.4)),
        daily = DailyDto(
            listOf("2026-06-10", "2026-06-11", "2026-06-12"),
            listOf(3, 2, 61),
            listOf(19.0, 20.4, 18.0),
            listOf(11.0, 12.6, 13.0),
        ),
    )

    private class FakeApi(
        var response: OpenMeteoResponseDto?,
        var error: Throwable? = null
    ) : OpenMeteoApi {
        var calls = 0
        override suspend fun getForecast(
            latitude: Double,
            longitude: Double,
            current: String,
            hourly: String,
            daily: String,
            pastDays: Int,
            forecastDays: Int,
            timezone: String,
        ): OpenMeteoResponseDto {
            calls++
            error?.let { throw it }
            return response!!
        }
    }

    private class FakeCacheDao : WeatherCacheDao {
        val rows = MutableStateFlow<Map<String, WeatherCacheEntity>>(emptyMap())
        override fun observe(cityId: String): Flow<WeatherCacheEntity?> = rows.map { it[cityId] }
        override suspend fun upsert(entity: WeatherCacheEntity) {
            rows.value = rows.value + (entity.cityId to entity)
        }
    }

    private val fixedClock = Clock.fixed(Instant.ofEpochMilli(5000L), ZoneOffset.UTC)

    @Test
    fun refreshFetchesAssemblesAndCachesWithTimestamp() = runTest {
        val api = FakeApi(sampleResponse)
        val dao = FakeCacheDao()
        val repo = WeatherRepositoryImpl(api, dao, fixedClock)

        val result = repo.refresh("current", 51.5, -0.12)

        assertTrue(result.isSuccess)
        val cached = repo.observeWeather("current").first()
        assertEquals(17, cached?.snapshot?.currentTemp)
        assertEquals(3, cached?.snapshot?.delta) // 17 - 14
        assertEquals(5000L, cached?.fetchedAt)
    }

    @Test
    fun observeEmitsNullBeforeAnyRefresh() = runTest {
        val repo = WeatherRepositoryImpl(FakeApi(sampleResponse), FakeCacheDao(), fixedClock)
        assertNull(repo.observeWeather("current").first())
    }

    @Test
    fun refreshFailureKeepsExistingCache() = runTest {
        val api = FakeApi(sampleResponse)
        val dao = FakeCacheDao()
        val repo = WeatherRepositoryImpl(api, dao, fixedClock)
        repo.refresh("current", 51.5, -0.12) // seed cache
        api.error = RuntimeException("offline")

        val result = repo.refresh("current", 51.5, -0.12) // fails

        assertTrue(result.isFailure)
        assertEquals(17, repo.observeWeather("current").first()?.snapshot?.currentTemp) // unchanged
    }
}
