package com.oknesif.hindcast.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class HindcastColorsTest {

    @Test
    fun lightDeltaColors_matchSpec() {
        assertEquals(Color(0xFF9D5A4C), LightHindcastColors.warm)
        assertEquals(Color(0xFF4D7286), LightHindcastColors.cool)
        assertEquals(Color(0xFF4A6363), LightHindcastColors.neutralDelta)
    }

    @Test
    fun darkDeltaColors_matchSpec() {
        assertEquals(Color(0xFFE3A594), DarkHindcastColors.warm)
        assertEquals(Color(0xFF9EC4D6), DarkHindcastColors.cool)
        assertEquals(Color(0xFFB0CCCA), DarkHindcastColors.neutralDelta)
    }

    @Test
    fun lightAndDark_areDistinct() {
        assertNotEquals(LightHindcastColors.warm, DarkHindcastColors.warm)
    }
}
