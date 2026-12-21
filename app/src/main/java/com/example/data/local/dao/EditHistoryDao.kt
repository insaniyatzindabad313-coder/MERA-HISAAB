package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.EditHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EditHistoryDao {
    @Query("SELECT * FROM edit_history WHERE transactionId = :txId ORDER BY modifiedAt DESC")
    fun getHistoryForTransaction(txId: String): Flow<List<EditHistoryEntity>>

    @Query("SELECT * FROM edit_history WHERE personId = :personId ORDER BY modifiedAt DESC")
    fun getHistoryForPerson(personId: Long): Flow<List<EditHistoryEntity>>

    @Query("SELECT * FROM edit_history ORDER BY modifiedAt DESC")
    fun getAllEditHistory(): Flow<List<EditHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEditHistory(history: EditHistoryEntity): Long
}
