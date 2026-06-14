package com.oknesif.hindcast.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.oknesif.hindcast.data.local.model.toCache
import com.oknesif.hindcast.data.local.model.toDomain
import com.oknesif.hindcast.domain.model.Condition
import com.oknesif.hindcast.domain.model.ForecastDay
import com.oknesif.hindcast.domain.model.WeatherSnapshot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HindcastDatabaseTest {

    private lateinit var db: HindcastDatabase

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            HindcastDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun teardown() = db.close()

    @Test
    fun citiesCrudAndObserve() = runTest {
        val dao = db.cityDao()
        assertEquals(emptyList<CityEntity>(), dao.observeCities().first())

        dao.upsert(CityEntity("london", "London", "England", 51.5, -0.12))
        dao.upsert(CityEntity("tokyo", "Tokyo", "Japan", 35.7, 139.7))
        assertEquals(listOf("London", "Tokyo"), dao.observeCities().first().map { it.name })

        assertEquals("London", dao.getById("london")?.name)

        dao.deleteById("london")
        assertEquals(listOf("Tokyo"), dao.observeCities().first().map { it.name })
    }

    @Test
    fun observeCityByIdEmitsTheRow() = runTest {
        val dao = db.cityDao()
        assertNull(dao.observeById("current").first())

        dao.upsert(CityEntity("current", "Berlin", "Germany", 52.5, 13.4))
        assertEquals("Berlin", dao.observeById("current").first()?.name)
    }

    @Test
    fun appStateSelectionUpsertReplacesSingleRow() = runTest {
        val dao = db.appStateDao()
        assertNull(dao.observeSelectedId().first())

        dao.upsert(AppStateEntity(selectedLocationId = "current"))
        assertEquals("current", dao.observeSelectedId().first())

        dao.upsert(AppStateEntity(selectedLocationId = "tokyo"))
        assertEquals("tokyo", dao.observeSelectedId().first())
    }

    @Test
    fun weatherCacheUpsertAndJsonRoundTrip() = runTest {
        val dao = db.weatherCacheDao()
        assertNull(dao.observe("current").first())

        val snapshot = WeatherSnapshot(
            currentTemp = 17,
            feelsLike = 16,
            condition = Condition.PARTLY_CLOUDY,
            isDay = true,
            todayLow = 13,
            todayHigh = 20,
            yesterdayTempSameHour = 14,
            days = listOf(ForecastDay("Today", Condition.PARTLY_CLOUDY, 13, 20)),
        )
        dao.upsert(WeatherCacheEntity("current", snapshot.toCache(), fetchedAt = 1000L))

        val row = dao.observe("current").first()
        // proves the JSON TypeConverter round-trips through the data-layer cache model
        assertEquals(snapshot, row?.snapshot?.toDomain())
        assertEquals(1000L, row?.fetchedAt)
        assertEquals(3, row?.snapshot?.toDomain()?.delta) // computed property restored on map-back
    }
}
