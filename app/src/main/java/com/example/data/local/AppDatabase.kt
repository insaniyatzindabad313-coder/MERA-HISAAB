package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.AuditLogDao
import com.example.data.local.dao.DailyClosingDao
import com.example.data.local.dao.EditHistoryDao
import com.example.data.local.dao.PersonDao
import com.example.data.local.dao.ReminderDao
import com.example.data.local.dao.TransactionDao
import com.example.data.local.entity.AuditLogEntity
import com.example.data.local.entity.DailyClosingEntity
import com.example.data.local.entity.EditHistoryEntity
import com.example.data.local.entity.PersonEntity
import com.example.data.local.entity.ReminderEntity
import com.example.data.local.entity.TransactionEntity

@Database(
    entities = [
        PersonEntity::class,
        TransactionEntity::class,
        EditHistoryEntity::class,
        AuditLogEntity::class,
        DailyClosingEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun personDao(): PersonDao
    abstract fun transactionDao(): TransactionDao
    abstract fun editHistoryDao(): EditHistoryDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun dailyClosingDao(): DailyClosingDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mera_hisaab_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
