package com.example.alertsystem.ui.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.alertsystem.core.database.*
import com.example.alertsystem.core.model.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    private val repository: ReminderRepository,
    private val logDao: ReminderLogDao,
) : ViewModel() {

    private val ticker = flow { while (true) { emit(System.currentTimeMillis()); delay(60_000) } }

    // "Денес" tab
    val today: StateFlow<List<Reminder>> = ticker
        .map { dayKey(it) }
        .distinctUntilChanged()                      // moves to the new day after midnight
        .flatMapLatest { key ->
            combine(logDao.forDate(key), repository.getActiveReminders(), ticker) { logs, active, now ->
                buildDay(key, logs, active, now)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // shared logic
    private fun toReminder(key: String, log: ReminderLog, now: Long): Reminder {
        val status = resolveStatus(log.status, log.at, dueMillis(key, log.time), now)
        val detail = when (status) {
            Status.CONFIRMED -> "Потврдено во ${clock(log.at)}"
            Status.SNOOZED -> "Одложено до ${clock(log.at)}"
            Status.MISSED -> "Пропуштено"
            Status.PENDING -> "Чека потврда"
        }
        return Reminder(log.reminderId, log.title, log.time, status, detail)
    }

    private fun buildDay(
        key: String,
        logs: List<ReminderLog>,
        active: List<ReminderEntity>,
        now: Long,
    ): List<Reminder> {
        val logged = logs.map { toReminder(key, it, now) }

        val notYet = if (key >= dayKey(now)) {
            val loggedIds = logs.map { it.reminderId }.toSet()
            active.filter { it.occursOn(key) && it.id !in loggedIds }.map { r ->
                val time = "%02d:%02d".format(r.hour, r.minute)
                val status = resolveStatus(null, 0L, dueMillis(key, time), now)
                Reminder(r.id, r.title, time, status,
                    if (status == Status.MISSED) "Пропуштено" else "Закажано")
            }
        } else emptyList()

        return (logged + notYet).sortedBy { it.time }
    }
}

class HistoryViewModelFactory(
    private val repository: ReminderRepository,
    private val logDao: ReminderLogDao,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return HistoryViewModel(repository, logDao) as T
    }
}

@Composable
fun rememberHistoryViewModel(): HistoryViewModel {
    val context = LocalContext.current.applicationContext
    val factory = remember(context) {
        val container = ReminderContainer(context)
        HistoryViewModelFactory(container.repository, container.logDao)
    }
    return viewModel(factory = factory)
}