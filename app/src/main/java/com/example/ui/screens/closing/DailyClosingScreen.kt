package com.example.ui.screens.closing

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.PictureAsPdf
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.DailyClosingEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.PayableRed
import com.example.ui.theme.ReceivableGreen
import com.example.util.CurrencyUtils
import com.example.util.DateUtils

@Composable
fun DailyClosingScreen(
    isHindi: Boolean,
    dailyClosings: List<DailyClosingEntity>,
    onOpenCloseDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Large Action Button to Close Daily Ledger
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LockClock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isHindi) "आज की बही बंद करें (Daily Closing)" else "Daily Ledger Closing",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isHindi)
                        "दिन की समाप्ति पर खाता बंद करें जिससे आज के सभी लेन-देन और बकाया राशि का स्थायी सारांश सुरक्षित हो जाए।"
                    else
                        "Close ledger at the end of the day to lock today's total activity and outstanding balances.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onPrimaryContainer)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onOpenCloseDialog,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_close_daily_ledger"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        text = if (isHindi) "आज का खाता बंद करें" else "Close Today's Ledger",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isHindi) "पिछली खाता बंदी का इतिहास" else "Past Closing History",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (dailyClosings.isEmpty()) {
            EmptyStateView(
                title = if (isHindi) "अभी कोई दैनिक खाता बंद नहीं हुआ है" else "No daily closings yet",
                subtitle = if (isHindi) "दिन की समाप्ति पर ऊपर दिए गए बटन से खाता बंद करें।" else "Use the button above to close today's ledger."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(dailyClosings, key = { it.id }) { closing ->
                    DailyClosingItem(closing = closing, isHindi = isHindi)
                }
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun DailyClosingItem(closing: DailyClosingEntity, isHindi: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${if (isHindi) "दिनांक: " else "Date: "}${closing.closingDate}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (isHindi) "बही बंद" else "CLOSED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isHindi) "आज उधार दिया:" else "Given Today:", style = MaterialTheme.typography.bodySmall)
                Text(CurrencyUtils.formatPaiseToRupees(closing.totalGivenPaise), fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isHindi) "आज वापस मिला:" else "Received Back Today:", style = MaterialTheme.typography.bodySmall)
                Text(CurrencyUtils.formatPaiseToRupees(closing.totalReceivedPaise), fontWeight = FontWeight.Bold, color = ReceivableGreen)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isHindi) "आज उधार लिया:" else "Borrowed Today:", style = MaterialTheme.typography.bodySmall)
                Text(CurrencyUtils.formatPaiseToRupees(closing.totalBorrowedPaise), fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isHindi) "आज वापस दिया:" else "Repaid Today:", style = MaterialTheme.typography.bodySmall)
                Text(CurrencyUtils.formatPaiseToRupees(closing.totalRepaidPaise), fontWeight = FontWeight.Bold, color = PayableRed)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)))
            Spacer(modifier = Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isHindi) "उस दिन कुल लेना बाकी:" else "Closing Receivable:", style = MaterialTheme.typography.bodySmall)
                Text(CurrencyUtils.formatPaiseToRupees(closing.overallReceivablePaise), fontWeight = FontWeight.Bold, color = ReceivableGreen)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isHindi) "उस दिन कुल देना बाकी:" else "Closing Payable:", style = MaterialTheme.typography.bodySmall)
                Text(CurrencyUtils.formatPaiseToRupees(closing.overallPayablePaise), fontWeight = FontWeight.Bold, color = PayableRed)
            }

            if (closing.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${if (isHindi) "टिप्पणी: " else "Note: "}${closing.notes}",
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
        }
    }
}
