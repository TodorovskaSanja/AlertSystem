
package com.example.alertsystem.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [ReminderEntity::class, ReminderLog::class], version = 3)
@TypeConverters(ReminderConverters::class)
abstract class ReminderDatabase : RoomDatabase() {

    abstract fun reminderDao(): ReminderDao

    abstract fun logDao(): ReminderLogDao
    companion object {
        @Volatile
        private var INSTANCE: ReminderDatabase? = null

        fun getDatabase(context: Context): ReminderDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ReminderDatabase::class.java,
                    "blizu_reminders_database"
                )
                    .addMigrations(MIGRATION, MIGRATION_2_3)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}

private val MIGRATION = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `reminder_log` (`reminderId` INTEGER NOT NULL, " +
                    "`date` TEXT NOT NULL, `title` TEXT NOT NULL, `time` TEXT NOT NULL, " +
                    "`status` TEXT NOT NULL, `at` INTEGER NOT NULL, PRIMARY KEY(`reminderId`, `date`))"
        )
    }
}

// Adds the optional date for one-time reminders; existing reminders keep date = NULL
private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `reminders` ADD COLUMN `date` TEXT")
    }
}
