package com.oknesif.hindcast.feature.main.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FeelsDeltaTest {
    @Test
    fun warmerWhenPositive() {
        assertEquals(DeltaTone.WARM, deltaTone(3))
    }

    @Test
    fun coolerWhenNegative() {
        assertEquals(DeltaTone.COOL, deltaTone(-2))
    }

    @Test
    fun neutralWhenZero() {
        assertEquals(DeltaTone.NEUTRAL, deltaTone(0))
    }

    @Test
    fun nullWhenNoData() {
        assertNull(deltaTone(null))
    }
}
