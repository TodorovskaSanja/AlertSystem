package com.example.alertsystem.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val message: String,
    val icon: String,
    val hour: Int,
    val minute: Int,
    val repeatDays: List<Int>,
    val isActive: Boolean,
    val timeZone: String,
    // "yyyy-MM-dd" for a one-time reminder; null = repeats on repeatDays
    val date: String? = null,
)