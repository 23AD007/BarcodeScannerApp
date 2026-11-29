package com.company.barcodescanner.offline

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [OfflineScanEntity::class, QueuedAttendance::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun offlineScanDao(): OfflineScanDao

    abstract fun attendanceQueue(): AttendanceQueue

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS staffpay_attendance_queue (requestId TEXT NOT NULL PRIMARY KEY, actorId TEXT NOT NULL, barcode TEXT NOT NULL, capturedAtMillis INTEGER NOT NULL, payload TEXT NOT NULL, status TEXT NOT NULL)")
            }
        }

        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "barcode_db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
    }
}
