package com.oknesif.hindcast.feature.locations.ui

/** Delta color tone for the compact vs-yesterday text. */
enum class DeltaTone { WARM, COOL, NEUTRAL }

/** Tone for the compact vs-yesterday subtitle, or null when there's no comparison. The text is
 *  built from string resources in the UI layer. */
fun compactDeltaTone(delta: Int?): DeltaTone? = when {
    delta == null -> null
    delta > 0 -> DeltaTone.WARM
    delta < 0 -> DeltaTone.COOL
    else -> DeltaTone.NEUTRAL
}
