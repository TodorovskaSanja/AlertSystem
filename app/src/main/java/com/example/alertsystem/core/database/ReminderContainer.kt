package com.example.alertsystem.core.database

import android.content.Context

class ReminderContainer(context: Context) {
    private val database = ReminderDatabase.getDatabase(context)

    val repository: ReminderRepository by lazy {
        ReminderRepository(database.reminderDao())
    }
}