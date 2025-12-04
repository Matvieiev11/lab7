package com.example.lab7.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.lab7.presentation.SyncViewModel
import com.example.lab7.ui.*

@Composable
fun AppNavGraph(navController: NavHostController, vm: SyncViewModel) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") { HomeScreen(viewModel = vm) }
        composable("chart") { ChartScreen(viewModel = vm) }
        composable("stats") { StatsScreen(viewModel = vm) }
        composable("control") { DeviceControlScreen(viewModel = vm) }
    }
}