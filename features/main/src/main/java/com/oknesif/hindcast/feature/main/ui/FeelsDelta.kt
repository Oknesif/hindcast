package com.oknesif.hindcast.feature.main.ui

/** Which custom delta color the FeelsBlock phrase uses. */
enum class DeltaTone { WARM, COOL, NEUTRAL }

/** The vs-yesterday delta tone, or null when there's no comparison. The phrase itself is
 *  built from string resources in the UI layer. */
fun deltaTone(delta: Int?): DeltaTone? = when {
    delta == null -> null
    delta > 0 -> DeltaTone.WARM
    delta < 0 -> DeltaTone.COOL
    else -> DeltaTone.NEUTRAL
}
