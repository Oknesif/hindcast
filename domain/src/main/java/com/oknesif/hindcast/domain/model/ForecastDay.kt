package com.oknesif.hindcast.domain.model

/** One day in the 7-day forecast. */
data class ForecastDay(
    val dayLabel: String,
    val condition: Condition,
    val low: Int,
    val high: Int,
)
