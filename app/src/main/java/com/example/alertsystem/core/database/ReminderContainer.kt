package com.example.alertsystem.core.database

import android.content.Context
import com.example.alertsystem.ui.alarm.AlarmScheduler
import kotlinx.coroutines.flow.first

class ReminderContainer(context: Context) {
    private val appContext = context.applicationContext
    private val db = ReminderDatabase.getDatabase(appContext)
    private val dao = db.reminderDao()
    val logDao: ReminderLogDao = db.logDao()

    val repository: ReminderRepository by lazy {
        ReminderRepository(dao) {
            AlarmScheduler.sync(appContext, dao.getAllReminders().first())
        }
    }
}