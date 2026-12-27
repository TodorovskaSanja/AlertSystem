package com.example.alertsystem.ui.alarm

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.alertsystem.R

object AlarmNotifications {

    private const val IN_APP = "alarm_in_app"
    private const val RING = "alarm_ring"
    private const val QUIET = "alarm_quiet"
    private val vibration = longArrayOf(0, 800, 600)
    private fun sound() = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val ring = NotificationChannel(RING, "Аларми", NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(sound(), AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
            enableVibration(true)
            vibrationPattern = vibration
        }
        val quiet = NotificationChannel(QUIET, "Одложени потсетници", NotificationManager.IMPORTANCE_LOW)

        // DEFAULT importance: sound, but no pop-up
        val inApp = NotificationChannel(IN_APP, "Аларми во апликацијата", NotificationManager.IMPORTANCE_DEFAULT).apply {
            setSound(sound(), AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
            enableVibration(true)
            vibrationPattern = vibration
        }

        manager.createNotificationChannels(listOf(ring, quiet, inApp))
    }

    private fun builder(context: Context, channel: String, open: Intent): Pair<NotificationCompat.Builder, PendingIntent> {
        val pending = PendingIntent.getActivity(
            context, open.getIntExtra("id", 0), open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(open.getStringExtra("title"))
            .setContentIntent(pending)
        return builder to pending
    }

    fun ring(context: Context, open: Intent, inApp: Boolean) {
        val (builder, pending) = builder(context, if (inApp) IN_APP else RING, open)
        val notification = builder
            .setContentText("Време е! Допрете за да одговорите.")
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setSound(sound(), AudioManager.STREAM_ALARM)
            .setVibrate(vibration)
            .setOngoing(true)
            .setTimeoutAfter(5 * 60_000L)
            .apply { if (!inApp) setFullScreenIntent(pending, true) }
            .build()
        notification.flags = notification.flags or Notification.FLAG_INSISTENT // keep ringing
        post(context, open, notification)
    }

    // Stops the ringing but stays in the tray
    fun quiet(context: Context, open: Intent, text: String = "Чека одговор") {
        cancel(context, open.getIntExtra("id", 0))
        val notification = builder(context, QUIET, open).first
            .setContentText(text)
            .setOngoing(true)
            .build()
        post(context, open, notification)
    }

    fun cancel(context: Context, id: Int) = NotificationManagerCompat.from(context).cancel(id)

    @SuppressLint("MissingPermission")
    private fun post(context: Context, open: Intent, notification: Notification) {
        val manager = NotificationManagerCompat.from(context)
        if (manager.areNotificationsEnabled()) manager.notify(open.getIntExtra("id", 0), notification)
    }
}