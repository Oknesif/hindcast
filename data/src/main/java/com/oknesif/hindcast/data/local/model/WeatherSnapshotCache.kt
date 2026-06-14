@file:OptIn(InternalSerializationApi::class)

package com.oknesif.hindcast.data.local.model


import com.oknesif.hindcast.domain.model.Condition
import com.oknesif.hindcast.domain.model.ForecastDay
import com.oknesif.hindcast.domain.model.WeatherSnapshot
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

/**
 * Serializable, data-layer mirror of the domain [WeatherSnapshot], used to store the weather
 * cache as JSON in Room. Keeping this separate lets the domain entities stay pure (no
 * serialization). [condition] is the [Condition] enum name — the same shape the previous
 * `@Serializable` enum produced, so existing cached rows still decode.
 */
@Serializable
data class WeatherSnapshotCache(
    val currentTemp: Int,
    val feelsLike: Int,
    val condition: String,
    val isDay: Boolean,
    val todayLow: Int,
    val todayHigh: Int,
    val yesterdayTempSameHour: Int?,
    val days: List<ForecastDayCache>,
)

@Serializable
data class ForecastDayCache(
    val dayLabel: String,
    val condition: String,
    val low: Int,
    val high: Int,
)

fun WeatherSnapshot.toCache(): WeatherSnapshotCache = WeatherSnapshotCache(
    currentTemp = currentTemp,
    feelsLike = feelsLike,
    condition = condition.name,
    isDay = isDay,
    todayLow = todayLow,
    todayHigh = todayHigh,
    yesterdayTempSameHour = yesterdayTempSameHour,
    days = days.map { it.toCache() },
)

fun WeatherSnapshotCache.toDomain(): WeatherSnapshot = WeatherSnapshot(
    currentTemp = currentTemp,
    feelsLike = feelsLike,
    condition = conditionOf(condition),
    isDay = isDay,
    todayLow = todayLow,
    todayHigh = todayHigh,
    yesterdayTempSameHour = yesterdayTempSameHour,
    days = days.map { it.toDomain() },
)

private fun ForecastDay.toCache(): ForecastDayCache =
    ForecastDayCache(dayLabel, condition.name, low, high)

private fun ForecastDayCache.toDomain(): ForecastDay =
    ForecastDay(dayLabel, conditionOf(condition), low, high)

/** Maps a stored condition name back to the enum, tolerating unknown/renamed values. */
private fun conditionOf(name: String): Condition =
    runCatching { Condition.valueOf(name) }.getOrDefault(Condition.UNKNOWN)
