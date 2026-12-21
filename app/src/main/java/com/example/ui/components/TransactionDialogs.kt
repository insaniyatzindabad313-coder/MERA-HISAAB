package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entity.PersonEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.model.OpeningBalanceType
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionType
import com.example.ui.theme.AppStrings
import com.example.ui.theme.PayableRed
import com.example.ui.theme.ReceivableGreen
import com.example.util.CurrencyUtils
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    isHindi: Boolean,
    persons: List<PersonEntity>,
    preSelectedPersonId: Long? = null,
    preSelectedType: TransactionType? = null,
    onDismiss: () -> Unit,
    onAddNewPersonClick: () -> Unit,
    onSave: (
        personId: Long,
        type: TransactionType,
        amountPaise: Long,
        paymentMethod: String,
        description: String,
        referenceNumber: String
    ) -> Unit
) {
    var selectedPersonId by remember {
        mutableStateOf(preSelectedPersonId ?: persons.firstOrNull()?.id)
    }
    var selectedType by remember {
        mutableStateOf(preSelectedType ?: TransactionType.GIVEN)
    }
    var amountText by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH.code) }
    var description by remember { mutableStateOf("") }
    var referenceNumber by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPersonDropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "नया लेन-देन दर्ज करें" else "Record New Transaction",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Person Selection Dropdown
                Text(
                    text = AppStrings.selectPerson(isHindi),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(4.dp))

                if (persons.isEmpty()) {
                    OutlinedButton(
                        onClick = onAddNewPersonClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_first_person_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHindi) "+ पहले खाता/व्यक्ति जोड़ें" else "+ Add First Person")
                    }
                } else {
                    val currentPerson = persons.find { it.id == selectedPersonId } ?: persons.first()
                    ExposedDropdownMenuBox(
                        expanded = isPersonDropdownExpanded,
                        onExpandedChange = { isPersonDropdownExpanded = !isPersonDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = "${currentPerson.name} (${if (currentPerson.phone.isNotEmpty()) currentPerson.phone else "No Phone"})",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isPersonDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                                .testTag("person_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = isPersonDropdownExpanded,
                            onDismissRequest = { isPersonDropdownExpanded = false }
                        ) {
                            persons.forEach { person ->
                                DropdownMenuItem(
                                    text = { Text("${person.name} ${if (person.phone.isNotEmpty()) "(${person.phone})" else ""}") },
                                    onClick = {
                                        selectedPersonId = person.id
                                        isPersonDropdownExpanded = false
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(if (isHindi) "+ नया व्यक्ति जोड़ें" else "+ Add New Person", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    isPersonDropdownExpanded = false
                                    onAddNewPersonClick()
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Transaction Type Tabs
                Text(
                    text = if (isHindi) "लेन-देन का प्रकार चुनें" else "Select Transaction Type",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TransactionTypeChip(
                            title = if (isHindi) "पैसा दिया (+लेना)" else "Given (+Rec)",
                            isSelected = selectedType == TransactionType.GIVEN,
                            selectedColor = ReceivableGreen,
                            onClick = { selectedType = TransactionType.GIVEN },
                            modifier = Modifier.weight(1f)
                        )
                        TransactionTypeChip(
                            title = if (isHindi) "पैसा लिया (+देना)" else "Borrowed (+Pay)",
                            isSelected = selectedType == TransactionType.BORROWED,
                            selectedColor = PayableRed,
                            onClick = { selectedType = TransactionType.BORROWED },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TransactionTypeChip(
                            title = if (isHindi) "वापस मिला (-लेना)" else "Received Back",
                            isSelected = selectedType == TransactionType.RECEIVED_BACK,
                            selectedColor = ReceivableGreen,
                            onClick = { selectedType = TransactionType.RECEIVED_BACK },
                            modifier = Modifier.weight(1f)
                        )
                        TransactionTypeChip(
                            title = if (isHindi) "वापस दिया (-देना)" else "Repaid (-Pay)",
                            isSelected = selectedType == TransactionType.REPAID,
                            selectedColor = PayableRed,
                            onClick = { selectedType = TransactionType.REPAID },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Amount Field
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMessage = null
                    },
                    label = { Text(AppStrings.amount(isHindi)) },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("transaction_amount_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Amount Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val chips = listOf(500L, 1000L, 2000L, 5000L, 10000L)
                    items(chips) { chip ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    val currentVal = CurrencyUtils.parseRupeesToPaise(amountText) / 100
                                    amountText = (currentVal + chip).toString()
                                }
                        ) {
                            Text(
                                text = "+₹${CurrencyUtils.formatIndianNumber(chip)}",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Payment Method
                Text(
                    text = AppStrings.paymentMethod(isHindi),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PaymentMethod.values()) { method ->
                        FilterChip(
                            selected = paymentMethod == method.code,
                            onClick = { paymentMethod = method.code },
                            label = { Text(if (isHindi) method.hindiTitle else method.englishTitle) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(AppStrings.description(isHindi)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("transaction_description_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Reference Number
                OutlinedTextField(
                    value = referenceNumber,
                    onValueChange = { referenceNumber = it },
                    label = { Text(AppStrings.referenceNo(isHindi)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text(AppStrings.cancel(isHindi))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            val paise = CurrencyUtils.parseRupeesToPaise(amountText)
                            if (selectedPersonId == null) {
                                errorMessage = if (isHindi) "कृपया व्यक्ति चुनें" else "Please select a person"
                                return@Button
                            }
                            if (paise <= 0L) {
                                errorMessage = if (isHindi) "कृपया मान्य राशि दर्ज करें" else "Please enter a valid amount"
                                return@Button
                            }
                            onSave(
                                selectedPersonId!!,
                                selectedType,
                                paise,
                                paymentMethod,
                                description,
                                referenceNumber
                            )
                        },
                        modifier = Modifier.testTag("save_transaction_button")
                    ) {
                        Text(AppStrings.save(isHindi))
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionTypeChip(
    title: String,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) selectedColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, selectedColor) else null,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) selectedColor else MaterialTheme.colorScheme.onSurface
            ),
            maxLines = 1
        )
    }
}

@Composable
fun AddPersonDialog(
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        phone: String,
        address: String,
        notes: String,
        openingBalancePaise: Long,
        openingBalanceType: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var openingAmountText by remember { mutableStateOf("") }
    var openingType by remember { mutableStateOf(OpeningBalanceType.NONE.code) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "नया खाता / व्यक्ति जोड़ें" else "Add New Account / Person",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text(if (isHindi) "पूरा नाम *" else "Full Name *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("person_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(AppStrings.mobileNo(isHindi)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("person_phone_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(AppStrings.address(isHindi)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = AppStrings.openingBalance(isHindi),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OpeningBalanceType.values().forEach { type ->
                        FilterChip(
                            selected = openingType == type.code,
                            onClick = { openingType = type.code },
                            label = { Text(if (isHindi) type.hindiTitle else type.englishTitle) }
                        )
                    }
                }

                if (openingType != OpeningBalanceType.NONE.code) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = openingAmountText,
                        onValueChange = { openingAmountText = it },
                        label = { Text(if (isHindi) "प्रारंभिक शेष राशि" else "Opening Balance Amount") },
                        prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(AppStrings.description(isHindi)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text(AppStrings.cancel(isHindi))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            if (name.trim().isEmpty()) {
                                errorMessage = if (isHindi) "कृपया नाम दर्ज करें" else "Please enter a name"
                                return@Button
                            }
                            val paise = CurrencyUtils.parseRupeesToPaise(openingAmountText)
                            onSave(name, phone, address, notes, paise, openingType)
                        },
                        modifier = Modifier.testTag("save_person_button")
                    ) {
                        Text(AppStrings.save(isHindi))
                    }
                }
            }
        }
    }
}

@Composable
fun EditTransactionDialog(
    isHindi: Boolean,
    tx: TransactionEntity,
    onDismiss: () -> Unit,
    onSave: (
        newAmountPaise: Long,
        newType: String,
        newPaymentMethod: String,
        newDescription: String,
        modificationReason: String
    ) -> Unit
) {
    var amountText by remember {
        mutableStateOf((tx.amountPaise / 100).toString())
    }
    var selectedType by remember { mutableStateOf(tx.type) }
    var paymentMethod by remember { mutableStateOf(tx.paymentMethod) }
    var description by remember { mutableStateOf(tx.description) }
    var modificationReason by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isHindi) "लेन-देन संशोधित करें (Edit Bahi)" else "Edit Transaction",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (isHindi)
                        "⚠️ डिजिटल बही नियम: पिछला रिकॉर्ड सुरक्षित रहेगा और बदलाव का कारण ऑडिट हिस्ट्री में दर्ज होगा।"
                    else
                        "⚠️ Digital Bahi Rule: The original entry will be permanently preserved and modification reason logged in audit trail.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.primary)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(AppStrings.amount(isHindi)) },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(AppStrings.description(isHindi)) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = modificationReason,
                    onValueChange = {
                        modificationReason = it
                        errorMessage = null
                    },
                    label = { Text(AppStrings.editReason(isHindi) + " *") },
                    placeholder = { Text(if (isHindi) "जैसे: टाइपिंग त्रुटि, गलत राशि" else "e.g., Typing mistake") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_reason_input")
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val paise = CurrencyUtils.parseRupeesToPaise(amountText)
                    if (paise <= 0L) {
                        errorMessage = if (isHindi) "कृपया मान्य राशि दर्ज करें" else "Please enter valid amount"
                        return@Button
                    }
                    if (modificationReason.trim().isEmpty()) {
                        errorMessage = if (isHindi) "संशोधन का कारण लिखना अनिवार्य है" else "Modification reason is required"
                        return@Button
                    }
                    onSave(paise, selectedType, paymentMethod, description, modificationReason)
                },
                modifier = Modifier.testTag("confirm_edit_button")
            ) {
                Text(AppStrings.save(isHindi))
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(AppStrings.cancel(isHindi))
            }
        }
    )
}

@Composable
fun ReverseTransactionDialog(
    isHindi: Boolean,
    tx: TransactionEntity,
    personName: String,
    onDismiss: () -> Unit,
    onConfirmReverse: (reason: String) -> Unit
) {
    var cancellationReason by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = PayableRed,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = if (isHindi) "लेन-देन रद्द/रिवर्स करें" else "Reverse Transaction",
                fontWeight = FontWeight.Bold,
                color = PayableRed
            )
        },
        text = {
            Column {
                Text(
                    text = if (isHindi)
                        "क्या आप ₹${tx.amountPaise / 100} ($personName) का लेन-देन रद्द करना चाहते हैं?\n\nबही-खाता नियम के अनुसार यह रिकॉर्ड मिटाया नहीं जाएगा, बल्कि रद्द मार्क करके ऑडिट हिस्ट्री में दर्ज होगा।"
                    else
                        "Do you want to reverse the transaction of ₹${tx.amountPaise / 100} with $personName?\n\nPer digital ledger rules, it will not be permanently deleted, but marked cancelled with your reason.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = cancellationReason,
                    onValueChange = {
                        cancellationReason = it
                        errorMessage = null
                    },
                    label = { Text(AppStrings.reversalReason(isHindi) + " *") },
                    placeholder = { Text(if (isHindi) "जैसे: गलत प्रविष्टि, चेक बाउंस" else "e.g. Wrong entry") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reversal_reason_input")
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (cancellationReason.trim().isEmpty()) {
                        errorMessage = if (isHindi) "कृपया रद्द करने का कारण दर्ज करें" else "Please enter reason"
                        return@Button
                    }
                    onConfirmReverse(cancellationReason)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PayableRed),
                modifier = Modifier.testTag("confirm_reverse_button")
            ) {
                Text(if (isHindi) "रद्द करें" else "Reverse")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(AppStrings.cancel(isHindi))
            }
        }
    )
}

@Composable
fun DailyClosingDialog(
    isHindi: Boolean,
    todayGiven: Long,
    todayReceived: Long,
    todayBorrowed: Long,
    todayRepaid: Long,
    overallReceivable: Long,
    overallPayable: Long,
    onDismiss: () -> Unit,
    onConfirmClose: (notes: String) -> Unit
) {
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isHindi) "आज की बही बंद करें" else "Close Today's Ledger",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = if (isHindi)
                        "दैनिक खाता बंद करने से आज का सम्पूर्ण लेन-देन सारांश सुरक्षित हो जाएगा:"
                    else
                        "Closing today's ledger will lock and preserve the daily summary:",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isHindi) "आज उधार दिया:" else "Given Today:")
                            Text(CurrencyUtils.formatPaiseToRupees(todayGiven), fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isHindi) "आज वापस मिला:" else "Received Back Today:")
                            Text(CurrencyUtils.formatPaiseToRupees(todayReceived), fontWeight = FontWeight.Bold, color = ReceivableGreen)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isHindi) "आज उधार लिया:" else "Borrowed Today:")
                            Text(CurrencyUtils.formatPaiseToRupees(todayBorrowed), fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isHindi) "आज वापस दिया:" else "Repaid Today:")
                            Text(CurrencyUtils.formatPaiseToRupees(todayRepaid), fontWeight = FontWeight.Bold, color = PayableRed)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.Gray.copy(alpha = 0.3f)))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isHindi) "कुल लेना बाकी:" else "Total Receivable:")
                            Text(CurrencyUtils.formatPaiseToRupees(overallReceivable), fontWeight = FontWeight.Bold, color = ReceivableGreen)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isHindi) "कुल देना बाकी:" else "Total Payable:")
                            Text(CurrencyUtils.formatPaiseToRupees(overallPayable), fontWeight = FontWeight.Bold, color = PayableRed)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(if (isHindi) "बंदी नोट / टिप्पणी (वैकल्पिक)" else "Closing Note (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmClose(notes) },
                modifier = Modifier.testTag("confirm_daily_closing_button")
            ) {
                Text(if (isHindi) "खाता बंद करें" else "Confirm Close")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(AppStrings.cancel(isHindi))
            }
        }
    )
}
