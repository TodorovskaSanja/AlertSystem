package com.example.alertsystem.ui.reminders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.alertsystem.core.database.ReminderContainer

@Composable
fun rememberReminderViewModel(): ReminderViewModel {
    val context = LocalContext.current.applicationContext

    val container = remember(context) {
        ReminderContainer(context)
    }

    val factory = remember(container) {
        ReminderViewModelFactory(container.repository)
    }

    return viewModel(factory = factory)
}
