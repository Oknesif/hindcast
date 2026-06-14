package com.oknesif.hindcast.domain.model

/**
 * The full weather state for one location at one fetch. [yesterdayTempSameHour] is null when
 * no comparable sample exists, in which case no vs-yesterday delta is shown.
 */
data class WeatherSnapshot(
    val currentTemp: Int,
    val feelsLike: Int,
    val condition: Condition,
    val isDay: Boolean,
    val todayLow: Int,
    val todayHigh: Int,
    val yesterdayTempSameHour: Int?,
    val days: List<ForecastDay>,
) {
    /**
     * The signature delta: how much warmer/cooler now is vs. yesterday at this hour.
     * Null when [yesterdayTempSameHour] is unavailable.
     */
    val delta: Int?
        get() = yesterdayTempSameHour?.let { currentTemp - it }
}
