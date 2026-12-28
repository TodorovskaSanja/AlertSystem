package com.example.alertsystem.ui.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.alertsystem.AlertApp
import com.example.alertsystem.core.database.ReminderContainer
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import com.example.alertsystem.core.database.ReminderHistory
import com.example.alertsystem.core.model.Status

private fun BroadcastReceiver.inBackground(block: suspend () -> Unit) {
    val result = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
        try { block() } finally { result.finish() }
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = inBackground {
        android.util.Log.d("Alarm", "received id=${intent.getIntExtra("id", -1)}")
        val repository = ReminderContainer(context).repository
        val reminder = repository.getReminderById(intent.getIntExtra("id", -1))
        if (reminder != null && reminder.isActive) {
            // Skip ringing if the patient already confirmed it today (e.g. from the home screen)
            val today = com.example.alertsystem.core.model.dayKey(System.currentTimeMillis())
            val log = com.example.alertsystem.core.database.ReminderDatabase.getDatabase(context)
                .logDao().get(reminder.id, today)
            if (log?.status != Status.CONFIRMED.name) {
                ReminderHistory.save(context, reminder, Status.PENDING, System.currentTimeMillis())
                val open = AlarmActivity.intent(context, reminder)
                val inApp = com.example.alertsystem.AlertApp.isVisible
                AlarmNotifications.ring(context, open, inApp)
                if (inApp) context.startActivity(open)
            }
            if (!intent.getBooleanExtra("snoozed", false)) AlarmScheduler.schedule(context, reminder)
        }
    }
}

// Android forgets alarms on reboot; also reschedules after a time zone change
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = inBackground {
        AlarmScheduler.sync(context, ReminderContainer(context).repository.getAllReminders().first())
    }
}