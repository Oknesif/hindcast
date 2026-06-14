package com.oknesif.hindcast.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// System Roboto baseline typography (Roboto Flex is intentionally out of scope).
val HindcastTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500,
        // 22sp per design handoff (app-bar title); intentionally larger than MD3's 16sp default.
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W600,
        // 13sp per design handoff overline; intentionally larger than MD3's 11sp default.
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
    ),
)

/**
 * Hindcast-specific text styles not covered by the MD3 [Typography] roles.
 * Real screens reference these directly (sizes/weights from the design handoff).
 */
object HindcastTextStyles {
    val heroTemp = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W300,
        fontSize = 112.sp,
        letterSpacing = (-4).sp,
    )
    val heroDegree = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W300,
        fontSize = 48.sp,
    )
    val condition = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W500,
        fontSize = 19.sp,
    )
    val feelsTitle = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W600,
        fontSize = 16.sp,
    )

    // No letterSpacing: the delta phrase is intentionally tighter than `overline` (which adds 0.4sp tracking).
    val delta = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W600,
        fontSize = 13.sp,
    )
    val overline = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W600,
        fontSize = 13.sp,
        letterSpacing = 0.4.sp,
    )
    val savedCityTemp = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W300,
        fontSize = 28.sp,
    )
}
