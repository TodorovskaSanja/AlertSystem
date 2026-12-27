package com.example.alertsystem.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    // CREATE – add new reminder
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    // READ – read all reminders
    @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC")
    fun getAllReminders(): Flow<List<ReminderEntity>>

    // READ – read active reminders
    @Query("""
        SELECT * FROM reminders
        WHERE isActive = 1
        ORDER BY hour ASC, minute ASC
    """)
    fun getActiveReminders(): Flow<List<ReminderEntity>>

    // READ – read reminder by id
    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminderById(id: Int): ReminderEntity?

    // UPDATE – edit reminder
    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    // UPDATE – activate/deactivate
    @Query("UPDATE reminders SET isActive = :isActive WHERE id = :id")
    suspend fun updateReminderStatus(id: Int, isActive: Boolean)

    // DELETE - delete reminder
    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)

    // DELETE – delete reminder by id
    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Int)
}