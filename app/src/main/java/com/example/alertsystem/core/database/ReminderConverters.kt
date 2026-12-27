package com.example.alertsystem.core.database

import androidx.room.TypeConverter

class ReminderConverters {

    @TypeConverter
    fun fromDays(days: List<Int>): String {
        return days.joinToString(",")
    }

    @TypeConverter
    fun toDays(value: String): List<Int> {
        return value.split(",").mapNotNull { it.toIntOrNull() }
    }
}