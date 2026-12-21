package com.example

import com.example.data.local.entity.PersonEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.OpeningBalanceType
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.domain.accounting.AccountingEngine
import com.example.util.CurrencyUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class AccountingEngineTest {

    private fun createPerson(
        id: Long = 1L,
        name: String = "Ramesh",
        phone: String = "9876543210",
        openingPaise: Long = 0L,
        openingType: String = OpeningBalanceType.NONE.code
    ): PersonEntity {
        return PersonEntity(
            id = id,
            name = name,
            phone = phone,
            openingBalancePaise = openingPaise,
            openingBalanceType = openingType
        )
    }

    private fun createTx(
        personId: Long,
        type: TransactionType,
        amountPaise: Long,
        timestamp: Long = System.currentTimeMillis(),
        status: TransactionStatus = TransactionStatus.ACTIVE
    ): TransactionEntity {
        return TransactionEntity(
            id = UUID.randomUUID().toString(),
            personId = personId,
            type = type.code,
            amountPaise = amountPaise,
            transactionDate = timestamp,
            status = status.name
        )
    }

    @Test
    fun testGivenMoneyIncreasesReceivable() {
        val person = createPerson()
        val tx = createTx(person.id, TransactionType.GIVEN, 1000000L) // ₹10,000

        val balance = AccountingEngine.calculatePersonBalance(person, listOf(tx))
        assertEquals(1000000L, balance.totalGivenPaise)
        assertEquals(1000000L, balance.netReceivablePaise)
        assertEquals(0L, balance.netPayablePaise)
        assertEquals(1000000L, balance.netBalancePaise)
    }

    @Test
    fun testGivenMultipleTimesAndPartialRepayment() {
        // Ramesh: Given ₹10,000, Given again ₹5,000, Received back ₹4,000 -> Remaining receivable ₹11,000
        val person = createPerson()
        val tx1 = createTx(person.id, TransactionType.GIVEN, 1000000L) // ₹10,000
        val tx2 = createTx(person.id, TransactionType.GIVEN, 500000L)  // ₹5,000
        val tx3 = createTx(person.id, TransactionType.RECEIVED_BACK, 400000L) // ₹4,000

        val balance = AccountingEngine.calculatePersonBalance(person, listOf(tx1, tx2, tx3))
        assertEquals(1500000L, balance.totalGivenPaise)
        assertEquals(400000L, balance.totalReceivedBackPaise)
        assertEquals(1100000L, balance.netReceivablePaise)
        assertEquals(1100000L, balance.netBalancePaise)
    }

    @Test
    fun testFullRepaymentSettlesToZero() {
        val person = createPerson()
        val tx1 = createTx(person.id, TransactionType.GIVEN, 500000L) // ₹5,000
        val tx2 = createTx(person.id, TransactionType.RECEIVED_BACK, 500000L) // ₹5,000

        val balance = AccountingEngine.calculatePersonBalance(person, listOf(tx1, tx2))
        assertEquals(0L, balance.netReceivablePaise)
        assertEquals(0L, balance.netBalancePaise)
    }

    @Test
    fun testBorrowingAndRepaying() {
        // Borrowed ₹20,000, Repaid ₹5,000 -> Remaining payable ₹15,000
        val person = createPerson()
        val tx1 = createTx(person.id, TransactionType.BORROWED, 2000000L) // ₹20,000
        val tx2 = createTx(person.id, TransactionType.REPAID, 500000L)    // ₹5,000

        val balance = AccountingEngine.calculatePersonBalance(person, listOf(tx1, tx2))
        assertEquals(2000000L, balance.totalBorrowedPaise)
        assertEquals(500000L, balance.totalRepaidPaise)
        assertEquals(1500000L, balance.netPayablePaise)
        assertEquals(-1500000L, balance.netBalancePaise)
    }

    @Test
    fun testOpeningBalanceReceivable() {
        val person = createPerson(
            openingPaise = 250000L, // ₹2,500
            openingType = OpeningBalanceType.RECEIVABLE.code
        )
        val tx = createTx(person.id, TransactionType.GIVEN, 100000L) // ₹1,000

        val balance = AccountingEngine.calculatePersonBalance(person, listOf(tx))
        assertEquals(350000L, balance.netReceivablePaise)
    }

    @Test
    fun testOpeningBalancePayable() {
        val person = createPerson(
            openingPaise = 150000L, // ₹1,500
            openingType = OpeningBalanceType.PAYABLE.code
        )
        val tx = createTx(person.id, TransactionType.REPAID, 50000L) // ₹500

        val balance = AccountingEngine.calculatePersonBalance(person, listOf(tx))
        assertEquals(100000L, balance.netPayablePaise)
    }

    @Test
    fun testCancelledTransactionExclusionFromActiveBalance() {
        val person = createPerson()
        val tx1 = createTx(person.id, TransactionType.GIVEN, 1000000L)
        val tx2 = createTx(person.id, TransactionType.GIVEN, 500000L, status = TransactionStatus.CANCELLED)

        val balance = AccountingEngine.calculatePersonBalance(person, listOf(tx1, tx2))
        assertEquals(1000000L, balance.totalGivenPaise)
        assertEquals(1000000L, balance.netReceivablePaise)
        assertEquals(1, balance.activeTransactionCount)
        assertEquals(2, balance.totalTransactionCount)
    }

    @Test
    fun testAdvanceCreditOverpayment() {
        // Loan ₹2,000, Person pays back ₹3,000 -> Advance credit ₹1,000
        val person = createPerson()
        val tx1 = createTx(person.id, TransactionType.GIVEN, 200000L)
        val tx2 = createTx(person.id, TransactionType.RECEIVED_BACK, 300000L)

        val balance = AccountingEngine.calculatePersonBalance(person, listOf(tx1, tx2))
        assertEquals(0L, balance.netReceivablePaise)
        assertTrue(balance.hasAdvanceCredit)
        assertEquals(100000L, balance.advanceCreditPaise)
    }

    @Test
    fun testHistoricalReconstruction() {
        val person = createPerson()
        val t0 = 1000000L
        val t1 = 2000000L
        val t2 = 3000000L

        val tx1 = createTx(person.id, TransactionType.GIVEN, 100000L, timestamp = t0)
        val tx2 = createTx(person.id, TransactionType.GIVEN, 200000L, timestamp = t1)
        val tx3 = createTx(person.id, TransactionType.RECEIVED_BACK, 50000L, timestamp = t2)

        // At t1, only tx1 and tx2 existed
        val balanceAtT1 = AccountingEngine.calculatePersonBalance(person, listOf(tx1, tx2, tx3), upToTimestamp = t1)
        assertEquals(300000L, balanceAtT1.netReceivablePaise)

        // At t2, all 3 exist
        val balanceAtT2 = AccountingEngine.calculatePersonBalance(person, listOf(tx1, tx2, tx3), upToTimestamp = t2)
        assertEquals(250000L, balanceAtT2.netReceivablePaise)
    }

    @Test
    fun testIndianCurrencyFormatting() {
        // ₹1,00,000 (1 Lakh) = 10,000,000 paise
        val lakh = CurrencyUtils.formatPaiseToRupees(10000000L)
        assertEquals("₹1,00,000", lakh)

        // ₹1,500.50 = 150,050 paise
        val withPaise = CurrencyUtils.formatPaiseToRupees(150050L)
        assertEquals("₹1,500.50", withPaise)

        // Parsing
        assertEquals(10000000L, CurrencyUtils.parseRupeesToPaise("1,00,000"))
        assertEquals(150050L, CurrencyUtils.parseRupeesToPaise("1500.50"))
    }

    @Test
    fun testRunningLedgerReconstruction() {
        val person = createPerson()
        val tx1 = createTx(person.id, TransactionType.GIVEN, 100000L, timestamp = 1000L)
        val tx2 = createTx(person.id, TransactionType.RECEIVED_BACK, 40000L, timestamp = 2000L)
        val tx3 = createTx(person.id, TransactionType.GIVEN, 50000L, timestamp = 3000L)

        val ledger = AccountingEngine.reconstructLedger(person, listOf(tx1, tx2, tx3))
        assertEquals(3, ledger.size)

        // Step 1: after giving 100,000 paise (₹1,000)
        assertEquals(100000L, ledger[0].runningReceivablePaise)
        assertEquals("+", ledger[0].impactSign)

        // Step 2: after receiving back 40,000 paise (₹400)
        assertEquals(60000L, ledger[1].runningReceivablePaise)
        assertEquals("-", ledger[1].impactSign)

        // Step 3: after giving 50,000 paise (₹500)
        assertEquals(110000L, ledger[2].runningReceivablePaise)
        assertEquals("+", ledger[2].impactSign)
    }

    @Test
    fun testDashboardCalculationsMultiplePersons() {
        val ramesh = createPerson(id = 1L, name = "Ramesh")
        val suresh = createPerson(id = 2L, name = "Suresh")

        // Ramesh: given ₹10,000
        val txRamesh = createTx(ramesh.id, TransactionType.GIVEN, 1000000L)
        // Suresh: borrowed ₹6,000
        val txSuresh = createTx(suresh.id, TransactionType.BORROWED, 600000L)

        val summary = AccountingEngine.calculateDashboardSummary(
            persons = listOf(ramesh, suresh),
            allTransactions = listOf(txRamesh, txSuresh)
        )

        assertEquals(1000000L, summary.totalReceivablePaise)
        assertEquals(600000L, summary.totalPayablePaise)
        assertEquals(1000000L, summary.totalGivenPaise)
        assertEquals(600000L, summary.totalBorrowedPaise)
        assertEquals(2, summary.totalPeopleCount)
        assertEquals(2, summary.outstandingPeopleCount)
    }

    @Test
    fun testMessagingGeneration() {
        val hindiMsg = com.example.util.ShareUtils.generateReminderMessage(
            personName = "रमेश",
            amountPaise = 1100000L, // ₹11,000
            isReceivable = true,
            isHindi = true
        )
        assertTrue(hindiMsg.contains("रमेश"))
        assertTrue(hindiMsg.contains("₹11,000"))
        assertTrue(hindiMsg.contains("मेरा हिसाब"))

        val englishMsg = com.example.util.ShareUtils.generateReminderMessage(
            personName = "Ramesh",
            amountPaise = 500000L, // ₹5,000
            isReceivable = true,
            isHindi = false
        )
        assertTrue(englishMsg.contains("Ramesh"))
        assertTrue(englishMsg.contains("₹5,000"))
        assertTrue(englishMsg.contains("MERA HISAAB"))
    }
}

