package com.oknesif.hindcast.feature.main

import com.oknesif.hindcast.domain.model.WeatherSnapshot
import kotlin.time.Duration

/** UI state for the Main screen. */
sealed interface MainUiState {

    /** First-launch IP resolution, or weather loading with no cache yet. */
    data object Loading : MainUiState

    /** No active location (IP lookup failed and nothing saved). */
    data object Empty : MainUiState

    /** Weather to show, from cache (possibly being refreshed). [stale] = last refresh failed
     *  (the UI appends an "offline" suffix). [elapsed] + [date] are structured freshness the UI
     *  formats via string resources; the ViewModel owns the clock/tick that keeps them live. */
    data class Content(
        val cityName: String,
        val weather: WeatherSnapshot,
        val elapsed: Duration,
        val date: String,
        val stale: Boolean,
    ) : MainUiState

    /** A fetch failed and there is no cache to fall back on. */
    data class Error(val cityName: String) : MainUiState
}
