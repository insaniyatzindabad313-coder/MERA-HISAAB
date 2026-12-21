package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.ui.theme.AppStrings
import com.example.ui.theme.PayableRed
import com.example.ui.theme.ReceivableGreen
import com.example.util.CurrencyUtils
import com.example.util.DateUtils

@Composable
fun TransactionDetailDialog(
    isHindi: Boolean,
    tx: TransactionEntity,
    personName: String,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit,
    onReverseClick: () -> Unit,
    onShareReceipt: () -> Unit
) {
    val isCancelled = tx.status == TransactionStatus.CANCELLED.name
    val typeTitle = when (tx.type) {
        TransactionType.GIVEN.code -> if (isHindi) "उधार दिया (पैसा दिया)" else "Money Given"
        TransactionType.RECEIVED_BACK.code -> if (isHindi) "वापस मिला (वसूल हुआ)" else "Money Received Back"
        TransactionType.BORROWED.code -> if (isHindi) "उधार लिया (पैसा लिया)" else "Money Borrowed"
        TransactionType.REPAID.code -> if (isHindi) "वापस दिया (चुकता किया)" else "Money Repaid"
        else -> tx.type
    }

    val amountColor = when {
        isCancelled -> Color.Gray
        tx.type == TransactionType.GIVEN.code || tx.type == TransactionType.RECEIVED_BACK.code -> ReceivableGreen
        else -> PayableRed
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "लेन-देन विवरण" else "Transaction Details",
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Big Amount & Type
                Surface(
                    color = amountColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = typeTitle,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = amountColor
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = CurrencyUtils.formatPaiseToRupees(tx.amountPaise),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = amountColor
                            )
                        )
                        if (isCancelled) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = PayableRed.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "यह प्रविष्टि रद्द / रिवर्स की जा चुकी है" else "CANCELLED / REVERSED",
                                    color = PayableRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                DetailItemRow(if (isHindi) "खातेदार" else "Person", personName)
                DetailItemRow(if (isHindi) "तारीख व समय" else "Date & Time", DateUtils.formatFullDateTime(tx.transactionDate))
                DetailItemRow(if (isHindi) "भुगतान का माध्यम" else "Payment Method", tx.paymentMethod)
                if (tx.referenceNumber.isNotEmpty()) {
                    DetailItemRow(if (isHindi) "रेफरेंस नंबर" else "Reference No.", tx.referenceNumber)
                }
                if (tx.description.isNotEmpty()) {
                    DetailItemRow(if (isHindi) "विवरण / नोट" else "Notes", tx.description)
                }
                DetailItemRow(if (isHindi) "Transaction ID" else "Tx ID", tx.id.take(16) + "...")

                if (isCancelled && tx.cancellationReason != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = "${if (isHindi) "रद्द करने का कारण: " else "Cancellation Reason: "}${tx.cancellationReason}",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onErrorContainer)
                            )
                            if (tx.cancelledAt != null) {
                                Text(
                                    text = "${if (isHindi) "रद्द दिनांक: " else "Cancelled at: "}${DateUtils.formatFullDateTime(tx.cancelledAt)}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onErrorContainer)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = onShareReceipt,
                    modifier = Modifier.testTag("share_receipt_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isHindi) "शेयर" else "Share")
                }

                if (!isCancelled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onEditClick,
                            modifier = Modifier.testTag("detail_edit_button")
                        ) {
                            Text(AppStrings.edit(isHindi))
                        }
                        Button(
                            onClick = onReverseClick,
                            colors = ButtonDefaults.buttonColors(containerColor = PayableRed),
                            modifier = Modifier.testTag("detail_reverse_button")
                        ) {
                            Text(if (isHindi) "रिवर्स" else "Reverse")
                        }
                    }
                }
            }
        },
        dismissButton = {}
    )
}

@Composable
fun DetailItemRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}
