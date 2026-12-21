package com.example.ui.screens.reports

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
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.model.DashboardSummary
import com.example.data.model.PersonBalance
import com.example.ui.theme.PayableRed
import com.example.ui.theme.ReceivableGreen
import com.example.ui.theme.SecondaryTeal
import com.example.util.CurrencyUtils

@Composable
fun ReportsScreen(
    isHindi: Boolean,
    summary: DashboardSummary,
    personBalances: List<PersonBalance>,
    onExportAllPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))

            // PDF Export Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "वित्तीय रिपोर्ट और सारांश" else "Financial Reports & Analytics",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (isHindi) "संपूर्ण बही-खाता PDF में डाउनलोड करें" else "Export entire bahi-khata to PDF",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                    Button(
                        onClick = onExportAllPdf,
                        modifier = Modifier.testTag("export_report_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHindi) "PDF" else "PDF")
                    }
                }
            }
        }

        // Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "समग्र वित्तीय स्थिति (Total Position)" else "Overall Financial Position",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    ReportMetricRow(
                        title = if (isHindi) "कुल लेना बाकी (Receivable)" else "Total Receivable",
                        amount = summary.totalReceivablePaise,
                        color = ReceivableGreen
                    )
                    ReportMetricRow(
                        title = if (isHindi) "कुल देना बाकी (Payable)" else "Total Payable",
                        amount = summary.totalPayablePaise,
                        color = PayableRed
                    )
                    ReportMetricRow(
                        title = if (isHindi) "कुल उधार दिया (Total Given)" else "Total Given",
                        amount = summary.totalGivenPaise,
                        color = MaterialTheme.colorScheme.primary
                    )
                    ReportMetricRow(
                        title = if (isHindi) "कुल उधार लिया (Total Borrowed)" else "Total Borrowed",
                        amount = summary.totalBorrowedPaise,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // Visual Comparison Bars: Given vs Received
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "उधार दिया बनाम वापस मिला" else "Money Given vs Received Back",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val totalFlow = (summary.totalGivenPaise + summary.todayReceivedPaise).coerceAtLeast(1L)
                    val givenRatio = (summary.totalGivenPaise.toFloat() / totalFlow).coerceIn(0f, 1f)

                    LinearProgressIndicator(
                        progress = { givenRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = ReceivableGreen,
                        trackColor = Color(0xFFE2E8F0)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${if (isHindi) "दिया गया: " else "Given: "}${CurrencyUtils.formatPaiseToRupees(summary.totalGivenPaise)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${if (isHindi) "बकाया: " else "Pending: "}${CurrencyUtils.formatPaiseToRupees(summary.totalReceivablePaise)}",
                            style = MaterialTheme.typography.labelSmall.copy(color = ReceivableGreen, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Person-Wise Outstanding Breakdown
        item {
            Text(
                text = if (isHindi) "खातेदार अनुसार बकाया रिपोर्ट" else "Person-Wise Outstanding Report",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        val nonZeroBalances = personBalances.filter { it.netReceivablePaise > 0L || it.netPayablePaise > 0L }
            .sortedByDescending { it.netReceivablePaise + it.netPayablePaise }

        items(nonZeroBalances) { balance ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = balance.personName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (balance.phone.isNotEmpty()) balance.phone else "",
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }

                    if (balance.netReceivablePaise > 0L) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = CurrencyUtils.formatPaiseToRupees(balance.netReceivablePaise),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ReceivableGreen
                                )
                            )
                            Text(
                                text = if (isHindi) "लेने हैं (Receivable)" else "Receivable",
                                style = MaterialTheme.typography.labelSmall.copy(color = ReceivableGreen)
                            )
                        }
                    } else if (balance.netPayablePaise > 0L) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = CurrencyUtils.formatPaiseToRupees(balance.netPayablePaise),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = PayableRed
                                )
                            )
                            Text(
                                text = if (isHindi) "देने हैं (Payable)" else "Payable",
                                style = MaterialTheme.typography.labelSmall.copy(color = PayableRed)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ReportMetricRow(title: String, amount: Long, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = CurrencyUtils.formatPaiseToRupees(amount),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = color
            )
        )
    }
}
