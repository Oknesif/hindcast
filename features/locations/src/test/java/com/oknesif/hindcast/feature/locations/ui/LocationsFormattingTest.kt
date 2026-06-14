package com.oknesif.hindcast.feature.locations.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocationsFormattingTest {
    @Test
    fun positiveDeltaIsWarm() {
        assertEquals(DeltaTone.WARM, compactDeltaTone(3))
    }

    @Test
    fun negativeDeltaIsCool() {
        assertEquals(DeltaTone.COOL, compactDeltaTone(-2))
    }

    @Test
    fun zeroIsNeutral() {
        assertEquals(DeltaTone.NEUTRAL, compactDeltaTone(0))
    }

    @Test
    fun nullWhenNoData() {
        assertNull(compactDeltaTone(null))
    }
}
