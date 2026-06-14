package com.oknesif.hindcast.data.remote

import com.oknesif.hindcast.domain.model.Condition

/**
 * Maps a WMO weather interpretation code (as returned by Open-Meteo's `weather_code`) to a
 * [Condition]. Total over all codes — any undocumented code returns [Condition.UNKNOWN] so
 * the UI never renders a blank icon. Code groups per the Open-Meteo docs.
 */
@Suppress("CyclomaticComplexMethod", "MagicNumber")
fun conditionForWmoCode(code: Int): Condition = when (code) {
    0 -> Condition.CLEAR
    1 -> Condition.MAINLY_CLEAR
    2 -> Condition.PARTLY_CLOUDY
    3 -> Condition.OVERCAST
    45, 48 -> Condition.FOG
    51, 53, 55 -> Condition.DRIZZLE
    56, 57 -> Condition.FREEZING_DRIZZLE
    61, 63, 65 -> Condition.RAIN
    66, 67 -> Condition.FREEZING_RAIN
    71, 73, 75 -> Condition.SNOW
    77 -> Condition.SNOW_GRAINS
    80, 81, 82 -> Condition.RAIN_SHOWERS
    85, 86 -> Condition.SNOW_SHOWERS
    95 -> Condition.THUNDERSTORM
    96, 99 -> Condition.THUNDERSTORM_HAIL
    else -> Condition.UNKNOWN
}
