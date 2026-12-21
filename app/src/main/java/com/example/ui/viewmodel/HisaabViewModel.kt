package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import com.example.data.model.TransactionType
import com.example.data.repository.HisaabRepository
import com.example.domain.accounting.AccountingEngine
import com.example.util.PreferenceManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class NavigationTab {
    HOME,
    PEOPLE,
    TRANSACTIONS,
    REPORTS,
    SETTINGS
}

class HisaabViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = HisaabRepository(db)
    val preferenceManager = PreferenceManager(application)

    // Language & Preferences
    val isHindi: StateFlow<Boolean> = preferenceManager.languageFlow
        .map { it == "HINDI" }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val currentTheme: StateFlow<String> = preferenceManager.themeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "SYSTEM")

    val isPinEnabled: StateFlow<Boolean> = preferenceManager.isPinEnabledFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val isAppLocked = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            val pinEnabled = preferenceManager.isPinEnabledFlow.first()
            if (pinEnabled) {
                isAppLocked.value = true
            }
        }
    }

    // Navigation State
    val currentTab = MutableStateFlow(NavigationTab.HOME)
    val selectedPersonId = MutableStateFlow<Long?>(null)
    val searchQuery = MutableStateFlow("")

    // Data Flows
    val allPersons: StateFlow<List<PersonEntity>> = repository.getAllPersons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<TransactionEntity>> = repository.getAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val personBalances: StateFlow<List<PersonBalance>> = repository.personBalancesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardSummary: StateFlow<DashboardSummary> = repository.dashboardSummaryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardSummary())

    val recentTransactions: StateFlow<List<TransactionEntity>> = repository.getRecentActiveTransactions(15)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAuditLogs: StateFlow<List<AuditLogEntity>> = repository.getAllAuditLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyClosings: StateFlow<List<DailyClosingEntity>> = repository.getAllDailyClosings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReminders: StateFlow<List<ReminderEntity>> = repository.getAllReminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Person & Transaction Map for fast lookups
    val personMap: StateFlow<Map<Long, PersonEntity>> = allPersons.map { list ->
        list.associateBy { it.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Filtered Person List based on search
    val filteredPersonBalances: StateFlow<List<PersonBalance>> = combine(
        personBalances,
        searchQuery
    ) { balances, query ->
        if (query.isBlank()) {
            balances
        } else {
            balances.filter {
                it.personName.contains(query, ignoreCase = true) ||
                        it.phone.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- ACTIONS ---

    fun navigateTo(tab: NavigationTab) {
        currentTab.value = tab
    }

    fun selectPerson(personId: Long?) {
        selectedPersonId.value = personId
    }

    fun addPerson(
        name: String,
        phone: String,
        address: String,
        notes: String,
        openingBalancePaise: Long,
        openingBalanceType: String,
        onComplete: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val person = PersonEntity(
                name = name.trim(),
                phone = phone.trim(),
                address = address.trim(),
                notes = notes.trim(),
                openingBalancePaise = openingBalancePaise,
                openingBalanceType = openingBalanceType,
                openingBalanceDate = System.currentTimeMillis()
            )
            val id = repository.addPerson(person)
            onComplete(id)
        }
    }

    fun addTransaction(
        personId: Long,
        type: TransactionType,
        amountPaise: Long,
        paymentMethod: String,
        description: String,
        referenceNumber: String,
        transactionDate: Long = System.currentTimeMillis(),
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val tx = TransactionEntity(
                id = UUID.randomUUID().toString(),
                personId = personId,
                type = type.code,
                amountPaise = amountPaise,
                transactionDate = transactionDate,
                createdTimestamp = System.currentTimeMillis(),
                updatedTimestamp = System.currentTimeMillis(),
                paymentMethod = paymentMethod,
                description = description.trim(),
                referenceNumber = referenceNumber.trim(),
                status = TransactionStatus.ACTIVE.name
            )
            repository.addTransaction(tx)
            onComplete()
        }
    }

    fun editTransaction(
        oldTx: TransactionEntity,
        newAmountPaise: Long,
        newType: String,
        newPaymentMethod: String,
        newDescription: String,
        newDate: Long,
        modificationReason: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val updatedTx = oldTx.copy(
                amountPaise = newAmountPaise,
                type = newType,
                paymentMethod = newPaymentMethod,
                description = newDescription.trim(),
                transactionDate = newDate,
                updatedTimestamp = System.currentTimeMillis()
            )
            repository.editTransaction(
                oldTx = oldTx,
                updatedTx = updatedTx,
                modificationReason = modificationReason
            )
            onComplete()
        }
    }

    fun reverseTransaction(
        txId: String,
        cancellationReason: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.cancelTransaction(
                txId = txId,
                cancellationReason = cancellationReason
            )
            onComplete()
        }
    }

    fun closeDailyLedger(notes: String, onComplete: (DailyClosingEntity) -> Unit = {}) {
        viewModelScope.launch {
            val closing = repository.closeDailyLedger(notes)
            onComplete(closing)
        }
    }

    fun addReminder(personId: Long, amountPaise: Long, dueDate: Long, notes: String) {
        viewModelScope.launch {
            repository.addReminder(
                ReminderEntity(
                    personId = personId,
                    amountPaise = amountPaise,
                    dueDate = dueDate,
                    notes = notes
                )
            )
        }
    }

    fun toggleReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.updateReminder(reminder.copy(isCompleted = !reminder.isCompleted))
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }

    fun setLanguage(isHindi: Boolean) {
        viewModelScope.launch {
            preferenceManager.setLanguage(if (isHindi) "HINDI" else "ENGLISH")
        }
    }

    fun setTheme(theme: String) {
        viewModelScope.launch {
            preferenceManager.setTheme(theme)
        }
    }

    fun setPin(pin: String, enabled: Boolean) {
        viewModelScope.launch {
            preferenceManager.setPin(pin, enabled)
            if (!enabled) {
                isAppLocked.value = false
            }
        }
    }

    suspend fun unlockWithPin(pin: String): Boolean {
        val storedPin = preferenceManager.pinCodeFlow.first()
        return if (storedPin == pin) {
            isAppLocked.value = false
            true
        } else {
            false
        }
    }
}
