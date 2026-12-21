package com.example.ui.screens.home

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.PersonEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.DashboardSummary
import com.example.data.model.PersonBalance
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MainBalanceCard
import com.example.ui.components.SecondaryStatCard
import com.example.ui.components.TransactionItemRow
import com.example.ui.theme.AppStrings
import com.example.ui.theme.PayableRed
import com.example.ui.theme.ReceivableGreen
import com.example.ui.theme.SecondaryTeal
import com.example.util.CurrencyUtils
import com.example.util.DateUtils

@Composable
fun HomeScreen(
    isHindi: Boolean,
    summary: DashboardSummary,
    recentTransactions: List<TransactionEntity>,
    personBalances: List<PersonBalance>,
    personMap: Map<Long, PersonEntity>,
    onOpenAddTransaction: (TransactionType?) -> Unit,
    onOpenAddPerson: () -> Unit,
    onOpenDailyClosing: () -> Unit,
    onOpenDigitalBahi: () -> Unit,
    onPersonClick: (Long) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onViewAllPeople: () -> Unit,
    onViewAllTransactions: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))

            // 1 & 2: Major Highlight Cards: मुझे लेने हैं (GREEN) & मुझे देने हैं (RED)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MainBalanceCard(
                    title = AppStrings.totalReceivable(isHindi),
                    subtitle = AppStrings.totalReceivableSub(isHindi),
                    amountPaise = summary.totalReceivablePaise,
                    isReceivable = true,
                    onClick = onViewAllPeople,
                    modifier = Modifier.weight(1f)
                )

                MainBalanceCard(
                    title = AppStrings.totalPayable(isHindi),
                    subtitle = AppStrings.totalPayableSub(isHindi),
                    amountPaise = summary.totalPayablePaise,
                    isReceivable = false,
                    onClick = onViewAllPeople,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3 & 4: Total Given & Total Borrowed
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryStatCard(
                    title = AppStrings.totalGiven(isHindi),
                    amountPaise = summary.totalGivenPaise,
                    icon = Icons.Outlined.AccountBalanceWallet,
                    modifier = Modifier.weight(1f)
                )
                SecondaryStatCard(
                    title = AppStrings.totalBorrowed(isHindi),
                    amountPaise = summary.totalBorrowedPaise,
                    icon = Icons.Outlined.AccountBalance,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Two Large Primary Action Buttons: + पैसा दिया and + पैसा लिया
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onOpenAddTransaction(TransactionType.GIVEN) },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("action_give_money_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ReceivableGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "+ ${AppStrings.actionGiveMoney(isHindi)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Button(
                    onClick = { onOpenAddTransaction(TransactionType.BORROWED) },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("action_take_money_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = PayableRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "+ ${AppStrings.actionTakeMoney(isHindi)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        // Additional Quick Actions
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (isHindi) "त्वरित सुविधाएं (Quick Actions)" else "Quick Actions",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        HomeQuickIcon(
                            title = AppStrings.actionReceivedBack(isHindi),
                            icon = Icons.Default.ArrowDownward,
                            color = ReceivableGreen,
                            onClick = { onOpenAddTransaction(TransactionType.RECEIVED_BACK) }
                        )
                        HomeQuickIcon(
                            title = AppStrings.actionRepaid(isHindi),
                            icon = Icons.Default.ArrowUpward,
                            color = PayableRed,
                            onClick = { onOpenAddTransaction(TransactionType.REPAID) }
                        )
                        HomeQuickIcon(
                            title = AppStrings.actionAddPerson(isHindi),
                            icon = Icons.Default.PersonAdd,
                            color = MaterialTheme.colorScheme.primary,
                            onClick = onOpenAddPerson
                        )
                        HomeQuickIcon(
                            title = AppStrings.actionCloseDay(isHindi),
                            icon = Icons.Default.LockClock,
                            color = Color(0xFFD97706),
                            onClick = onOpenDailyClosing
                        )
                        HomeQuickIcon(
                            title = AppStrings.actionDigitalBahi(isHindi),
                            icon = Icons.Default.Book,
                            color = SecondaryTeal,
                            onClick = onOpenDigitalBahi
                        )
                    }
                }
            }
        }

        // Today's Activity & This Month's Activity Breakdown
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.todayActivity(isHindi),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${summary.todayTransactionCount} ${if (isHindi) "लेन-देन" else "txs"}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isHindi) "आज उधार दिया" else "Given Today",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = CurrencyUtils.formatPaiseToRupees(summary.todayGivenPaise),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Column {
                            Text(
                                text = if (isHindi) "आज वापस मिला" else "Received Today",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = CurrencyUtils.formatPaiseToRupees(summary.todayReceivedPaise),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = ReceivableGreen)
                            )
                        }
                        Column {
                            Text(
                                text = if (isHindi) "आज वापस दिया" else "Repaid Today",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = CurrencyUtils.formatPaiseToRupees(summary.todayRepaidPaise),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = PayableRed)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${if (isHindi) "इस महीने का उधार दिया:" else "This month given:"} ${CurrencyUtils.formatPaiseToRupees(summary.thisMonthGivenPaise)}",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = "${if (isHindi) "वापस मिला:" else "received:"} ${CurrencyUtils.formatPaiseToRupees(summary.thisMonthReceivedPaise)}",
                            style = MaterialTheme.typography.labelSmall.copy(color = ReceivableGreen)
                        )
                    }
                }
            }
        }

        // Highest Outstanding Accounts
        val outstandingAccounts = personBalances.filter { it.netReceivablePaise > 0L || it.netPayablePaise > 0L }
            .sortedByDescending { it.netReceivablePaise + it.netPayablePaise }
            .take(4)

        if (outstandingAccounts.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.pendingAccounts(isHindi),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    TextButton(onClick = onViewAllPeople) {
                        Text(AppStrings.viewAll(isHindi))
                    }
                }
            }

            items(outstandingAccounts) { balance ->
                val person = personMap[balance.personId]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onPersonClick(balance.personId) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = balance.personName.take(1).uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = balance.personName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = if (balance.phone.isNotEmpty()) balance.phone else (if (isHindi) "कोई फोन नहीं" else "No phone"),
                                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            if (balance.netReceivablePaise > 0L) {
                                Text(
                                    text = CurrencyUtils.formatPaiseToRupees(balance.netReceivablePaise),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ReceivableGreen
                                    )
                                )
                                Text(
                                    text = if (isHindi) "लेने हैं" else "To Receive",
                                    style = MaterialTheme.typography.labelSmall.copy(color = ReceivableGreen)
                                )
                            } else if (balance.netPayablePaise > 0L) {
                                Text(
                                    text = CurrencyUtils.formatPaiseToRupees(balance.netPayablePaise),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PayableRed
                                    )
                                )
                                Text(
                                    text = if (isHindi) "देने हैं" else "To Pay",
                                    style = MaterialTheme.typography.labelSmall.copy(color = PayableRed)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Transactions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.recentTransactions(isHindi),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                TextButton(onClick = onViewAllTransactions) {
                    Text(AppStrings.viewAll(isHindi))
                }
            }
        }

        if (recentTransactions.isEmpty()) {
            item {
                EmptyStateView(
                    title = if (isHindi) "अभी कोई लेन-देन नहीं है" else "No transactions yet",
                    subtitle = if (isHindi) "शुरू करने के लिए ऊपर '+ पैसा दिया' या '+ पैसा लिया' पर टैप करें।" else "Tap '+ Gave Money' or '+ Took Money' above to record your first entry."
                )
            }
        } else {
            items(recentTransactions.take(8)) { tx ->
                val person = personMap[tx.personId]
                val personName = person?.name ?: (if (isHindi) "अज्ञात खाता" else "Unknown")
                TransactionItemRow(
                    tx = tx,
                    personName = personName,
                    isHindi = isHindi,
                    onClick = { onTransactionClick(tx) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun HomeQuickIcon(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

