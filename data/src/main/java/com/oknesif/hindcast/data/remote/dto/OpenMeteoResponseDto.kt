@file:OptIn(InternalSerializationApi::class)

package com.oknesif.hindcast.data.remote.dto

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Network DTOs for the Open-Meteo Forecast API. Field names match the API's snake_case
 * keys exactly (verified against open-meteo.com). Kept separate from domain models;
 * see WeatherAssembler for the mapping.
 *
 * Note: the real response includes extra root fields (e.g. `utc_offset_seconds`, `timezone`,
 * `elevation`, `*_units`). The `Json` instance used by the Retrofit converter (wired in
 * Part 2B) MUST be configured with `ignoreUnknownKeys = true`, or deserialization will throw.
 */

@Serializable
data class OpenMeteoResponseDto(
    val current: CurrentDto,
    val hourly: HourlyDto,
    val daily: DailyDto,
)

@Serializable
data class CurrentDto(
    val time: String,
    @SerialName("temperature_2m") val temperature2m: Double,
    @SerialName("apparent_temperature") val apparentTemperature: Double,
    @SerialName("weather_code") val weatherCode: Int,
    @SerialName("is_day") val isDay: Int,
)

@Serializable
data class HourlyDto(
    val time: List<String>,
    @SerialName("temperature_2m") val temperature2m: List<Double>,
)

@Serializable
data class DailyDto(
    val time: List<String>,
    @SerialName("weather_code") val weatherCode: List<Int>,
    @SerialName("temperature_2m_max") val temperature2mMax: List<Double>,
    @SerialName("temperature_2m_min") val temperature2mMin: List<Double>,
)
