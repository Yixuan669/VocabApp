package com.zhang.vocabapp.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zhang.vocabapp.ui.home.HomeScreen
import com.zhang.vocabapp.ui.settings.SettingsScreen
import com.zhang.vocabapp.ui.stats.StatsScreen
import com.zhang.vocabapp.ui.study.StudyScreen

/** The four top-level destinations shown in the bottom navigation bar. */
enum class Screen(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Home", Icons.Filled.Home),
    Study("study", "Study", Icons.Filled.PlayArrow),
    Stats("stats", "Progress", Icons.Filled.Star),
    Settings("settings", "Settings", Icons.Filled.Settings)
}

/** Root composable: bottom bar + NavHost that swaps between screens. */
@Composable
fun VocabApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = { navController.navigateToTab(screen.route) },
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onStartStudy = { navController.navigateToTab(Screen.Study.route) },
                    onOpenStats = { navController.navigateToTab(Screen.Stats.route) }
                )
            }
            composable(Screen.Study.route) {
                StudyScreen(onBackToHome = { navController.navigateToTab(Screen.Home.route) })
            }
            composable(Screen.Stats.route) { StatsScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }
        }
    }
}

/** Switches tabs without stacking duplicate screens, and keeps each tab's state. */
fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}