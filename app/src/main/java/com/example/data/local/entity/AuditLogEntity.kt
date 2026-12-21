package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "audit_logs",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["action"])
    ]
)
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val action: String, // PERSON_CREATED, TRANSACTION_CREATED, TRANSACTION_EDITED, TRANSACTION_CANCELLED, DAILY_CLOSED, etc.
    val entityId: String,
    val personName: String = "",
    val details: String,
    val timestamp: Long = System.currentTimeMillis(),
    val actor: String = "Self"
)
