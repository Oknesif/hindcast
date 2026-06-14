package com.oknesif.hindcast.feature.locations

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val LOCATIONS_ROUTE = "locations"

fun NavGraphBuilder.locationsScreen(onDone: () -> Unit) {
    composable(LOCATIONS_ROUTE) { LocationsRoute(onDone = onDone) }
}

@Composable
fun LocationsRoute(
    onDone: () -> Unit,
    viewModel: LocationsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LocationsScreen(
        uiState = state,
        weatherProvider = viewModel::weatherFor,
        onQueryChange = viewModel::onQueryChange,
        onClearQuery = viewModel::clearQuery,
        onSelect = { id ->
            viewModel.selectCity(id)
            onDone()
        },
        onAddCity = { city ->
            viewModel.addAndSelect(city)
            viewModel.clearQuery()
            onDone()
        },
        onBack = onDone,
        modifier = Modifier,
    )
}
