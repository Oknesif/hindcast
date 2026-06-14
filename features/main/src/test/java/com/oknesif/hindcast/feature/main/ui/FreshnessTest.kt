package com.oknesif.hindcast.feature.main.ui

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneOffset
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class FreshnessTest {
    private val zone = ZoneOffset.UTC

    // 2026-06-08T12:00:00Z = a Monday
    private val base = 1780920000000L

    @Test
    fun underAMinute() {
        assertEquals(30.seconds, freshness(base, base + 30_000, zone).elapsed)
    }

    @Test
    fun minutesElapsed() {
        assertEquals(5.minutes, freshness(base, base + 5 * 60_000, zone).elapsed)
    }

    @Test
    fun hoursElapsed() {
        assertEquals(2.hours, freshness(base, base + 2 * 3_600_000, zone).elapsed)
    }

    @Test
    fun clampsNegativeToZero() {
        assertEquals(Duration.ZERO, freshness(base, base - 10_000, zone).elapsed)
    }
}
