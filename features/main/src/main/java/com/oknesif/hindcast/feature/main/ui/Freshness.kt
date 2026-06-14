package com.oknesif.hindcast.feature.main.ui

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private val DATE_FORMAT = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())

/** Structured freshness: how long since the data was fetched + its localized date. The
 *  user-facing text is assembled from string resources in the UI layer. */
data class Freshness(val elapsed: Duration, val date: String)

fun freshness(fetchedAt: Long, now: Long, zone: ZoneId = ZoneId.systemDefault()): Freshness {
    val elapsed = (now - fetchedAt).milliseconds.coerceAtLeast(Duration.ZERO)
    val date = Instant.ofEpochMilli(fetchedAt).atZone(zone).toLocalDate().format(DATE_FORMAT)
    return Freshness(elapsed = elapsed, date = date)
}
