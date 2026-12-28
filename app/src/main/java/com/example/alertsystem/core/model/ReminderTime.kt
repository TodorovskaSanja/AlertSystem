package com.example.alertsystem.core.model

import com.example.alertsystem.core.database.ReminderEntity
import java.text.SimpleDateFormat
import java.util.*

// shared helpers
const val GRACE_MS = 30 * 60_000L   // time to respond before a reminder counts as missed

private fun keyFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

// Local date of a moment, as stored in reminder_log.date
fun dayKey(millis: Long): String = keyFormat().format(Date(millis))

// The DatePicker returns midnight UTC, so format it in UTC
fun pickerKey(utcMillis: Long): String =
    keyFormat().apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(utcMillis))

// Today as midnight UTC, the format DatePicker uses
fun todayUtcMillis(): Long {
    val now = Calendar.getInstance()
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

// 1 = Monday … 7 = Sunday, same as ReminderEntity.repeatDays
fun isoDay(cal: Calendar) = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1

fun isoDayOfKey(key: String): Int =
    isoDay(Calendar.getInstance().apply { time = keyFormat().parse(key)!! })

fun millisAt(now: Long, hour: Int, minute: Int): Long = Calendar.getInstance().apply {
    timeInMillis = now
    set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute)
    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

// "2026-12-27" + "09:00" -> the moment that reminder was due
fun dueMillis(key: String, time: String): Long =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse("$key $time")!!.time

fun clock(millis: Long): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))

// The one rule both Overview and History use
fun resolveStatus(logStatus: String?, logAt: Long, due: Long, now: Long): Status = when (logStatus) {
    Status.CONFIRMED.name -> Status.CONFIRMED
    Status.SNOOZED.name -> if (now < logAt + GRACE_MS) Status.SNOOZED else Status.MISSED
    else -> if (now < due + GRACE_MS) Status.PENDING else Status.MISSED
}

// one-time (dated) reminders

// Does this reminder fire on the given day?
fun ReminderEntity.occursOn(key: String): Boolean =
    if (date != null) date == key else isoDayOfKey(key) in repeatDays

private val mk = Locale("mk", "MK")

// "15 јануари"
fun shortDate(key: String): String =
    SimpleDateFormat("d MMMM", mk).format(keyFormat().parse(key)!!)

// "Четврток, 15 јануари"
fun longDate(key: String): String =
    SimpleDateFormat("EEEE, d MMMM", mk).format(keyFormat().parse(key)!!)
        .replaceFirstChar { it.titlecase(mk) }

// Text under a reminder: "Потврдено во 09:03", "Одложено до 11:15", "Пропуштено"
fun statusDetail(status: Status, logAt: Long?): String = when (status) {
    Status.CONFIRMED -> if (logAt != null) "Потврдено во ${clock(logAt)}" else "Потврдено"
    Status.SNOOZED -> if (logAt != null) "Одложено до ${clock(logAt)}" else "Одложено"
    Status.MISSED -> "Пропуштено"
    Status.PENDING -> if (logAt != null) "Чека потврда" else "Закажано"
}
