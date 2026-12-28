package com.example.alertsystem.ui.overview

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.alertsystem.core.database.ReminderEntity
import com.example.alertsystem.core.database.ReminderLog
import com.example.alertsystem.core.database.ReminderLogDao
import com.example.alertsystem.core.database.ReminderRepository
import com.example.alertsystem.core.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*


data class TodayItem(
    val reminderId: Int,
    val title: String,
    val time: String,
    val status: Status,
    val date: String = "",        // "yyyy-MM-dd"
    val detail: String = "",      // "Потврдено во 09:03"
    val message: String = "",
    val icon: String = "",
)

enum class DayState { OK, MISSED, NO_DATA, FUTURE }

data class WeekDay(val label: String, val state: DayState, val isToday: Boolean, val date: String = "")

data class OverviewUiState(
    val patientName: String = "Баба Марија",   // hardcoded until Team 1 provides patient linking
    val patientPhone: String = "",
    val dateLabel: String = "",
    val today: List<TodayItem> = emptyList(),
    val needsCheck: List<TodayItem> = emptyList(),
    val week: List<WeekDay> = emptyList(),
    val weekSummary: String = "",
) {
    val confirmedToday get() = today.count { it.status == Status.CONFIRMED }
}

// Stores which missed reminders the caregiver has marked as reviewed ("id|yyyy-MM-dd")
class ReviewedStore(context: Context) {
    private val prefs = context.getSharedPreferences("overview_reviewed", Context.MODE_PRIVATE)
    fun all(): Set<String> = prefs.getStringSet("keys", emptySet()).orEmpty()
    fun add(id: Int, date: String) = prefs.edit().putStringSet("keys", all() + "$id|$date").apply()
}

class OverviewViewModel(
    repository: ReminderRepository,
    logDao: ReminderLogDao,
    private val reviewedStore: ReviewedStore,
) : ViewModel() {

    private val reviewed = MutableStateFlow(reviewedStore.all())
    private val ticker = flow { while (true) { emit(System.currentTimeMillis()); delay(60_000) } }

    val state: StateFlow<OverviewUiState> = combine(
        repository.getActiveReminders(),
        logDao.between(dayKey(mondayOf(System.currentTimeMillis())), dayKey(System.currentTimeMillis())),
        reviewed,
        ticker,
    ) { reminders, logs, reviewedKeys, now -> build(reminders, logs, reviewedKeys, now) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OverviewUiState())

    fun markReviewed(item: TodayItem) {
        reviewedStore.add(item.reminderId, dayKey(System.currentTimeMillis()))
        reviewed.value = reviewedStore.all()
    }

    private fun build(
        reminders: List<ReminderEntity>,
        logs: List<ReminderLog>,
        reviewedKeys: Set<String>,
        now: Long,
    ): OverviewUiState {
        val todayKey = dayKey(now)
        val todayLogs = logs.filter { it.date == todayKey }.associateBy { it.reminderId }

        // Today: every active reminder scheduled for today's weekday
        val today = reminders.filter { it.occursOn(todayKey) }.map { r ->
            val due = millisAt(now, r.hour, r.minute)
            val log = todayLogs[r.id]
            val status = resolveStatus(log?.status, log?.at ?: 0L, due, now)
            TodayItem(
                reminderId = r.id,
                title = r.title,
                time = "%02d:%02d".format(r.hour, r.minute),
                status = status,
                date = todayKey,
                detail = statusDetail(status, log?.at),
                message = r.message,
                icon = r.icon,
            )
        }

        val needsCheck = today.filter {
            it.status == Status.MISSED && "${it.reminderId}|$todayKey" !in reviewedKeys
        }

        // This week: Monday..Sunday
        val labels = listOf("Пон", "Вто", "Сре", "Чет", "Пет", "Саб", "Нед")
        val cal = Calendar.getInstance().apply { timeInMillis = mondayOf(now) }
        val week = labels.map { label ->
            val key = dayKey(cal.timeInMillis)
            val state = when {
                key > todayKey -> DayState.FUTURE
                key == todayKey -> if (today.any { it.status == Status.MISSED }) DayState.MISSED
                else if (today.isEmpty()) DayState.NO_DATA else DayState.OK
                else -> {
                    val dayLogs = logs.filter { it.date == key }
                    when {
                        dayLogs.isEmpty() -> DayState.NO_DATA
                        dayLogs.all { it.status == Status.CONFIRMED.name } -> DayState.OK
                        else -> DayState.MISSED   // a PENDING/SNOOZED left on a past day was never confirmed
                    }
                }
            }
            cal.add(Calendar.DAY_OF_YEAR, 1)
            WeekDay(label, state, key == todayKey, key)
        }
        val counted = week.count { it.state == DayState.OK || it.state == DayState.MISSED }
        val okDays = week.count { it.state == DayState.OK }

        return OverviewUiState(
            dateLabel = "Денес, " + SimpleDateFormat("d MMMM", Locale("mk", "MK")).format(Date(now)),
            today = today,
            needsCheck = needsCheck,
            week = week,
            weekSummary = "$okDays од $counted дена без пропуштено",
        )
    }
}

// ---- date helper ----
private fun mondayOf(now: Long) = Calendar.getInstance().apply {
    timeInMillis = now
    add(Calendar.DAY_OF_YEAR, -(isoDay(this) - 1))
}.timeInMillis

// ---- factory, same pattern as ReminderViewModelFactory ----
class OverviewViewModelFactory(
    private val repository: ReminderRepository,
    private val logDao: ReminderLogDao,
    private val reviewed: ReviewedStore,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return OverviewViewModel(repository, logDao, reviewed) as T
    }
}