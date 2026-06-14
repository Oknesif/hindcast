package com.oknesif.hindcast.feature.locations

import com.oknesif.hindcast.domain.model.City

/** Snapshot of the Locations screen. When [query] is non-blank, the UI shows [searchResults]. */
data class LocationsUiState(
    val query: String = "",
    val searchResults: List<City> = emptyList(),
    val savedCities: List<City> = emptyList(),
    val currentLocation: City? = null,
    val selectedId: String? = null,
    val searchSettled: Boolean = false,
) {
    val isSearching: Boolean get() = query.isNotBlank()
}
