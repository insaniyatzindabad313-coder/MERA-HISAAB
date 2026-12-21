package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.entity.AuditLogEntity
import com.example.data.local.entity.DailyClosingEntity
import com.example.data.local.entity.EditHistoryEntity
import com.example.data.local.entity.PersonEntity
import com.example.data.local.entity.ReminderEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.DashboardSummary
import com.example.data.model.PersonBalance
import com.example.data.model.TransactionStatus
import com.example.domain.accounting.AccountingEngine
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

class HisaabRepository(private val db: AppDatabase) {

    private val personDao = db.personDao()
    private val transactionDao = db.transactionDao()
    private val editHistoryDao = db.editHistoryDao()
    private val auditLogDao = db.auditLogDao()
    private val dailyClosingDao = db.dailyClosingDao()
    private val reminderDao = db.reminderDao()

    // --- PERSON OPERATIONS ---

    fun getAllPersons(): Flow<List<PersonEntity>> = personDao.getAllPersonsFlow()

    fun searchPersons(query: String): Flow<List<PersonEntity>> = personDao.searchPersons(query)

    fun getPersonByIdFlow(id: Long): Flow<PersonEntity?> = personDao.getPersonByIdFlow(id)

    suspend fun getPersonById(id: Long): PersonEntity? = personDao.getPersonById(id)

    suspend fun addPerson(person: PersonEntity): Long {
        val personId = personDao.insertPerson(person)
        auditLogDao.insertAuditLog(
            AuditLogEntity(
                action = "PERSON_CREATED",
                entityId = personId.toString(),
                personName = person.name,
                details = "व्यक्ति जोड़ा गया: ${person.name}, मोबाइल: ${person.phone}, प्रारंभिक शेष: ₹${person.openingBalancePaise / 100} (${person.openingBalanceType})"
            )
        )
        return personId
    }

    suspend fun updatePerson(person: PersonEntity) {
        personDao.updatePerson(person.copy(updatedAt = System.currentTimeMillis()))
        auditLogDao.insertAuditLog(
            AuditLogEntity(
                action = "PERSON_UPDATED",
                entityId = person.id.toString(),
                personName = person.name,
                details = "व्यक्ति की जानकारी अपडेट की गई: ${person.name}"
            )
        )
    }

    suspend fun deletePerson(person: PersonEntity) {
        personDao.deletePerson(person)
        auditLogDao.insertAuditLog(
            AuditLogEntity(
                action = "PERSON_DELETED",
                entityId = person.id.toString(),
                personName = person.name,
                details = "व्यक्ति और संबंधित खाते हटाए गए: ${person.name}"
            )
        )
    }

    // --- TRANSACTION OPERATIONS ---

    fun getAllTransactions(): Flow<List<TransactionEntity>> = transactionDao.getAllTransactionsFlow()

    fun getTransactionsForPerson(personId: Long): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsForPersonFlow(personId)

    suspend fun getTransactionsForPersonAscSync(personId: Long): List<TransactionEntity> =
        transactionDao.getTransactionsForPersonAscSync(personId)

    suspend fun getTransactionById(id: String): TransactionEntity? =
        transactionDao.getTransactionById(id)

    fun getRecentActiveTransactions(limit: Int = 10): Flow<List<TransactionEntity>> =
        transactionDao.getRecentActiveTransactions(limit)

    suspend fun addTransaction(tx: TransactionEntity) {
        transactionDao.insertTransaction(tx)
        val person = personDao.getPersonById(tx.personId)
        val personName = person?.name ?: "ID:${tx.personId}"

        auditLogDao.insertAuditLog(
            AuditLogEntity(
                action = "TRANSACTION_CREATED",
                entityId = tx.id,
                personName = personName,
                details = "लेन-देन दर्ज: ${tx.type}, राशि: ₹${tx.amountPaise / 100}, माध्यम: ${tx.paymentMethod}, विवरण: ${tx.description}"
            )
        )
    }

    /**
     * Permanent Digital Bahi Edit:
     * Never silently overwrite! Preserves full edit history with before-and-after and reason.
     */
    suspend fun editTransaction(
        oldTx: TransactionEntity,
        updatedTx: TransactionEntity,
        modificationReason: String,
        modifiedBy: String = "Self"
    ) {
        val historyRecord = EditHistoryEntity(
            transactionId = oldTx.id,
            personId = oldTx.personId,
            previousAmountPaise = oldTx.amountPaise,
            newAmountPaise = updatedTx.amountPaise,
            previousType = oldTx.type,
            newType = updatedTx.type,
            previousDate = oldTx.transactionDate,
            newDate = updatedTx.transactionDate,
            previousDescription = oldTx.description,
            newDescription = updatedTx.description,
            previousPaymentMethod = oldTx.paymentMethod,
            newPaymentMethod = updatedTx.paymentMethod,
            modifiedAt = System.currentTimeMillis(),
            modificationReason = modificationReason,
            modifiedBy = modifiedBy
        )
        editHistoryDao.insertEditHistory(historyRecord)

        transactionDao.updateTransaction(
            updatedTx.copy(updatedTimestamp = System.currentTimeMillis())
        )

        val person = personDao.getPersonById(oldTx.personId)
        val personName = person?.name ?: "ID:${oldTx.personId}"

        auditLogDao.insertAuditLog(
            AuditLogEntity(
                action = "TRANSACTION_EDITED",
                entityId = oldTx.id,
                personName = personName,
                details = "लेन-देन संशोधित किया गया: पुरानी राशि ₹${oldTx.amountPaise / 100} -> नई राशि ₹${updatedTx.amountPaise / 100}. कारण: $modificationReason"
            )
        )
    }

    /**
     * Permanent Digital Bahi Reversal / Cancellation:
     * Never physically erase financial records! Marks as CANCELLED with audit reason.
     */
    suspend fun cancelTransaction(
        txId: String,
        cancellationReason: String,
        cancelledBy: String = "Self"
    ) {
        val existingTx = transactionDao.getTransactionById(txId) ?: return
        val cancelledTx = existingTx.copy(
            status = TransactionStatus.CANCELLED.name,
            cancellationReason = cancellationReason,
            cancelledAt = System.currentTimeMillis(),
            updatedTimestamp = System.currentTimeMillis()
        )
        transactionDao.updateTransaction(cancelledTx)

        val person = personDao.getPersonById(existingTx.personId)
        val personName = person?.name ?: "ID:${existingTx.personId}"

        auditLogDao.insertAuditLog(
            AuditLogEntity(
                action = "TRANSACTION_CANCELLED",
                entityId = txId,
                personName = personName,
                details = "लेन-देन रद्द/रिवर्स किया गया (ID: $txId): राशि ₹${existingTx.amountPaise / 100}. कारण: $cancellationReason. द्वारा: $cancelledBy"
            )
        )
    }

    // --- DAILY CLOSING OPERATIONS ---

    fun getAllDailyClosings(): Flow<List<DailyClosingEntity>> = dailyClosingDao.getAllClosingsFlow()

    suspend fun closeDailyLedger(
        notes: String,
        closingDate: String = DateUtils.formatIsoDate(System.currentTimeMillis())
    ): DailyClosingEntity {
        val startOfDay = DateUtils.getStartOfDay()
        val endOfDay = DateUtils.getEndOfDay()

        val todayTxs = transactionDao.getTransactionsBetweenSync(startOfDay, endOfDay)
        val allPersons = personDao.getAllPersonsSync()
        val allTxs = transactionDao.getAllTransactionsSync()

        var given = 0L
        var borrowed = 0L
        var received = 0L
        var repaid = 0L
        var count = 0

        for (tx in todayTxs) {
            if (tx.status == TransactionStatus.CANCELLED.name) continue
            count++
            when (tx.type) {
                "GIVEN" -> given += tx.amountPaise
                "BORROWED" -> borrowed += tx.amountPaise
                "RECEIVED_BACK" -> received += tx.amountPaise
                "REPAID" -> repaid += tx.amountPaise
            }
        }

        // Compute dashboard summary using AccountingEngine
        val summary = AccountingEngine.calculateDashboardSummary(
            persons = allPersons,
            allTransactions = allTxs
        )

        val closing = DailyClosingEntity(
            closingDate = closingDate,
            closingTimestamp = System.currentTimeMillis(),
            totalGivenPaise = given,
            totalBorrowedPaise = borrowed,
            totalReceivedPaise = received,
            totalRepaidPaise = repaid,
            transactionCount = count,
            overallReceivablePaise = summary.totalReceivablePaise,
            overallPayablePaise = summary.totalPayablePaise,
            notes = notes,
            isClosed = true
        )

        val existing = dailyClosingDao.getClosingForDate(closingDate)
        if (existing != null) {
            dailyClosingDao.updateClosing(closing.copy(id = existing.id))
        } else {
            dailyClosingDao.insertClosing(closing)
        }

        auditLogDao.insertAuditLog(
            AuditLogEntity(
                action = "DAILY_CLOSED",
                entityId = closingDate,
                details = "दैनिक बही बंद की गई (दिनांक $closingDate): कुल लेन-देन $count, दिया: ₹${given / 100}, मिला: ₹${received / 100}"
            )
        )

        return closing
    }

    // --- AUDIT & HISTORY ---

    fun getAllAuditLogs(): Flow<List<AuditLogEntity>> = auditLogDao.getAllAuditLogs()

    fun getEditHistoryForPerson(personId: Long): Flow<List<EditHistoryEntity>> =
        editHistoryDao.getHistoryForPerson(personId)

    fun getEditHistoryForTransaction(txId: String): Flow<List<EditHistoryEntity>> =
        editHistoryDao.getHistoryForTransaction(txId)

    // --- REMINDERS ---

    fun getAllReminders(): Flow<List<ReminderEntity>> = reminderDao.getAllRemindersFlow()

    fun getPendingReminders(): Flow<List<ReminderEntity>> = reminderDao.getPendingRemindersFlow()

    suspend fun addReminder(reminder: ReminderEntity): Long = reminderDao.insertReminder(reminder)

    suspend fun updateReminder(reminder: ReminderEntity) = reminderDao.updateReminder(reminder)

    suspend fun deleteReminder(reminder: ReminderEntity) = reminderDao.deleteReminder(reminder)

    // --- REACTIVE AGGREGATE FLOWS ---

    /**
     * Produces reactive calculated balances for all persons.
     */
    val personBalancesFlow: Flow<List<PersonBalance>> = combine(
        personDao.getAllPersonsFlow(),
        transactionDao.getAllTransactionsFlow()
    ) { persons, transactions ->
        val txByPerson = transactions.groupBy { it.personId }
        persons.map { person ->
            val pTxs = txByPerson[person.id] ?: emptyList()
            AccountingEngine.calculatePersonBalance(person, pTxs)
        }
    }

    /**
     * Produces reactive DashboardSummary for the home screen.
     */
    val dashboardSummaryFlow: Flow<DashboardSummary> = combine(
        personDao.getAllPersonsFlow(),
        transactionDao.getAllTransactionsFlow()
    ) { persons, transactions ->
        AccountingEngine.calculateDashboardSummary(persons, transactions)
    }
}
