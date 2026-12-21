package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = PersonEntity::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["personId"]),
        Index(value = ["transactionDate"]),
        Index(value = ["status"]),
        Index(value = ["type"])
    ]
)
data class TransactionEntity(
    @PrimaryKey
    val id: String, // UUID
    val personId: Long,
    val type: String, // GIVEN, BORROWED, RECEIVED_BACK, REPAID
    val amountPaise: Long,
    val transactionDate: Long,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val updatedTimestamp: Long = System.currentTimeMillis(),
    val paymentMethod: String = "CASH",
    val description: String = "",
    val referenceNumber: String = "",
    val status: String = "ACTIVE", // ACTIVE, CANCELLED
    val cancellationReason: String? = null,
    val cancelledAt: Long? = null,
    val createdBy: String = "Self",
    val isSynced: Boolean = false
)
