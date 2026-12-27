package com.example.alertsystem.ui.alarm

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.alertsystem.core.database.ReminderEntity
import com.example.alertsystem.core.database.ReminderHistory
import com.example.alertsystem.core.model.Status
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import mk.ukim.finki.blizu.core.designsystem.FinkiTheme

class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val id = intent.getIntExtra("id", -1)
        val alarm = AlarmInfo(
            title = intent.getStringExtra("title").orEmpty(),
            message = intent.getStringExtra("message").orEmpty(),
            icon = intent.getStringExtra("icon").orEmpty(),
            time = intent.getStringExtra("time").orEmpty(),
        )

        setContent {
            FinkiTheme {
                AlarmScreen(
                    alarm,
                    onConfirm = {
                        ReminderHistory.record(this, id, Status.CONFIRMED)
                        AlarmScheduler.cancelSnooze(this, id)
                        AlarmNotifications.cancel(this, id)
                    },
                    onSnooze = {
                        val until = AlarmScheduler.snooze(this, id, alarm.snoozeMinutes)
                        ReminderHistory.record(this, id, Status.SNOOZED, until)
                        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(until))
                        AlarmNotifications.quiet(this, intent, "Одложено до $time")
                    },
                    onDone = ::finish,
                    onVoiceReady = { AlarmNotifications.quiet(this, intent) },
                )
            }
        }
    }

    // A second reminder arrived while this screen was open
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getIntExtra("id", -1) != this.intent.getIntExtra("id", -1)) {
            finish()
            startActivity(intent)
        }
    }

    companion object {
        fun intent(context: Context, r: ReminderEntity): Intent =
            Intent(context, AlarmActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra("id", r.id)
                .putExtra("title", r.title)
                .putExtra("message", r.message)
                .putExtra("icon", r.icon)
                .putExtra("time", "%02d:%02d".format(r.hour, r.minute))
    }
}