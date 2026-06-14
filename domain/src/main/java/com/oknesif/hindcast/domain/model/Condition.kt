package com.oknesif.hindcast.domain.model

/**
 * A weather condition category. Exhaustive over the WMO weather-code groups Open-Meteo
 * returns, plus [UNKNOWN] for any undocumented code. Distinct values keep accurate labels;
 * the UI collapses them onto a smaller glyph set.
 */
enum class Condition(val label: String) {
    CLEAR("Clear"),
    MAINLY_CLEAR("Mainly clear"),
    PARTLY_CLOUDY("Partly cloudy"),
    OVERCAST("Overcast"),
    FOG("Fog"),
    DRIZZLE("Drizzle"),
    FREEZING_DRIZZLE("Freezing drizzle"),
    RAIN("Rain"),
    FREEZING_RAIN("Freezing rain"),
    SNOW("Snow"),
    SNOW_GRAINS("Snow grains"),
    RAIN_SHOWERS("Rain showers"),
    SNOW_SHOWERS("Snow showers"),
    THUNDERSTORM("Thunderstorm"),
    THUNDERSTORM_HAIL("Thunderstorm with hail"),
    UNKNOWN("—"),
}
