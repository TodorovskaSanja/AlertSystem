package com.example.alertsystem

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.example.alertsystem.core.database.ReminderContainer
import com.example.alertsystem.ui.alarm.AlarmNotifications
import com.example.alertsystem.ui.alarm.AlarmScheduler
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

class AlertApp : Application() {
    companion object {
        @Volatile private var started = 0
        val isVisible get() = started > 0
    }

    override fun onCreate() {
        super.onCreate()
        AlarmNotifications.createChannels(this)
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) { started++ }
            override fun onActivityStopped(activity: Activity) { started-- }
            override fun onActivityCreated(activity: Activity, state: Bundle?) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
        CoroutineScope(SupervisorJob() + Dispatchers.Main).launch {
            val repository = ReminderContainer(this@AlertApp).repository
            AlarmScheduler.sync(this@AlertApp, repository.getAllReminders().first())
        }
    }
}