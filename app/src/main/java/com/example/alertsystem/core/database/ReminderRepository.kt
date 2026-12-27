package com.example.alertsystem.core.database

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ReminderRepository(
    private val reminderDao: ReminderDao,
    private val onChanged: suspend () -> Unit = {},
) {

    suspend fun insertReminder(reminder: ReminderEntity): Long {
        val id = reminderDao.insertReminder(reminder)
        changed()
        return id
    }

    fun getAllReminders(): Flow<List<ReminderEntity>> = reminderDao.getAllReminders()

    fun getActiveReminders(): Flow<List<ReminderEntity>> = reminderDao.getActiveReminders()

    suspend fun getReminderById(id: Int): ReminderEntity? = reminderDao.getReminderById(id)

    suspend fun updateReminder(reminder: ReminderEntity) {
        reminderDao.updateReminder(reminder)
        changed()
    }

    suspend fun updateReminderStatus(id: Int, isActive: Boolean) {
        reminderDao.updateReminderStatus(id, isActive)
        changed()
    }

    suspend fun deleteReminder(reminder: ReminderEntity) {
        reminderDao.deleteReminder(reminder)
        changed()
    }

    suspend fun deleteReminderById(id: Int) {
        reminderDao.deleteReminderById(id)
        changed()
    }

    private suspend fun changed() = withContext(NonCancellable) { onChanged() }
}