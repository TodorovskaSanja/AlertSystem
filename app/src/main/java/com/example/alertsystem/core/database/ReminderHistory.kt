package com.example.alertsystem.core.database

import android.content.Context
import androidx.room.*
import com.example.alertsystem.core.model.Status
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "reminder_log", primaryKeys = ["reminderId", "date"])
data class ReminderLog(
    val reminderId: Int,
    val date: String,
    val title: String,
    val time: String,
    val status: String, // 'PENDING' / 'CONFIRMED' / 'SNOOZED'
    val at: Long, // when it happened; for SNOOZED: until when
)

@Dao
interface ReminderLogDao {
    @Query("SELECT * FROM reminder_log WHERE date = :date")
    fun forDate(date: String): Flow<List<ReminderLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(log: ReminderLog)

    @Query("SELECT * FROM reminder_log ORDER BY date DESC, time DESC")
    fun all(): Flow<List<ReminderLog>>

    @Query("SELECT * FROM reminder_log WHERE reminderId = :id AND date = :date")
    suspend fun get(id: Int, date: String): ReminderLog?

    @Query("SELECT * FROM reminder_log WHERE date BETWEEN :from AND :to")
    fun between(from: String, to: String): Flow<List<ReminderLog>>
}

object ReminderHistory {
    suspend fun save(context: Context, r: ReminderEntity, status: Status, at: Long) {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        ReminderDatabase.getDatabase(context).logDao().save(
            ReminderLog(r.id, date, r.title, "%02d:%02d".format(r.hour, r.minute), status.name, at)
        )
    }

    fun record(context: Context, id: Int, status: Status, at: Long = System.currentTimeMillis()) {
        val app = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            ReminderDatabase.getDatabase(app).reminderDao().getReminderById(id)
                ?.let { save(app, it, status, at) }
        }
    }
}