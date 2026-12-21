package com.example.ui.screens.people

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.PersonEntity
import com.example.data.model.PersonBalance
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.AppStrings
import com.example.ui.theme.PayableRed
import com.example.ui.theme.ReceivableGreen
import com.example.util.CurrencyUtils

enum class PeopleFilter {
    ALL,
    RECEIVABLE, // लेने हैं
    PAYABLE     // देने हैं
}

@Composable
fun PeopleScreen(
    isHindi: Boolean,
    personBalances: List<PersonBalance>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onPersonClick: (Long) -> Unit,
    onAddNewPersonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeFilter by remember { mutableStateOf(PeopleFilter.ALL) }

    val filteredList = personBalances.filter {
        when (activeFilter) {
            PeopleFilter.ALL -> true
            PeopleFilter.RECEIVABLE -> it.netReceivablePaise > 0L
            PeopleFilter.PAYABLE -> it.netPayablePaise > 0L
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text(if (isHindi) "नाम या मोबाइल नंबर से खोजें..." else "Search by name or mobile...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("people_search_input"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeFilter == PeopleFilter.ALL,
                    onClick = { activeFilter = PeopleFilter.ALL },
                    label = { Text(if (isHindi) "सभी (${personBalances.size})" else "All (${personBalances.size})") }
                )
                FilterChip(
                    selected = activeFilter == PeopleFilter.RECEIVABLE,
                    onClick = { activeFilter = PeopleFilter.RECEIVABLE },
                    label = {
                        Text(
                            text = if (isHindi) "लेने हैं" else "To Receive",
                            color = if (activeFilter == PeopleFilter.RECEIVABLE) ReceivableGreen else Color.Unspecified
                        )
                    }
                )
                FilterChip(
                    selected = activeFilter == PeopleFilter.PAYABLE,
                    onClick = { activeFilter = PeopleFilter.PAYABLE },
                    label = {
                        Text(
                            text = if (isHindi) "देने हैं" else "To Pay",
                            color = if (activeFilter == PeopleFilter.PAYABLE) PayableRed else Color.Unspecified
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredList.isEmpty()) {
                EmptyStateView(
                    title = if (isHindi) "कोई खाता नहीं मिला" else "No accounts found",
                    subtitle = if (isHindi) "नया खाता जोड़ने के लिए नीचे '+' बटन दबाएं।" else "Tap the '+' button below to add your first account."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredList, key = { it.personId }) { balance ->
                        PersonListItem(
                            balance = balance,
                            isHindi = isHindi,
                            onClick = { onPersonClick(balance.personId) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }

        // Floating Action Button to Add Person
        FloatingActionButton(
            onClick = onAddNewPersonClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_add_person"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ) {
            Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Add Person")
        }
    }
}

@Composable
fun PersonListItem(
    balance: PersonBalance,
    isHindi: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("person_item_${balance.personId}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = balance.personName.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = balance.personName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (balance.phone.isNotEmpty()) balance.phone else (if (isHindi) "फोन नंबर नहीं" else "No phone"),
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Text(
                        text = "${balance.totalTransactionCount} ${if (isHindi) "लेन-देन" else "transactions"}",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                if (balance.netReceivablePaise > 0L) {
                    Text(
                        text = CurrencyUtils.formatPaiseToRupees(balance.netReceivablePaise),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = ReceivableGreen
                        )
                    )
                    Text(
                        text = if (isHindi) "लेने हैं (Rec)" else "To Receive",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ReceivableGreen,
                            fontWeight = FontWeight.Bold
                        )
                    )
                } else if (balance.netPayablePaise > 0L) {
                    Text(
                        text = CurrencyUtils.formatPaiseToRupees(balance.netPayablePaise),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = PayableRed
                        )
                    )
                    Text(
                        text = if (isHindi) "देने हैं (Pay)" else "To Pay",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PayableRed,
                            fontWeight = FontWeight.Bold
                        )
                    )
                } else {
                    Text(
                        text = "₹0",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (isHindi) "हिसाब चुकता" else "Settled",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }
    }
}
