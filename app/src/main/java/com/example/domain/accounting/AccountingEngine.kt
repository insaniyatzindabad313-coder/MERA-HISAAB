package com.example.domain.accounting

import com.example.data.local.entity.PersonEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.DashboardSummary
import com.example.data.model.LedgerEntry
import com.example.data.model.OpeningBalanceType
import com.example.data.model.PersonBalance
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import java.util.Calendar

object AccountingEngine {

    /**
     * Calculates the mathematically exact financial balance for a person.
     * All amounts are represented as 64-bit integer paise (1 INR = 100 paise).
     * Filtered optionally up to an exact timestamp for historical reconstruction.
     */
    fun calculatePersonBalance(
        person: PersonEntity,
        transactions: List<TransactionEntity>,
        upToTimestamp: Long? = null
    ): PersonBalance {
        val openingReceivable = if (person.openingBalanceType == OpeningBalanceType.RECEIVABLE.code) {
            person.openingBalancePaise
        } else {
            0L
        }

        val openingPayable = if (person.openingBalanceType == OpeningBalanceType.PAYABLE.code) {
            person.openingBalancePaise
        } else {
            0L
        }

        var totalGiven = 0L
        var totalReceivedBack = 0L
        var totalBorrowed = 0L
        var totalRepaid = 0L

        var activeCount = 0
        var totalCount = 0
        var firstTxDate: Long? = null
        var lastTxDate: Long? = null

        // Sort chronologically
        val sorted = transactions.sortedWith(
            compareBy<TransactionEntity> { it.transactionDate }
                .thenBy { it.createdTimestamp }
        )

        for (tx in sorted) {
            if (upToTimestamp != null && tx.transactionDate > upToTimestamp) {
                continue
            }

            totalCount++
            if (firstTxDate == null || tx.transactionDate < firstTxDate) {
                firstTxDate = tx.transactionDate
            }
            if (lastTxDate == null || tx.transactionDate > lastTxDate) {
                lastTxDate = tx.transactionDate
            }

            // Cancelled transactions do NOT contribute to financial balances
            if (tx.status == TransactionStatus.CANCELLED.name) {
                continue
            }

            activeCount++
            when (tx.type) {
                TransactionType.GIVEN.code -> totalGiven += tx.amountPaise
                TransactionType.RECEIVED_BACK.code -> totalReceivedBack += tx.amountPaise
                TransactionType.BORROWED.code -> totalBorrowed += tx.amountPaise
                TransactionType.REPAID.code -> totalRepaid += tx.amountPaise
            }
        }

        // Remaining receivable: opening + given - receivedBack
        val rawNetReceivable = openingReceivable + totalGiven - totalReceivedBack
        // Remaining payable: opening + borrowed - repaid
        val rawNetPayable = openingPayable + totalBorrowed - totalRepaid

        // Handle advance credit / overpayment without silent corruption:
        // If receivedBack > given + openingReceivable, person has paid excess advance
        val advanceCredit = if (rawNetReceivable < 0) -rawNetReceivable else 0L
        val netReceivable = if (rawNetReceivable > 0) rawNetReceivable else 0L

        // If repaid > borrowed + openingPayable, we overpaid them
        val ourAdvance = if (rawNetPayable < 0) -rawNetPayable else 0L
        val netPayable = if (rawNetPayable > 0) rawNetPayable else 0L

        // Net balance: positive means net to receive, negative means net to pay
        val netBalance = rawNetReceivable - rawNetPayable

        return PersonBalance(
            personId = person.id,
            personName = person.name,
            phone = person.phone,
            totalGivenPaise = totalGiven,
            totalReceivedBackPaise = totalReceivedBack,
            openingReceivablePaise = openingReceivable,
            netReceivablePaise = netReceivable,
            totalBorrowedPaise = totalBorrowed,
            totalRepaidPaise = totalRepaid,
            openingPayablePaise = openingPayable,
            netPayablePaise = netPayable,
            netBalancePaise = netBalance,
            activeTransactionCount = activeCount,
            totalTransactionCount = totalCount,
            firstTransactionDate = firstTxDate,
            lastTransactionDate = lastTxDate,
            hasAdvanceCredit = advanceCredit > 0L || ourAdvance > 0L,
            advanceCreditPaise = if (advanceCredit > 0L) advanceCredit else ourAdvance
        )
    }

    /**
     * Reconstructs the traditional digital Bahi running balance step-by-step
     * in chronological order.
     */
    fun reconstructLedger(
        person: PersonEntity,
        transactions: List<TransactionEntity>
    ): List<LedgerEntry> {
        val sorted = transactions.sortedWith(
            compareBy<TransactionEntity> { it.transactionDate }
                .thenBy { it.createdTimestamp }
        )

        var curReceivable = if (person.openingBalanceType == OpeningBalanceType.RECEIVABLE.code) {
            person.openingBalancePaise
        } else {
            0L
        }

        var curPayable = if (person.openingBalanceType == OpeningBalanceType.PAYABLE.code) {
            person.openingBalancePaise
        } else {
            0L
        }

        val result = mutableListOf<LedgerEntry>()

        for (tx in sorted) {
            val isCancelled = tx.status == TransactionStatus.CANCELLED.name

            if (!isCancelled) {
                when (tx.type) {
                    TransactionType.GIVEN.code -> curReceivable += tx.amountPaise
                    TransactionType.RECEIVED_BACK.code -> curReceivable -= tx.amountPaise
                    TransactionType.BORROWED.code -> curPayable += tx.amountPaise
                    TransactionType.REPAID.code -> curPayable -= tx.amountPaise
                }
            }

            val sign = if (isCancelled) {
                "x"
            } else when (tx.type) {
                TransactionType.GIVEN.code, TransactionType.BORROWED.code -> "+"
                TransactionType.RECEIVED_BACK.code, TransactionType.REPAID.code -> "-"
                else -> ""
            }

            result.add(
                LedgerEntry(
                    transaction = tx,
                    impactSign = sign,
                    runningReceivablePaise = curReceivable,
                    runningPayablePaise = curPayable,
                    runningNetPaise = curReceivable - curPayable
                )
            )
        }

        return result
    }

    /**
     * Calculates the aggregate financial position for the dashboard.
     */
    fun calculateDashboardSummary(
        persons: List<PersonEntity>,
        allTransactions: List<TransactionEntity>,
        nowTimestamp: Long = System.currentTimeMillis()
    ): DashboardSummary {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = nowTimestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfToday = calendar.timeInMillis
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val startOfMonth = calendar.timeInMillis

        var totalReceivable = 0L
        var totalPayable = 0L
        var outstandingCount = 0
        var overdueCount = 0

        // Compute person balances
        val txByPerson = allTransactions.groupBy { it.personId }
        for (person in persons) {
            val personTxs = txByPerson[person.id] ?: emptyList()
            val balance = calculatePersonBalance(person, personTxs)

            totalReceivable += balance.netReceivablePaise
            totalPayable += balance.netPayablePaise

            if (balance.netReceivablePaise > 0L || balance.netPayablePaise > 0L) {
                outstandingCount++
            }

            if (person.dueDate != null && person.dueDate < nowTimestamp && balance.netReceivablePaise > 0L) {
                overdueCount++
            }
        }

        var totalGiven = 0L
        var totalBorrowed = 0L
        var todayGiven = 0L
        var todayReceived = 0L
        var todayBorrowed = 0L
        var todayRepaid = 0L
        var todayTxCount = 0
        var monthGiven = 0L
        var monthReceived = 0L
        var monthBorrowed = 0L
        var monthRepaid = 0L

        for (tx in allTransactions) {
            if (tx.status == TransactionStatus.CANCELLED.name) continue

            val amount = tx.amountPaise
            when (tx.type) {
                TransactionType.GIVEN.code -> {
                    totalGiven += amount
                    if (tx.transactionDate >= startOfToday) todayGiven += amount
                    if (tx.transactionDate >= startOfMonth) monthGiven += amount
                }
                TransactionType.RECEIVED_BACK.code -> {
                    if (tx.transactionDate >= startOfToday) todayReceived += amount
                    if (tx.transactionDate >= startOfMonth) monthReceived += amount
                }
                TransactionType.BORROWED.code -> {
                    totalBorrowed += amount
                    if (tx.transactionDate >= startOfToday) todayBorrowed += amount
                    if (tx.transactionDate >= startOfMonth) monthBorrowed += amount
                }
                TransactionType.REPAID.code -> {
                    if (tx.transactionDate >= startOfToday) todayRepaid += amount
                    if (tx.transactionDate >= startOfMonth) monthRepaid += amount
                }
            }

            if (tx.transactionDate >= startOfToday) {
                todayTxCount++
            }
        }

        return DashboardSummary(
            totalReceivablePaise = totalReceivable,
            totalPayablePaise = totalPayable,
            totalGivenPaise = totalGiven,
            totalBorrowedPaise = totalBorrowed,
            todayGivenPaise = todayGiven,
            todayReceivedPaise = todayReceived,
            todayBorrowedPaise = todayBorrowed,
            todayRepaidPaise = todayRepaid,
            todayTransactionCount = todayTxCount,
            thisMonthGivenPaise = monthGiven,
            thisMonthReceivedPaise = monthReceived,
            thisMonthBorrowedPaise = monthBorrowed,
            thisMonthRepaidPaise = monthRepaid,
            totalPeopleCount = persons.size,
            outstandingPeopleCount = outstandingCount,
            overduePeopleCount = overdueCount
        )
    }
}
