package com.oknesif.hindcast.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Custom semantic colors that live outside the MD3 [androidx.compose.material3.ColorScheme]. */
@Immutable
data class HindcastColors(
    val warm: Color,
    val cool: Color,
    val neutralDelta: Color,
)

internal val LightHindcastColors = HindcastColors(
    warm = delta_warm_light,
    cool = delta_cool_light,
    neutralDelta = delta_neutral_light,
)

internal val DarkHindcastColors = HindcastColors(
    warm = delta_warm_dark,
    cool = delta_cool_dark,
    neutralDelta = delta_neutral_dark,
)

/** Provided by [HindcastTheme]; access via `HindcastTheme.colors`. */
val LocalHindcastColors = staticCompositionLocalOf { LightHindcastColors }
