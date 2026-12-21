package com.example.ui.screens.people

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.PersonEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.LedgerEntry
import com.example.data.model.PersonBalance
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.domain.accounting.AccountingEngine
import com.example.ui.components.EmptyStateView
import com.example.ui.components.TransactionItemRow
import com.example.ui.theme.AppStrings
import com.example.ui.theme.PayableRed
import com.example.ui.theme.ReceivableGreen
import com.example.ui.theme.SecondaryTeal
import com.example.util.CurrencyUtils
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonDetailScreen(
    isHindi: Boolean,
    person: PersonEntity,
    balance: PersonBalance,
    transactions: List<TransactionEntity>,
    onBack: () -> Unit,
    onOpenAddTransaction: (TransactionType) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onSendSms: () -> Unit,
    onSendWhatsApp: () -> Unit,
    onShareStatement: () -> Unit,
    onGeneratePdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val ledgerEntries = AccountingEngine.reconstructLedger(person, transactions)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = person.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (person.phone.isNotEmpty()) {
                            Text(
                                text = person.phone,
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onGeneratePdf, modifier = Modifier.testTag("person_pdf_button")) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF")
                    }
                    IconButton(onClick = onShareStatement, modifier = Modifier.testTag("person_share_button")) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))

                // Net Balance Banner Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (balance.netReceivablePaise > 0L) Color(0xFFF0FDF4)
                        else if (balance.netPayablePaise > 0L) Color(0xFFFEF2F2)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (balance.netReceivablePaise > 0L) (if (isHindi) "मुझे कुल लेने हैं" else "Net Receivable")
                            else if (balance.netPayablePaise > 0L) (if (isHindi) "मुझे कुल देने हैं" else "Net Payable")
                            else (if (isHindi) "हिसाब चुकता (बराबर)" else "Account Settled"),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF475569)
                            )
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val displayAmount = if (balance.netReceivablePaise > 0L) balance.netReceivablePaise
                        else if (balance.netPayablePaise > 0L) balance.netPayablePaise
                        else 0L

                        Text(
                            text = CurrencyUtils.formatPaiseToRupees(displayAmount),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = if (balance.netReceivablePaise > 0L) ReceivableGreen
                                else if (balance.netPayablePaise > 0L) PayableRed
                                else MaterialTheme.colorScheme.onSurface
                            )
                        )

                        if (balance.hasAdvanceCredit) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = Color(0xFFFEF3C7),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "${if (isHindi) "अग्रिम जमा (Advance Credit):" else "Advance Credit:"} ${CurrencyUtils.formatPaiseToRupees(balance.advanceCreditPaise)}",
                                    color = Color(0xFF92400E),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Four-way breakdown grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (isHindi) "दिया गया" else "Given", style = MaterialTheme.typography.labelSmall)
                                Text(CurrencyUtils.formatPaiseToRupees(balance.totalGivenPaise), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (isHindi) "वापस मिला" else "Rec. Back", style = MaterialTheme.typography.labelSmall)
                                Text(CurrencyUtils.formatPaiseToRupees(balance.totalReceivedBackPaise), fontWeight = FontWeight.Bold, color = ReceivableGreen, style = MaterialTheme.typography.bodySmall)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (isHindi) "लिया गया" else "Borrowed", style = MaterialTheme.typography.labelSmall)
                                Text(CurrencyUtils.formatPaiseToRupees(balance.totalBorrowedPaise), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (isHindi) "वापस दिया" else "Repaid", style = MaterialTheme.typography.labelSmall)
                                Text(CurrencyUtils.formatPaiseToRupees(balance.totalRepaidPaise), fontWeight = FontWeight.Bold, color = PayableRed, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // Communication Buttons: SMS, WhatsApp, Share, PDF
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSendWhatsApp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("whatsapp_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isHindi) "WhatsApp" else "WhatsApp", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onSendSms,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sms_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isHindi) "SMS तकादा" else "SMS", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onGeneratePdf,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("download_pdf_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isHindi) "PDF खाता" else "PDF", fontSize = 12.sp)
                    }
                }
            }

            // Four Transaction Entry Buttons for this person
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onOpenAddTransaction(TransactionType.GIVEN) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("person_give_money_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ReceivableGreen),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("+ ${AppStrings.actionGiveMoney(isHindi)}")
                        }
                        Button(
                            onClick = { onOpenAddTransaction(TransactionType.BORROWED) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("person_borrow_money_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = PayableRed),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("+ ${AppStrings.actionTakeMoney(isHindi)}")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenAddTransaction(TransactionType.RECEIVED_BACK) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("person_received_back_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(AppStrings.actionReceivedBack(isHindi))
                        }
                        OutlinedButton(
                            onClick = { onOpenAddTransaction(TransactionType.REPAID) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("person_repaid_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(AppStrings.actionRepaid(isHindi))
                        }
                    }
                }
            }

            // Ledger Section Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "डिजिटल बही-खाता (Ledger History)" else "Digital Ledger History",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${transactions.size} ${if (isHindi) "प्रविष्टियां" else "entries"}",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }

            if (transactions.isEmpty()) {
                item {
                    EmptyStateView(
                        title = if (isHindi) "इस खाते में कोई लेन-देन नहीं है" else "No transactions for this person",
                        subtitle = if (isHindi) "पहला लेन-देन दर्ज करने के लिए ऊपर दिए गए बटनों का उपयोग करें।" else "Use buttons above to record your first entry."
                    )
                }
            } else {
                items(transactions) { tx ->
                    TransactionItemRow(
                        tx = tx,
                        personName = person.name,
                        isHindi = isHindi,
                        onClick = { onTransactionClick(tx) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
