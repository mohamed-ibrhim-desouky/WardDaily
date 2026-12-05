package com.wardaily.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wardaily.app.ui.history.HistoryScreen
import com.wardaily.app.ui.home.HomeScreen
import com.wardaily.app.ui.settings.SettingsScreen
import com.wardaily.app.ui.tasbeeh.TasbeehScreen

enum class Dest(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "الرئيسية", Icons.Filled.Home),
    Tasbeeh("tasbeeh", "التسبيح", Icons.Filled.Star),
    History("history", "السجل", Icons.Filled.DateRange),
    Settings("settings", "الإعدادات", Icons.Filled.Settings)
}

@Composable
fun WardDailyRoot() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current = entry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                Dest.entries.forEach { d ->
                    NavigationBarItem(
                        selected = current == d.route,
                        onClick = {
                            nav.navigate(d.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(d.icon, contentDescription = d.label) },
                        label = { Text(d.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Dest.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Dest.Home.route) { HomeScreen() }
            composable(Dest.Tasbeeh.route) { TasbeehScreen() }
            composable(Dest.History.route) { HistoryScreen() }
            composable(Dest.Settings.route) { SettingsScreen() }
        }
    }
}
