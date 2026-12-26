package com.example.alertsystem.core.model

enum class Status { PENDING, CONFIRMED, SNOOZED, MISSED }

data class Reminder(
    val id: Int,
    val title: String,
    val time: String,
    val status: Status,
    val detail: String
)