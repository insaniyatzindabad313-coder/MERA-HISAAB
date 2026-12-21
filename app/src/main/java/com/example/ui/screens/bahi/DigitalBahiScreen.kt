package com.example.ui.screens.bahi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AuditLogEntity
import com.example.data.local.entity.PersonEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.DashboardSummary
import com.example.domain.accounting.AccountingEngine
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MainBalanceCard
import com.example.ui.theme.PayableRed
import com.example.ui.theme.ReceivableGreen
import com.example.util.CurrencyUtils
import com.example.util.DateUtils
import java.util.Calendar

enum class BahiTab {
    AUDIT_TRAIL,
    HISTORICAL_RECONSTRUCTION
}

@Composable
fun DigitalBahiScreen(
    isHindi: Boolean,
    auditLogs: List<AuditLogEntity>,
    allPersons: List<PersonEntity>,
    allTransactions: List<TransactionEntity>,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(BahiTab.AUDIT_TRAIL) }
    var selectedHistoricalDaysAgo by remember { mutableStateOf(0) } // 0=Today, 1=Yesterday, 7=7 days, 30=30 days

    val historicalTimestamp = remember(selectedHistoricalDaysAgo) {
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -selectedHistoricalDaysAgo)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }.timeInMillis
    }

    val historicalSummary: DashboardSummary = remember(historicalTimestamp, allPersons, allTransactions) {
        val filteredTxs = allTransactions.filter { it.transactionDate <= historicalTimestamp }
        AccountingEngine.calculateDashboardSummary(allPersons, filteredTxs, historicalTimestamp)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Bahi Header Banner - Traditional Indian bahi styling (Red/Gold accent)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF7F1D1D)), // Rich Bahi Red
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFEF3C7)), // Gold
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Book,
                        contentDescription = null,
                        tint = Color(0xFF92400E),
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = if (isHindi) "डिजिटल बही-खाता (Permanent Ledger)" else "Digital Bahi-Khata",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFEF3C7)
                        )
                    )
                    Text(
                        text = if (isHindi)
                            "स्थायी प्रविष्टियां • अपरिवर्तनीय ऑडिट ट्रेल • पूर्ण इतिहास"
                        else
                            "Permanent Records • Immutable Audit Trail • Full Traceability",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.85f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Sub Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTab == BahiTab.AUDIT_TRAIL,
                onClick = { selectedTab = BahiTab.AUDIT_TRAIL },
                label = { Text(if (isHindi) "ऑडिट ट्रेल (${auditLogs.size})" else "Audit Trail (${auditLogs.size})") },
                modifier = Modifier.testTag("tab_audit_trail")
            )
            FilterChip(
                selected = selectedTab == BahiTab.HISTORICAL_RECONSTRUCTION,
                onClick = { selectedTab = BahiTab.HISTORICAL_RECONSTRUCTION },
                label = { Text(if (isHindi) "तारीख के अनुसार पुराना हिसाब" else "Historical Reconstruction") },
                modifier = Modifier.testTag("tab_historical")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedTab == BahiTab.AUDIT_TRAIL) {
            if (auditLogs.isEmpty()) {
                EmptyStateView(
                    title = if (isHindi) "अभी कोई ऑडिट रिकॉर्ड नहीं है" else "No audit logs yet",
                    subtitle = if (isHindi) "खाता बनाने या लेन-देन दर्ज करने पर यहाँ स्थाई लॉग दर्ज होंगे।" else "Audit events will appear here when you create persons or record transactions."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(auditLogs, key = { it.id }) { log ->
                        AuditLogItem(log = log, isHindi = isHindi)
                    }
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        } else {
            // Historical Reconstruction View
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = if (isHindi) "किसी भी पुरानी तारीख का सटीक हिसाब देखें:" else "View exact balances as of any past date:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HistoricalDayChip("आज", 0, selectedHistoricalDaysAgo) { selectedHistoricalDaysAgo = it }
                        HistoricalDayChip("कल", 1, selectedHistoricalDaysAgo) { selectedHistoricalDaysAgo = it }
                        HistoricalDayChip("7 दिन पहले", 7, selectedHistoricalDaysAgo) { selectedHistoricalDaysAgo = it }
                        HistoricalDayChip("30 दिन पहले", 30, selectedHistoricalDaysAgo) { selectedHistoricalDaysAgo = it }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${if (isHindi) "तारीख तक की स्थिति:" else "Position as of:"} ${DateUtils.formatFriendlyDate(historicalTimestamp)}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isHindi) "उस तारीख को कुल लेना बाकी:" else "Receivable on that date:")
                                Text(
                                    CurrencyUtils.formatPaiseToRupees(historicalSummary.totalReceivablePaise),
                                    fontWeight = FontWeight.Bold,
                                    color = ReceivableGreen
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isHindi) "उस तारीख को कुल देना बाकी:" else "Payable on that date:")
                                Text(
                                    CurrencyUtils.formatPaiseToRupees(historicalSummary.totalPayablePaise),
                                    fontWeight = FontWeight.Bold,
                                    color = PayableRed
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isHindi) "उस तारीख तक कुल दिया गया:" else "Total given up to date:")
                                Text(
                                    CurrencyUtils.formatPaiseToRupees(historicalSummary.totalGivenPaise),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = if (isHindi)
                            "ℹ️ डिजिटल बही नियम: खाता-बही में कभी भी पिछला डेटा चुपचाप नहीं मिटाया जाता। प्रत्येक बदलाव की स्थायी समय-मुहर (timestamp) सुरक्षित रहती है।"
                        else
                            "ℹ️ Ledger Rule: Historical entries are never silently erased. Every correction has an immutable timestamp.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }
    }
}

@Composable
fun HistoricalDayChip(
    label: String,
    daysAgo: Int,
    currentDaysAgo: Int,
    onSelect: (Int) -> Unit
) {
    FilterChip(
        selected = currentDaysAgo == daysAgo,
        onClick = { onSelect(daysAgo) },
        label = { Text(label, fontSize = 12.sp) }
    )
}

@Composable
fun AuditLogItem(log: AuditLogEntity, isHindi: Boolean) {
    val actionColor = when (log.action) {
        "PERSON_CREATED" -> MaterialTheme.colorScheme.primary
        "TRANSACTION_CREATED" -> ReceivableGreen
        "TRANSACTION_EDITED" -> Color(0xFFD97706) // Gold
        "TRANSACTION_CANCELLED" -> PayableRed
        "DAILY_CLOSED" -> Color(0xFF7C3AED) // Purple
        else -> MaterialTheme.colorScheme.secondary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(actionColor)
                    .padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = log.action,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = actionColor
                        )
                    )
                    Text(
                        text = DateUtils.formatFullDateTime(log.timestamp),
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = log.details,
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface)
                )
            }
        }
    }
}
