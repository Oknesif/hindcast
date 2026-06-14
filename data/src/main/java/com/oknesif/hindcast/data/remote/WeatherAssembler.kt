package com.oknesif.hindcast.data.remote

import com.oknesif.hindcast.domain.model.ForecastDay
import com.oknesif.hindcast.domain.model.WeatherSnapshot
import com.oknesif.hindcast.data.remote.dto.OpenMeteoResponseDto
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Maps an Open-Meteo [OpenMeteoResponseDto] to the domain [WeatherSnapshot].
 *
 * - All temperatures round (never truncate) to whole degrees.
 * - The signature delta needs yesterday's temperature at the current local hour, read from
 *   the `hourly` arrays; null if that sample is absent.
 * - `past_days=1` puts yesterday at index 0 of the `daily` arrays, so the forecast keeps
 *   only days on/after today; the first kept day is labelled "Today".
 */
fun assembleWeatherSnapshot(dto: OpenMeteoResponseDto): WeatherSnapshot {
    val now = LocalDateTime.parse(dto.current.time)
    val today = now.toLocalDate()
    val yesterday = today.minusDays(1)

    val yesterdaySameHour =
        findHourlyTemp(dto.hourly.time, dto.hourly.temperature2m, yesterday, now.hour)

    val days = buildForecastDays(dto, today)
    val todayRow = days.firstOrNull()
        ?: error("Open-Meteo daily response has no entry for today (${dto.current.time})")

    return WeatherSnapshot(
        currentTemp = dto.current.temperature2m.roundToInt(),
        feelsLike = dto.current.apparentTemperature.roundToInt(),
        condition = conditionForWmoCode(dto.current.weatherCode),
        isDay = dto.current.isDay == 1,
        todayLow = todayRow.low,
        todayHigh = todayRow.high,
        yesterdayTempSameHour = yesterdaySameHour,
        days = days,
    )
}

private fun findHourlyTemp(
    times: List<String>,
    temps: List<Double>,
    date: LocalDate,
    hour: Int,
): Int? {
    val index = times.indexOfFirst {
        val dt = LocalDateTime.parse(it)
        dt.toLocalDate() == date && dt.hour == hour
    }
    return if (index in temps.indices) temps[index].roundToInt() else null
}

private fun buildForecastDays(dto: OpenMeteoResponseDto, today: LocalDate): List<ForecastDay> {
    val result = mutableListOf<ForecastDay>()
    for (i in dto.daily.time.indices) {
        val date = LocalDate.parse(dto.daily.time[i])
        if (date.isBefore(today)) continue
        result += ForecastDay(
            dayLabel = if (date == today) {
                "Today"
            } else {
                date.dayOfWeek.getDisplayName(
                    TextStyle.SHORT,
                    Locale.ENGLISH
                )
            },
            condition = conditionForWmoCode(dto.daily.weatherCode[i]),
            low = dto.daily.temperature2mMin[i].roundToInt(),
            high = dto.daily.temperature2mMax[i].roundToInt(),
        )
    }
    return result
}
