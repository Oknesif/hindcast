package com.oknesif.hindcast.data.local.model

import com.oknesif.hindcast.domain.model.Condition
import com.oknesif.hindcast.domain.model.ForecastDay
import com.oknesif.hindcast.domain.model.WeatherSnapshot
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherSnapshotCacheMappingTest {

    private val json = Json { ignoreUnknownKeys = true }

    private val snapshot = WeatherSnapshot(
        currentTemp = 17,
        feelsLike = 16,
        condition = Condition.PARTLY_CLOUDY,
        isDay = true,
        todayLow = 13,
        todayHigh = 20,
        yesterdayTempSameHour = 14,
        days = listOf(ForecastDay("Today", Condition.RAIN, 13, 20)),
    )

    @Test
    fun domainToCacheToDomainRoundTrips() {
        assertEquals(snapshot, snapshot.toCache().toDomain())
    }

    @Test
    fun legacyJsonShapeStillDecodes() {
        // The previous @Serializable enum serialized conditions as their names; the cache model
        // must decode that exact shape so existing cached rows survive the migration.
        val legacy = """
            {"currentTemp":17,"feelsLike":16,"condition":"PARTLY_CLOUDY","isDay":true,
             "todayLow":13,"todayHigh":20,"yesterdayTempSameHour":14,
             "days":[{"dayLabel":"Today","condition":"RAIN","low":13,"high":20}]}
        """.trimIndent()

        val decoded = json.decodeFromString(WeatherSnapshotCache.serializer(), legacy).toDomain()

        assertEquals(snapshot, decoded)
    }

    @Test
    fun unknownConditionNameMapsToUnknown() {
        val cache = snapshot.toCache().copy(condition = "NOT_A_REAL_CONDITION")
        assertEquals(Condition.UNKNOWN, cache.toDomain().condition)
    }
}
