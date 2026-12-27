package com.example.alertsystem.ui.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alertsystem.core.database.ReminderEntity
import com.example.alertsystem.core.database.ReminderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReminderViewModel(private val repository: ReminderRepository) : ViewModel() {

    // all reminders
    val reminders: StateFlow<List<ReminderEntity>> =
        repository.getAllReminders().stateIn(scope = viewModelScope,
                                            started = SharingStarted.WhileSubscribed(5000),
                                            initialValue = emptyList()
        )

    // active reminders
    val activeReminders: StateFlow<List<ReminderEntity>> =
        repository.getActiveReminders().stateIn(scope = viewModelScope,
                                                started = SharingStarted.WhileSubscribed(5000),
                                                initialValue = emptyList()
        )

    // create reminder
    fun addReminder(reminder: ReminderEntity) {
        viewModelScope.launch { repository.insertReminder(reminder) }
    }

    // update reminder
    fun updateReminder(reminder: ReminderEntity) {
        viewModelScope.launch { repository.updateReminder(reminder) }
    }

    // update status of th reminder
    fun updateReminderStatus(id: Int, isActive: Boolean) {
        viewModelScope.launch { repository.updateReminderStatus(id, isActive) }
    }

    // delete reminder
    fun deleteReminder(id: Int) {
        viewModelScope.launch { repository.deleteReminderById(id) }
    }

    // read reminder by id
    suspend fun getReminderById(id: Int): ReminderEntity? {
        return repository.getReminderById(id)
    }
}
