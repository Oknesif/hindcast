package com.oknesif.hindcast.feature.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val MAIN_ROUTE = "main"

fun NavGraphBuilder.mainScreen(onOpenLocations: () -> Unit) {
    composable(MAIN_ROUTE) { MainRoute(onOpenLocations = onOpenLocations) }
}

@Composable
fun MainRoute(
    onOpenLocations: () -> Unit,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    // Weather refreshes on bootstrap (MainViewModel.init) and on pull-to-refresh / retry.
    MainScreen(
        state = state,
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refresh(showIndicator = true) },
        onOpenLocations = onOpenLocations,
        onRetry = viewModel::refresh,
        modifier = Modifier,
    )
}
