package com.oknesif.hindcast.data.remote

import com.oknesif.hindcast.domain.model.Condition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WmoWeatherCodeTest {

    @Test
    fun mapsEachDocumentedCodeGroup() {
        assertEquals(Condition.CLEAR, conditionForWmoCode(0))
        assertEquals(Condition.MAINLY_CLEAR, conditionForWmoCode(1))
        assertEquals(Condition.PARTLY_CLOUDY, conditionForWmoCode(2))
        assertEquals(Condition.OVERCAST, conditionForWmoCode(3))
        assertEquals(Condition.FOG, conditionForWmoCode(45))
        assertEquals(Condition.FOG, conditionForWmoCode(48))
        assertEquals(Condition.DRIZZLE, conditionForWmoCode(51))
        assertEquals(Condition.DRIZZLE, conditionForWmoCode(53))
        assertEquals(Condition.DRIZZLE, conditionForWmoCode(55))
        assertEquals(Condition.FREEZING_DRIZZLE, conditionForWmoCode(56))
        assertEquals(Condition.FREEZING_DRIZZLE, conditionForWmoCode(57))
        assertEquals(Condition.RAIN, conditionForWmoCode(61))
        assertEquals(Condition.RAIN, conditionForWmoCode(63))
        assertEquals(Condition.RAIN, conditionForWmoCode(65))
        assertEquals(Condition.FREEZING_RAIN, conditionForWmoCode(66))
        assertEquals(Condition.FREEZING_RAIN, conditionForWmoCode(67))
        assertEquals(Condition.SNOW, conditionForWmoCode(71))
        assertEquals(Condition.SNOW, conditionForWmoCode(73))
        assertEquals(Condition.SNOW, conditionForWmoCode(75))
        assertEquals(Condition.SNOW_GRAINS, conditionForWmoCode(77))
        assertEquals(Condition.RAIN_SHOWERS, conditionForWmoCode(80))
        assertEquals(Condition.RAIN_SHOWERS, conditionForWmoCode(81))
        assertEquals(Condition.RAIN_SHOWERS, conditionForWmoCode(82))
        assertEquals(Condition.SNOW_SHOWERS, conditionForWmoCode(85))
        assertEquals(Condition.SNOW_SHOWERS, conditionForWmoCode(86))
        assertEquals(Condition.THUNDERSTORM, conditionForWmoCode(95))
        assertEquals(Condition.THUNDERSTORM_HAIL, conditionForWmoCode(96))
        assertEquals(Condition.THUNDERSTORM_HAIL, conditionForWmoCode(99))
    }

    @Test
    fun unknownCodesFallThroughToUnknown() {
        assertEquals(Condition.UNKNOWN, conditionForWmoCode(7))
        assertEquals(Condition.UNKNOWN, conditionForWmoCode(100))
        assertEquals(Condition.UNKNOWN, conditionForWmoCode(-1))
    }

    @Test
    fun everyCode0to99Resolves() {
        // Every code in range resolves to a valid, non-throwing Condition.
        for (code in 0..99) {
            assertTrue(conditionForWmoCode(code) in Condition.entries)
        }
    }
}
