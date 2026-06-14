package com.oknesif.hindcast.core.designsystem.icon

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.oknesif.hindcast.core.designsystem.R
import com.oknesif.hindcast.domain.model.Condition

/**
 * Maps a [Condition] to its weather glyph (Material Symbols, filled rounded, bundled as vector
 * drawables in this module). A few conditions intentionally share a glyph where no distinct
 * Material Symbol exists (clear/mainly-clear, the two freezing types, snow/snow-grains).
 */
@DrawableRes
fun weatherIconRes(condition: Condition): Int = when (condition) {
    Condition.CLEAR, Condition.MAINLY_CLEAR -> R.drawable.ic_weather_sunny
    Condition.PARTLY_CLOUDY -> R.drawable.ic_weather_partly_cloudy_day
    Condition.OVERCAST, Condition.UNKNOWN -> R.drawable.ic_weather_cloudy
    Condition.FOG -> R.drawable.ic_weather_foggy
    Condition.DRIZZLE -> R.drawable.ic_weather_rainy_light
    Condition.RAIN -> R.drawable.ic_weather_rainy
    Condition.RAIN_SHOWERS -> R.drawable.ic_weather_rainy_heavy
    Condition.FREEZING_DRIZZLE, Condition.FREEZING_RAIN -> R.drawable.ic_weather_weather_mix
    Condition.SNOW, Condition.SNOW_GRAINS -> R.drawable.ic_weather_weather_snowy
    Condition.SNOW_SHOWERS -> R.drawable.ic_weather_snowing
    Condition.THUNDERSTORM -> R.drawable.ic_weather_thunderstorm
    Condition.THUNDERSTORM_HAIL -> R.drawable.ic_weather_weather_hail
}

/** Compose [Painter] for a [Condition]'s weather glyph. */
@Composable
fun weatherIcon(condition: Condition): Painter = painterResource(weatherIconRes(condition))
