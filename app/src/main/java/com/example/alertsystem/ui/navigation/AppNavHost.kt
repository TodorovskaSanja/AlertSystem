package com.example.alertsystem.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.example.alertsystem.ui.dashboard.DashboardScreen

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val current = nav.currentBackStackEntryAsState().value?.destination?.route
    val tabs = listOf(
        Triple("home", "Почетна", Icons.Default.Home),
        Triple("reminders", "Потсетници", Icons.Default.Notifications),
        Triple("overview", "Преглед", Icons.Default.CheckCircle)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { (route, label, icon) ->
                    NavigationBarItem(
                        selected = current == route,
                        onClick = { nav.navigate(route) { launchSingleTop = true } },
                        icon = { Icon(icon, contentDescription = null) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = "reminders", modifier = Modifier.padding(padding)) {
            composable("home") { Text("Почетна") }
            composable("reminders") { DashboardScreen() }
            composable("overview") { Text("Преглед") }
        }
    }
}