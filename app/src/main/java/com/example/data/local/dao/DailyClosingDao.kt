package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.DailyClosingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyClosingDao {
    @Query("SELECT * FROM daily_closings ORDER BY closingDate DESC")
    fun getAllClosingsFlow(): Flow<List<DailyClosingEntity>>

    @Query("SELECT * FROM daily_closings WHERE closingDate = :date LIMIT 1")
    suspend fun getClosingForDate(date: String): DailyClosingEntity?

    @Query("SELECT * FROM daily_closings WHERE closingDate = :date LIMIT 1")
    fun getClosingForDateFlow(date: String): Flow<DailyClosingEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClosing(closing: DailyClosingEntity): Long

    @Update
    suspend fun updateClosing(closing: DailyClosingEntity)
}
