package com.oknesif.hindcast.data.remote

import com.oknesif.hindcast.domain.model.Condition
import com.oknesif.hindcast.data.remote.dto.CurrentDto
import com.oknesif.hindcast.data.remote.dto.DailyDto
import com.oknesif.hindcast.data.remote.dto.HourlyDto
import com.oknesif.hindcast.data.remote.dto.OpenMeteoResponseDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeatherAssemblerTest {

    // Current time: 2026-06-11T14:00, 17°, feels 16°, partly cloudy (code 2), day.
    private fun response(
        currentTime: String = "2026-06-11T14:00",
        currentTemp: Double = 17.4,
        apparent: Double = 16.2,
        weatherCode: Int = 2,
        isDay: Int = 1,
        hourlyTimes: List<String> = listOf(
            "2026-06-10T13:00",
            "2026-06-10T14:00",
            "2026-06-11T14:00"
        ),
        hourlyTemps: List<Double> = listOf(10.0, 14.0, 17.4),
        dailyTimes: List<String> = listOf("2026-06-10", "2026-06-11", "2026-06-12", "2026-06-13"),
        dailyCodes: List<Int> = listOf(3, 2, 61, 0),
        dailyMax: List<Double> = listOf(19.0, 20.4, 18.0, 22.0),
        dailyMin: List<Double> = listOf(11.0, 12.6, 13.0, 14.0),
    ) = OpenMeteoResponseDto(
        current = CurrentDto(currentTime, currentTemp, apparent, weatherCode, isDay),
        hourly = HourlyDto(hourlyTimes, hourlyTemps),
        daily = DailyDto(dailyTimes, dailyCodes, dailyMax, dailyMin),
    )

    @Test
    fun roundsCurrentAndFeelsLike() {
        val s = assembleWeatherSnapshot(response())
        assertEquals(17, s.currentTemp)
        assertEquals(16, s.feelsLike)
        assertEquals(Condition.PARTLY_CLOUDY, s.condition)
        assertEquals(true, s.isDay)
    }

    @Test
    fun pullsTodayHiLoFromTodayRow() {
        // today = 2026-06-11 → index 1 in daily arrays
        val s = assembleWeatherSnapshot(response())
        assertEquals(13, s.todayLow) // 12.6 rounded
        assertEquals(20, s.todayHigh) // 20.4 rounded
    }

    @Test
    fun extractsYesterdaySameHourAndComputesDelta() {
        // yesterday 2026-06-10 at hour 14 → 14.0; now 17.4→17; delta = 17 - 14 = 3
        val s = assembleWeatherSnapshot(response())
        assertEquals(14, s.yesterdayTempSameHour)
        assertEquals(3, s.delta)
    }

    @Test
    fun nullDeltaWhenYesterdayHourMissing() {
        val s = assembleWeatherSnapshot(
            response(hourlyTimes = listOf("2026-06-11T14:00"), hourlyTemps = listOf(17.4)),
        )
        assertNull(s.yesterdayTempSameHour)
        assertNull(s.delta)
    }

    @Test
    fun forecastDropsPastDayAndKeepsSevenFromToday() {
        // daily includes yesterday (2026-06-10) at index 0; forecast must start at today.
        val s = assembleWeatherSnapshot(response())
        assertEquals(3, s.days.size) // today + 2 future from the fixture (real API returns 7)
        assertEquals("Today", s.days.first().dayLabel)
        assertEquals(Condition.PARTLY_CLOUDY, s.days.first().condition) // code 2 for today
        assertEquals(13, s.days.first().low) // 12.6 → roundToInt() → 13
    }

    @Test
    fun labelsNonTodayDaysWithEnglishWeekday() {
        val s = assembleWeatherSnapshot(response())
        // 2026-06-12 is a Friday → "Fri" (English short weekday)
        assertEquals("Fri", s.days[1].dayLabel)
    }

    @Test
    fun roundsYesterdayHourlySample() {
        // yesterday 14:00 sample = 14.6 → rounds to 15; now 17 → delta 2
        val s = assembleWeatherSnapshot(response(hourlyTemps = listOf(10.0, 14.6, 17.4)))
        assertEquals(15, s.yesterdayTempSameHour)
        assertEquals(2, s.delta)
    }

    @Test
    fun mapsNightToIsDayFalse() {
        val s = assembleWeatherSnapshot(response(isDay = 0))
        assertEquals(false, s.isDay)
    }
}
