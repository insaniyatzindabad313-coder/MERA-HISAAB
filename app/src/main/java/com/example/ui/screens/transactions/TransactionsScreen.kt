package com.example.ui.screens.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.PersonEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.ui.components.EmptyStateView
import com.example.ui.components.TransactionItemRow
import com.example.ui.theme.AppStrings
import com.example.util.DateUtils

enum class TxFilter {
    ALL,
    GIVEN,
    RECEIVED,
    BORROWED,
    REPAID,
    CANCELLED
}

@Composable
fun TransactionsScreen(
    isHindi: Boolean,
    transactions: List<TransactionEntity>,
    personMap: Map<Long, PersonEntity>,
    onTransactionClick: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(TxFilter.ALL) }

    val filteredList = transactions.filter { tx ->
        val person = personMap[tx.personId]
        val matchesSearch = if (searchQuery.isBlank()) true else {
            val name = person?.name.orEmpty()
            val desc = tx.description
            val amountStr = (tx.amountPaise / 100).toString()
            val ref = tx.referenceNumber
            name.contains(searchQuery, ignoreCase = true) ||
                    desc.contains(searchQuery, ignoreCase = true) ||
                    amountStr.contains(searchQuery) ||
                    ref.contains(searchQuery, ignoreCase = true)
        }

        val matchesFilter = when (activeFilter) {
            TxFilter.ALL -> true
            TxFilter.GIVEN -> tx.type == TransactionType.GIVEN.code && tx.status == TransactionStatus.ACTIVE.name
            TxFilter.RECEIVED -> tx.type == TransactionType.RECEIVED_BACK.code && tx.status == TransactionStatus.ACTIVE.name
            TxFilter.BORROWED -> tx.type == TransactionType.BORROWED.code && tx.status == TransactionStatus.ACTIVE.name
            TxFilter.REPAID -> tx.type == TransactionType.REPAID.code && tx.status == TransactionStatus.ACTIVE.name
            TxFilter.CANCELLED -> tx.status == TransactionStatus.CANCELLED.name
        }

        matchesSearch && matchesFilter
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(if (isHindi) "विवरण, व्यक्ति या राशि से खोजें..." else "Search transactions...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tx_search_input"),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = activeFilter == TxFilter.ALL,
                onClick = { activeFilter = TxFilter.ALL },
                label = { Text(if (isHindi) "सभी" else "All") }
            )
            FilterChip(
                selected = activeFilter == TxFilter.GIVEN,
                onClick = { activeFilter = TxFilter.GIVEN },
                label = { Text(if (isHindi) "दिया" else "Given") }
            )
            FilterChip(
                selected = activeFilter == TxFilter.RECEIVED,
                onClick = { activeFilter = TxFilter.RECEIVED },
                label = { Text(if (isHindi) "मिला" else "Received") }
            )
            FilterChip(
                selected = activeFilter == TxFilter.BORROWED,
                onClick = { activeFilter = TxFilter.BORROWED },
                label = { Text(if (isHindi) "लिया" else "Borrowed") }
            )
            FilterChip(
                selected = activeFilter == TxFilter.CANCELLED,
                onClick = { activeFilter = TxFilter.CANCELLED },
                label = { Text(if (isHindi) "रद्द" else "Cancelled") }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredList.isEmpty()) {
            EmptyStateView(
                title = if (isHindi) "कोई लेन-देन नहीं मिला" else "No transactions found",
                subtitle = if (isHindi) "अपने फिल्टर या खोज को बदलें।" else "Try changing your search or filter."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredList, key = { it.id }) { tx ->
                    val person = personMap[tx.personId]
                    val personName = person?.name ?: (if (isHindi) "अज्ञात खाता" else "Unknown")
                    TransactionItemRow(
                        tx = tx,
                        personName = personName,
                        isHindi = isHindi,
                        onClick = { onTransactionClick(tx) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
