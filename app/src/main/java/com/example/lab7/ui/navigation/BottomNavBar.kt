package com.example.lab7.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController

@Composable
fun BottomNavBar(
    navController: NavHostController,
    currentDestination: NavDestination?
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentDestination?.hierarchy?.any { it.route == "home" } == true,
            onClick = { navController.navigate("home") },
            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
            label = { Text("Головна") }
        )
        NavigationBarItem(
            selected = currentDestination?.hierarchy?.any { it.route == "chart" } == true,
            onClick = { navController.navigate("chart") },
            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
            label = { Text("Графік") }
        )
        NavigationBarItem(
            selected = currentDestination?.hierarchy?.any { it.route == "stats" } == true,
            onClick = { navController.navigate("stats") },
            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
            label = { Text("Статистика") }
        )
        NavigationBarItem(
            selected = currentDestination?.hierarchy?.any { it.route == "control" } == true,
            onClick = { navController.navigate("control") },
            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
            label = { Text("Керування") }
        )
    }
}