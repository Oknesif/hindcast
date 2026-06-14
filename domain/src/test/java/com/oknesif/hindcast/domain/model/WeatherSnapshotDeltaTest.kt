package com.oknesif.hindcast.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeatherSnapshotDeltaTest {

    private fun snapshot(currentTemp: Int, yesterday: Int?) = WeatherSnapshot(
        currentTemp = currentTemp,
        feelsLike = currentTemp,
        condition = Condition.CLEAR,
        isDay = true,
        todayLow = 0,
        todayHigh = 0,
        yesterdayTempSameHour = yesterday,
        days = emptyList(),
    )

    @Test
    fun deltaIsCurrentMinusYesterday() {
        assertEquals(3, snapshot(currentTemp = 17, yesterday = 14).delta)
        assertEquals(-2, snapshot(currentTemp = 12, yesterday = 14).delta)
    }

    @Test
    fun deltaIsNullWhenNoYesterdaySample() {
        assertNull(snapshot(currentTemp = 17, yesterday = null).delta)
    }
}
