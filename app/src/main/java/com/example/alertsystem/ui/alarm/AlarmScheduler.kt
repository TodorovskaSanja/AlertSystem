package com.example.alertsystem.ui.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.alertsystem.MainActivity
import com.example.alertsystem.core.database.ReminderEntity
import com.example.alertsystem.core.model.dueMillis
import java.util.Calendar

object AlarmScheduler {
    private const val FLAGS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    // Call with all reminders: schedules the active ones, cancels the rest
    fun sync(context: Context, reminders: List<ReminderEntity>) {
        val prefs = context.getSharedPreferences("alarms", Context.MODE_PRIVATE)
        val old = prefs.getStringSet("ids", emptySet()).orEmpty().map { it.toInt() }
        val active = reminders.filter { it.isActive }
        val activeIds = active.map { it.id }.toSet()

        (old - activeIds).forEach { cancel(context, it) }
        active.forEach { schedule(context, it) }
        prefs.edit().putStringSet("ids", activeIds.map { it.toString() }.toSet()).apply()
    }

    fun schedule(context: Context, reminder: ReminderEntity) {
        val at = nextTrigger(reminder)
        android.util.Log.d("Alarm", "id=${reminder.id} next=${at?.let { java.util.Date(it) }}")
        if (at == null) manager(context).cancel(operation(context, reminder.id, false))
        else set(context, at, operation(context, reminder.id, false))
    }

    fun snooze(context: Context, id: Int, minutes: Int): Long {
        val at = System.currentTimeMillis() + minutes * 60_000L
        set(context, at, operation(context, id, true))
        return at
    }

    fun cancelSnooze(context: Context, id: Int) =
        manager(context).cancel(operation(context, id, true))

    private fun cancel(context: Context, id: Int) {
        manager(context).cancel(operation(context, id, false))
        cancelSnooze(context, id)
        AlarmNotifications.cancel(context, id)
    }

    // repeatDays: 1 = Monday ... 7 = Sunday
    private fun nextTrigger(r: ReminderEntity): Long? {
        val now = System.currentTimeMillis()
        // One-time reminder: its moment, or nothing once it has passed
        r.date?.let { date ->
            val at = dueMillis(date, "%02d:%02d".format(r.hour, r.minute))
            return if (at > now) at else null
        }
        return (0..7).map { offset ->
            Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, offset)
                set(Calendar.HOUR_OF_DAY, r.hour)
                set(Calendar.MINUTE, r.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }.firstOrNull {
            it.timeInMillis > now && (it.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1 in r.repeatDays
        }?.timeInMillis
    }

    private fun manager(context: Context) =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private fun operation(context: Context, id: Int, snoozed: Boolean) = PendingIntent.getBroadcast(
        context,
        id * 2 + if (snoozed) 1 else 0,
        Intent(context, AlarmReceiver::class.java).putExtra("id", id).putExtra("snoozed", snoozed),
        FLAGS,
    )

    private fun set(context: Context, at: Long, operation: PendingIntent) {
        val manager = manager(context)
        if (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation)
            return
        }
        val show = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), FLAGS)
        manager.setAlarmClock(AlarmManager.AlarmClockInfo(at, show), operation)
    }
}