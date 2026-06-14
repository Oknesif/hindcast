package com.oknesif.hindcast.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.oknesif.hindcast.feature.locations.LOCATIONS_ROUTE
import com.oknesif.hindcast.feature.locations.locationsScreen
import com.oknesif.hindcast.feature.main.MAIN_ROUTE
import com.oknesif.hindcast.feature.main.mainScreen

@Composable
fun HindcastNavHost() {
    val navController = rememberNavController()
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MAIN_ROUTE,
            modifier = Modifier.padding(innerPadding),
        ) {
            mainScreen(onOpenLocations = { navController.navigate(LOCATIONS_ROUTE) })
            locationsScreen(onDone = { navController.popBackStack() })
        }
    }
}
