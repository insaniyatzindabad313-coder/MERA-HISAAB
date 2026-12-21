package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_closings",
    indices = [
        Index(value = ["closingDate"], unique = true),
        Index(value = ["closingTimestamp"])
    ]
)
data class DailyClosingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val closingDate: String, // Format: YYYY-MM-DD
    val closingTimestamp: Long = System.currentTimeMillis(),
    val totalGivenPaise: Long = 0L,
    val totalBorrowedPaise: Long = 0L,
    val totalReceivedPaise: Long = 0L,
    val totalRepaidPaise: Long = 0L,
    val transactionCount: Int = 0,
    val overallReceivablePaise: Long = 0L,
    val overallPayablePaise: Long = 0L,
    val notes: String = "",
    val closedBy: String = "Self",
    val isClosed: Boolean = true
)
