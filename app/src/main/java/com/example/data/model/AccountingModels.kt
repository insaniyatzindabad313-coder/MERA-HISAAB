package com.example.data.model

import com.example.data.local.entity.PersonEntity
import com.example.data.local.entity.TransactionEntity

data class PersonBalance(
    val personId: Long,
    val personName: String,
    val phone: String,
    val totalGivenPaise: Long = 0L,
    val totalReceivedBackPaise: Long = 0L,
    val openingReceivablePaise: Long = 0L,
    val netReceivablePaise: Long = 0L,
    val totalBorrowedPaise: Long = 0L,
    val totalRepaidPaise: Long = 0L,
    val openingPayablePaise: Long = 0L,
    val netPayablePaise: Long = 0L,
    val netBalancePaise: Long = 0L, // netReceivable - netPayable
    val activeTransactionCount: Int = 0,
    val totalTransactionCount: Int = 0,
    val firstTransactionDate: Long? = null,
    val lastTransactionDate: Long? = null,
    val hasAdvanceCredit: Boolean = false,
    val advanceCreditPaise: Long = 0L
)

data class DashboardSummary(
    val totalReceivablePaise: Long = 0L, // कुल लेना बाकी (मुझे लेने हैं)
    val totalPayablePaise: Long = 0L,    // कुल देना बाकी (मुझे देने हैं)
    val totalGivenPaise: Long = 0L,       // कुल उधार दिया
    val totalBorrowedPaise: Long = 0L,    // कुल उधार लिया
    val todayGivenPaise: Long = 0L,
    val todayReceivedPaise: Long = 0L,
    val todayBorrowedPaise: Long = 0L,
    val todayRepaidPaise: Long = 0L,
    val todayTransactionCount: Int = 0,
    val thisMonthGivenPaise: Long = 0L,
    val thisMonthReceivedPaise: Long = 0L,
    val thisMonthBorrowedPaise: Long = 0L,
    val thisMonthRepaidPaise: Long = 0L,
    val totalPeopleCount: Int = 0,
    val outstandingPeopleCount: Int = 0,
    val overduePeopleCount: Int = 0
)

data class LedgerEntry(
    val transaction: TransactionEntity,
    val impactSign: String, // "+", "-", or "x" (cancelled)
    val runningReceivablePaise: Long,
    val runningPayablePaise: Long,
    val runningNetPaise: Long
)
