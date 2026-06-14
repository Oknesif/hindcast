package com.oknesif.hindcast.feature.main.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.oknesif.hindcast.core.designsystem.theme.HindcastTextStyles
import com.oknesif.hindcast.core.designsystem.theme.HindcastTheme
import com.oknesif.hindcast.feature.main.R

/** Signature now-vs-yesterday block. One unit: "Feels like X°" + the colored delta phrase. */
@Composable
fun FeelsBlock(feelsLike: Int, delta: Int?, modifier: Modifier = Modifier) {
    val tone = deltaTone(delta)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(R.string.main_feels_like, feelsLike),
            style = HindcastTextStyles.feelsTitle,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        if (tone != null && delta != null) {
            val color = when (tone) {
                DeltaTone.WARM -> HindcastTheme.colors.warm
                DeltaTone.COOL -> HindcastTheme.colors.cool
                DeltaTone.NEUTRAL -> HindcastTheme.colors.neutralDelta
            }
            val phrase = when (tone) {
                DeltaTone.WARM -> stringResource(R.string.main_delta_warmer, delta)
                DeltaTone.COOL -> stringResource(R.string.main_delta_cooler, -delta)
                DeltaTone.NEUTRAL -> stringResource(R.string.main_delta_same)
            }
            Text(text = phrase, style = HindcastTextStyles.delta, color = color)
        }
    }
}
