package com.example.alertsystem.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.*
import com.example.alertsystem.ui.dashboard.DashboardScreen
import com.example.alertsystem.ui.home.HomeScreen
import com.example.alertsystem.ui.overview.OverviewScreen
import com.example.alertsystem.ui.overview.PatientHistoryScreen
import com.example.alertsystem.ui.reminders.AddReminderScreen
import com.example.alertsystem.ui.reminders.EditReminderScreen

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
                        selected = current == route ||
                            (route == "reminders" && (current == "add_reminder" || current?.startsWith("edit_reminder") == true)) ||
                            (route == "overview" && current?.startsWith("patient_history") == true),
                        onClick = {
                            nav.navigate(route) {
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(icon, contentDescription = null)
                        },
                        label = {
                            Text(label)
                        },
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

        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {

            composable("home") {
                HomeScreen()
            }

            composable("reminders") {
                DashboardScreen(
                    onAddReminder = {
                        nav.navigate("add_reminder")
                    },
                    onEditReminder = { id ->
                        nav.navigate("edit_reminder/$id")
                    }
                )
            }

            composable("overview") {
                OverviewScreen(
                    onOpenHistory = { date ->
                        nav.navigate(if (date == null) "patient_history" else "patient_history?date=$date")
                    }
                )
            }

            // caregiver: full history of confirmed/missed reminders
            composable(
                route = "patient_history?date={date}",
                arguments = listOf(
                    navArgument("date") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                PatientHistoryScreen(
                    date = backStackEntry.arguments?.getString("date"),
                    onBack = { nav.popBackStack() }
                )
            }

            // add new reminder
            composable("add_reminder") {
                AddReminderScreen(
                    onBack = {
                        nav.popBackStack()
                    },
                    onSaved = {
                        nav.popBackStack()
                    }
                )
            }

            // edit reminder
            composable(
                route = "edit_reminder/{reminderId}",
                arguments = listOf(
                    navArgument("reminderId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->

                val reminderId = backStackEntry.arguments
                    ?.getInt("reminderId") ?: return@composable

                EditReminderScreen(
                    reminderId = reminderId,
                    onBack = {
                        nav.popBackStack()
                    },
                    onSaved = {
                        nav.popBackStack()
                    }
                )
            }
        }
    }
}
