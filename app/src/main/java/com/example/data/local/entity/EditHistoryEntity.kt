package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "edit_history",
    indices = [
        Index(value = ["transactionId"]),
        Index(value = ["personId"]),
        Index(value = ["modifiedAt"])
    ]
)
data class EditHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val transactionId: String,
    val personId: Long,
    val previousAmountPaise: Long,
    val newAmountPaise: Long,
    val previousType: String,
    val newType: String,
    val previousDate: Long,
    val newDate: Long,
    val previousDescription: String,
    val newDescription: String,
    val previousPaymentMethod: String,
    val newPaymentMethod: String,
    val modifiedAt: Long = System.currentTimeMillis(),
    val modificationReason: String,
    val modifiedBy: String = "Self"
)
