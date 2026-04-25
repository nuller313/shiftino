package com.nuller.shiftino.data.attendance

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Attendance::class, Settings::class, DailySettings::class], version = 4)
abstract class AppDatabase : RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDao
    abstract fun settingsDao(): SettingsDao
    abstract fun dailySettingsDao(): DailySettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS settings (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "dailyWorkingHours INTEGER NOT NULL, " +
                    "workDays TEXT NOT NULL)"
                )
                // Insert default settings
                database.execSQL(
                    "INSERT INTO settings (dailyWorkingHours, workDays) VALUES (7, '1,2,3,4,5,6')"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS daily_settings (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "date TEXT NOT NULL, " +
                    "dailyWorkingHours INTEGER NOT NULL, " +
                    "isWorkingDay INTEGER NOT NULL, " +
                    "UNIQUE(date))"
                )
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_daily_settings_date ON daily_settings(date)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Drop the old non-unique index and create a unique one
                database.execSQL("DROP INDEX IF EXISTS index_daily_settings_date")
                database.execSQL("CREATE UNIQUE INDEX index_daily_settings_date ON daily_settings(date)")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "attendance_database"
                )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
