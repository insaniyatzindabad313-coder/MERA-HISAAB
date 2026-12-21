package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.PersonEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.PersonBalance
import com.example.data.model.TransactionType
import com.example.ui.components.AddPersonDialog
import com.example.ui.components.AddTransactionDialog
import com.example.ui.components.AppTopHeader
import com.example.ui.components.DailyClosingDialog
import com.example.ui.components.EditTransactionDialog
import com.example.ui.components.PinLockScreen
import com.example.ui.components.ReverseTransactionDialog
import com.example.ui.components.ShareMessageDialog
import com.example.ui.components.TransactionDetailDialog
import com.example.ui.screens.bahi.DigitalBahiScreen
import com.example.ui.screens.closing.DailyClosingScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.people.PeopleScreen
import com.example.ui.screens.people.PersonDetailScreen
import com.example.ui.screens.reports.ReportsScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.transactions.TransactionsScreen
import com.example.ui.theme.AppStrings
import com.example.ui.theme.MeraHisaabTheme
import com.example.ui.viewmodel.HisaabViewModel
import com.example.ui.viewmodel.NavigationTab
import com.example.util.PdfGenerator
import com.example.util.ShareUtils
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: HisaabViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isHindi by viewModel.isHindi.collectAsStateWithLifecycle()
            val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
            val isAppLocked by viewModel.isAppLocked.collectAsStateWithLifecycle()

            val isDark = when (currentTheme) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }

            MeraHisaabTheme(darkTheme = isDark) {
                val coroutineScope = rememberCoroutineScope()
                if (isAppLocked) {
                    PinLockScreen(
                        isHindi = isHindi,
                        onUnlock = { pin ->
                            coroutineScope.launch {
                                val success = viewModel.unlockWithPin(pin)
                                if (!success) {
                                    Toast.makeText(
                                        this@MainActivity,
                                        if (isHindi) "गलत पिन! पुनः प्रयास करें" else "Incorrect PIN! Try again",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    )
                } else {
                    MeraHisaabApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MeraHisaabApp(viewModel: HisaabViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val isHindi by viewModel.isHindi.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
    val isPinEnabled by viewModel.isPinEnabled.collectAsStateWithLifecycle()
    val selectedPersonId by viewModel.selectedPersonId.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val allPersons by viewModel.allPersons.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val personBalances by viewModel.personBalances.collectAsStateWithLifecycle()
    val filteredPersonBalances by viewModel.filteredPersonBalances.collectAsStateWithLifecycle()
    val dashboardSummary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val recentTransactions by viewModel.recentTransactions.collectAsStateWithLifecycle()
    val personMap by viewModel.personMap.collectAsStateWithLifecycle()
    val allAuditLogs by viewModel.allAuditLogs.collectAsStateWithLifecycle()
    val dailyClosings by viewModel.dailyClosings.collectAsStateWithLifecycle()

    // Dialog States
    var showAddTxDialog by remember { mutableStateOf(false) }
    var addTxPreSelectedType by remember { mutableStateOf<TransactionType?>(null) }
    var addTxPreSelectedPersonId by remember { mutableStateOf<Long?>(null) }

    var showAddPersonDialog by remember { mutableStateOf(false) }
    var showDailyClosingDialog by remember { mutableStateOf(false) }
    var showDigitalBahiScreen by remember { mutableStateOf(false) }

    var inspectingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var reversingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    var shareMessageData by remember {
        mutableStateOf<Triple<String, String, Boolean>?>(null) // Triple(message, phone, isWhatsApp)
    }

    // Selected person
    val activePerson = allPersons.find { it.id == selectedPersonId }
    val activePersonBalance = personBalances.find { it.personId == selectedPersonId }
        ?: PersonBalance(
            personId = selectedPersonId ?: 0L,
            personName = activePerson?.name.orEmpty(),
            phone = activePerson?.phone.orEmpty()
        )
    val activePersonTransactions = allTransactions.filter { it.personId == selectedPersonId }

    Scaffold(
        topBar = {
            if (selectedPersonId == null && !showDigitalBahiScreen) {
                AppTopHeader(
                    isHindi = isHindi,
                    onLanguageToggle = { viewModel.setLanguage(!isHindi) },
                    onNotificationClick = {
                        Toast.makeText(
                            context,
                            if (isHindi) "सभी रिमाइंडर और अलर्ट अद्यतित हैं" else "Reminders are up to date",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    notificationCount = dashboardSummary.overduePeopleCount
                )
            }
        },
        bottomBar = {
            if (selectedPersonId == null && !showDigitalBahiScreen) {
                NavigationBar(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationBarItem(
                        selected = currentTab == NavigationTab.HOME,
                        onClick = { viewModel.navigateTo(NavigationTab.HOME) },
                        icon = {
                            Icon(
                                if (currentTab == NavigationTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = AppStrings.navHome(isHindi)
                            )
                        },
                        label = { Text(AppStrings.navHome(isHindi)) },
                        modifier = Modifier.testTag("nav_home")
                    )
                    NavigationBarItem(
                        selected = currentTab == NavigationTab.PEOPLE,
                        onClick = { viewModel.navigateTo(NavigationTab.PEOPLE) },
                        icon = {
                            Icon(
                                if (currentTab == NavigationTab.PEOPLE) Icons.Filled.People else Icons.Outlined.People,
                                contentDescription = AppStrings.navPeople(isHindi)
                            )
                        },
                        label = { Text(AppStrings.navPeople(isHindi)) },
                        modifier = Modifier.testTag("nav_people")
                    )
                    NavigationBarItem(
                        selected = currentTab == NavigationTab.TRANSACTIONS,
                        onClick = { viewModel.navigateTo(NavigationTab.TRANSACTIONS) },
                        icon = {
                            Icon(
                                if (currentTab == NavigationTab.TRANSACTIONS) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong,
                                contentDescription = AppStrings.navTransactions(isHindi)
                            )
                        },
                        label = { Text(AppStrings.navTransactions(isHindi)) },
                        modifier = Modifier.testTag("nav_transactions")
                    )
                    NavigationBarItem(
                        selected = currentTab == NavigationTab.REPORTS,
                        onClick = { viewModel.navigateTo(NavigationTab.REPORTS) },
                        icon = {
                            Icon(
                                if (currentTab == NavigationTab.REPORTS) Icons.Filled.Book else Icons.Outlined.Book,
                                contentDescription = AppStrings.navReports(isHindi)
                            )
                        },
                        label = { Text(AppStrings.navReports(isHindi)) },
                        modifier = Modifier.testTag("nav_reports")
                    )
                    NavigationBarItem(
                        selected = currentTab == NavigationTab.SETTINGS,
                        onClick = { viewModel.navigateTo(NavigationTab.SETTINGS) },
                        icon = {
                            Icon(
                                if (currentTab == NavigationTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = AppStrings.navSettings(isHindi)
                            )
                        },
                        label = { Text(AppStrings.navSettings(isHindi)) },
                        modifier = Modifier.testTag("nav_settings")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                selectedPersonId != null && activePerson != null -> {
                    PersonDetailScreen(
                        isHindi = isHindi,
                        person = activePerson,
                        balance = activePersonBalance,
                        transactions = activePersonTransactions,
                        onBack = { viewModel.selectPerson(null) },
                        onOpenAddTransaction = { type ->
                            addTxPreSelectedType = type
                            addTxPreSelectedPersonId = activePerson.id
                            showAddTxDialog = true
                        },
                        onTransactionClick = { tx -> inspectingTransaction = tx },
                        onSendSms = {
                            val msg = ShareUtils.generateReminderMessage(
                                personName = activePerson.name,
                                amountPaise = activePersonBalance.netReceivablePaise,
                                isReceivable = true,
                                isHindi = isHindi
                            )
                            shareMessageData = Triple(msg, activePerson.phone, false)
                        },
                        onSendWhatsApp = {
                            val msg = ShareUtils.generateReminderMessage(
                                personName = activePerson.name,
                                amountPaise = activePersonBalance.netReceivablePaise,
                                isReceivable = true,
                                isHindi = isHindi
                            )
                            shareMessageData = Triple(msg, activePerson.phone, true)
                        },
                        onShareStatement = {
                            val file = PdfGenerator.generatePersonStatementPdf(
                                context = context,
                                person = activePerson,
                                balance = activePersonBalance,
                                transactions = activePersonTransactions,
                                isHindi = isHindi
                            )
                            ShareUtils.sharePdf(context, file, "Share ${activePerson.name} Statement")
                        },
                        onGeneratePdf = {
                            val file = PdfGenerator.generatePersonStatementPdf(
                                context = context,
                                person = activePerson,
                                balance = activePersonBalance,
                                transactions = activePersonTransactions,
                                isHindi = isHindi
                            )
                            ShareUtils.sharePdf(context, file, "${activePerson.name} Statement")
                        }
                    )
                }

                showDigitalBahiScreen -> {
                    DigitalBahiScreen(
                        isHindi = isHindi,
                        auditLogs = allAuditLogs,
                        allPersons = allPersons,
                        allTransactions = allTransactions
                    )
                }

                currentTab == NavigationTab.HOME -> {
                    HomeScreen(
                        isHindi = isHindi,
                        summary = dashboardSummary,
                        recentTransactions = recentTransactions,
                        personBalances = personBalances,
                        personMap = personMap,
                        onOpenAddTransaction = { type ->
                            addTxPreSelectedType = type
                            addTxPreSelectedPersonId = null
                            showAddTxDialog = true
                        },
                        onOpenAddPerson = { showAddPersonDialog = true },
                        onOpenDailyClosing = { showDailyClosingDialog = true },
                        onOpenDigitalBahi = { showDigitalBahiScreen = true },
                        onPersonClick = { personId -> viewModel.selectPerson(personId) },
                        onTransactionClick = { tx -> inspectingTransaction = tx },
                        onViewAllPeople = { viewModel.navigateTo(NavigationTab.PEOPLE) },
                        onViewAllTransactions = { viewModel.navigateTo(NavigationTab.TRANSACTIONS) }
                    )
                }

                currentTab == NavigationTab.PEOPLE -> {
                    PeopleScreen(
                        isHindi = isHindi,
                        personBalances = filteredPersonBalances,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { viewModel.searchQuery.value = it },
                        onPersonClick = { personId -> viewModel.selectPerson(personId) },
                        onAddNewPersonClick = { showAddPersonDialog = true }
                    )
                }

                currentTab == NavigationTab.TRANSACTIONS -> {
                    TransactionsScreen(
                        isHindi = isHindi,
                        transactions = allTransactions,
                        personMap = personMap,
                        onTransactionClick = { tx -> inspectingTransaction = tx }
                    )
                }

                currentTab == NavigationTab.REPORTS -> {
                    ReportsScreen(
                        isHindi = isHindi,
                        summary = dashboardSummary,
                        personBalances = personBalances,
                        onExportAllPdf = {
                            val file = PdfGenerator.generateOverallReportPdf(
                                context = context,
                                summary = dashboardSummary,
                                personBalances = personBalances,
                                isHindi = isHindi
                            )
                            ShareUtils.sharePdf(context, file, "Overall Bahi Report")
                        }
                    )
                }

                currentTab == NavigationTab.SETTINGS -> {
                    SettingsScreen(
                        isHindi = isHindi,
                        currentTheme = currentTheme,
                        isPinEnabled = isPinEnabled,
                        onLanguageChange = { viewModel.setLanguage(it) },
                        onThemeChange = { viewModel.setTheme(it) },
                        onSetPin = { pin, enabled -> viewModel.setPin(pin, enabled) }
                    )
                }
            }
        }
    }

    // --- DIALOGS ---

    if (showAddTxDialog) {
        AddTransactionDialog(
            isHindi = isHindi,
            persons = allPersons,
            preSelectedPersonId = addTxPreSelectedPersonId,
            preSelectedType = addTxPreSelectedType,
            onDismiss = { showAddTxDialog = false },
            onAddNewPersonClick = {
                showAddTxDialog = false
                showAddPersonDialog = true
            },
            onSave = { personId, type, amountPaise, paymentMethod, desc, ref ->
                viewModel.addTransaction(
                    personId = personId,
                    type = type,
                    amountPaise = amountPaise,
                    paymentMethod = paymentMethod,
                    description = desc,
                    referenceNumber = ref
                ) {
                    showAddTxDialog = false
                    Toast.makeText(
                        context,
                        if (isHindi) "लेन-देन सुरक्षित रूप से दर्ज किया गया!" else "Transaction recorded successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    if (showAddPersonDialog) {
        AddPersonDialog(
            isHindi = isHindi,
            onDismiss = { showAddPersonDialog = false },
            onSave = { name, phone, address, notes, openingPaise, openingType ->
                viewModel.addPerson(
                    name = name,
                    phone = phone,
                    address = address,
                    notes = notes,
                    openingBalancePaise = openingPaise,
                    openingBalanceType = openingType
                ) {
                    showAddPersonDialog = false
                    Toast.makeText(
                        context,
                        if (isHindi) "खाता सफलतापूर्वक जोड़ा गया!" else "Account created successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    if (showDailyClosingDialog) {
        DailyClosingDialog(
            isHindi = isHindi,
            todayGiven = dashboardSummary.todayGivenPaise,
            todayReceived = dashboardSummary.todayReceivedPaise,
            todayBorrowed = dashboardSummary.todayBorrowedPaise,
            todayRepaid = dashboardSummary.todayRepaidPaise,
            overallReceivable = dashboardSummary.totalReceivablePaise,
            overallPayable = dashboardSummary.totalPayablePaise,
            onDismiss = { showDailyClosingDialog = false },
            onConfirmClose = { notes ->
                viewModel.closeDailyLedger(notes) {
                    showDailyClosingDialog = false
                    Toast.makeText(
                        context,
                        if (isHindi) "आज की बही सफलतापूर्वक बंद कर दी गई!" else "Daily ledger closed successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    inspectingTransaction?.let { tx ->
        val person = personMap[tx.personId]
        val personName = person?.name ?: "ID:${tx.personId}"
        TransactionDetailDialog(
            isHindi = isHindi,
            tx = tx,
            personName = personName,
            onDismiss = { inspectingTransaction = null },
            onEditClick = {
                editingTransaction = tx
                inspectingTransaction = null
            },
            onReverseClick = {
                reversingTransaction = tx
                inspectingTransaction = null
            },
            onShareReceipt = {
                val receiptMsg = ShareUtils.generatePaymentReceivedMessage(
                    personName = personName,
                    receivedPaise = tx.amountPaise,
                    remainingPaise = 0L,
                    isHindi = isHindi
                )
                ShareUtils.shareText(context, receiptMsg, "Share Transaction Receipt")
            }
        )
    }

    editingTransaction?.let { tx ->
        EditTransactionDialog(
            isHindi = isHindi,
            tx = tx,
            onDismiss = { editingTransaction = null },
            onSave = { newAmount, newType, newMethod, newDesc, reason ->
                viewModel.editTransaction(
                    oldTx = tx,
                    newAmountPaise = newAmount,
                    newType = newType,
                    newPaymentMethod = newMethod,
                    newDescription = newDesc,
                    newDate = tx.transactionDate,
                    modificationReason = reason
                ) {
                    editingTransaction = null
                    Toast.makeText(
                        context,
                        if (isHindi) "लेन-देन अपडेट किया गया (ऑडिट इतिहास में सुरक्षित)!" else "Transaction updated & preserved in audit history!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    reversingTransaction?.let { tx ->
        val person = personMap[tx.personId]
        val personName = person?.name ?: "ID:${tx.personId}"
        ReverseTransactionDialog(
            isHindi = isHindi,
            tx = tx,
            personName = personName,
            onDismiss = { reversingTransaction = null },
            onConfirmReverse = { reason ->
                viewModel.reverseTransaction(
                    txId = tx.id,
                    cancellationReason = reason
                ) {
                    reversingTransaction = null
                    Toast.makeText(
                        context,
                        if (isHindi) "लेन-देन रद्द मार्क किया गया और बही सुरक्षित रही!" else "Transaction marked cancelled & audit preserved!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    shareMessageData?.let { (msg, phone, isWhatsApp) ->
        ShareMessageDialog(
            isHindi = isHindi,
            initialMessage = msg,
            phone = phone,
            onDismiss = { shareMessageData = null },
            onSendWhatsApp = { text ->
                ShareUtils.sendWhatsApp(context, phone, text)
                shareMessageData = null
            },
            onSendSms = { text ->
                ShareUtils.sendSms(context, phone, text)
                shareMessageData = null
            }
        )
    }
}
