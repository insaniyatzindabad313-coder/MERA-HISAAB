package com.example.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppStrings
import com.example.ui.theme.SecondaryTeal

@Composable
fun SettingsScreen(
    isHindi: Boolean,
    currentTheme: String,
    isPinEnabled: Boolean,
    onLanguageChange: (Boolean) -> Unit,
    onThemeChange: (String) -> Unit,
    onSetPin: (pin: String, enabled: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var showCloudInfoDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = AppStrings.navSettings(isHindi),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        // Language Selection Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = if (isHindi) "भाषा का चयन (Language)" else "Select Language",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = isHindi,
                            onClick = { onLanguageChange(true) },
                            label = { Text("हिन्दी (Hindi)") },
                            modifier = Modifier.testTag("lang_hindi_chip")
                        )
                        FilterChip(
                            selected = !isHindi,
                            onClick = { onLanguageChange(false) },
                            label = { Text("English") },
                            modifier = Modifier.testTag("lang_english_chip")
                        )
                    }
                }
            }
        }

        // Theme Selection Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = if (isHindi) "थीम मोड (Appearance)" else "Theme Mode",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = currentTheme == "SYSTEM",
                            onClick = { onThemeChange("SYSTEM") },
                            label = { Text(if (isHindi) "सिस्टम" else "System") }
                        )
                        FilterChip(
                            selected = currentTheme == "LIGHT",
                            onClick = { onThemeChange("LIGHT") },
                            label = { Text(if (isHindi) "लाइट" else "Light") }
                        )
                        FilterChip(
                            selected = currentTheme == "DARK",
                            onClick = { onThemeChange("DARK") },
                            label = { Text(if (isHindi) "डार्क" else "Dark") }
                        )
                    }
                }
            }
        }

        // Security / PIN Lock Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.size(10.dp))
                        Column {
                            Text(
                                text = if (isHindi) "सुरक्षा पिन लॉक (PIN Lock)" else "Security PIN Lock",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (isPinEnabled) (if (isHindi) "सुरक्षित पिन सक्रिय है" else "PIN is enabled")
                                else (if (isHindi) "खाते को सुरक्षित रखने के लिए पिन सेट करें" else "Set 4-digit PIN for privacy"),
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                    }
                    Switch(
                        checked = isPinEnabled,
                        onCheckedChange = { checked ->
                            if (checked) {
                                showPinDialog = true
                            } else {
                                onSetPin("", false)
                            }
                        },
                        modifier = Modifier.testTag("pin_lock_switch")
                    )
                }
            }
        }

        // Backup and Cloud Sync Info Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showCloudInfoDialog = true },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CloudDone, contentDescription = null, tint = SecondaryTeal)
                    Spacer(modifier = Modifier.size(12.dp))
                    Column {
                        Text(
                            text = if (isHindi) "बैकअप और क्लाउड सिंक स्थिति" else "Backup & Cloud Sync Status",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (isHindi)
                                "ऑफलाइन-प्रथम रूम डेटाबेस सक्रिय • सुरक्षित क्लाउड आर्किटेक्चर"
                            else
                                "Offline-first Room database active • Cloud sync ready",
                            style = MaterialTheme.typography.bodySmall.copy(color = SecondaryTeal)
                        )
                    }
                }
            }
        }

        // About Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = if (isHindi) "मेरा हिसाब के बारे में" else "About Mera Hisaab",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${AppStrings.appName(isHindi)} - ${AppStrings.appTagline(isHindi)}\nसंस्करण 1.0 (Build 2026)\nभारतीय व्यापारियों, दुकानदारों और व्यक्तिगत हिसाब-किताब के लिए समर्पित प्रीमियम डिजिटल बही-खाता।",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showPinDialog) {
        var newPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text(if (isHindi) "4-अंकों का पिन सेट करें" else "Set 4-Digit PIN") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4) newPin = it },
                    label = { Text("PIN") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPin.length == 4) {
                            onSetPin(newPin, true)
                            showPinDialog = false
                        }
                    }
                ) {
                    Text(if (isHindi) "पिन लागू करें" else "Set PIN")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showPinDialog = false }) {
                    Text(AppStrings.cancel(isHindi))
                }
            }
        )
    }

    if (showCloudInfoDialog) {
        AlertDialog(
            onDismissRequest = { showCloudInfoDialog = false },
            title = { Text(if (isHindi) "क्लाउड और ऑफलाइन सुरक्षा" else "Cloud & Offline Resilience") },
            text = {
                Text(
                    text = if (isHindi)
                        "1. ऑफलाइन-प्रथम: सभी वित्तीय लेन-देन आपके फोन के सुरक्षित Room डेटाबेस में तत्काल सेव होते हैं।\n\n2. बिना इंटरनेट के भी यह ऐप 100% काम करता है।\n\n3. क्लाउड बैकअप: इंटरनेट मिलने पर यह डेटा सुरक्षित क्लाउड बैकअप के साथ सिंक हो सकता है।"
                    else
                        "1. Offline-First: All transactions are saved immediately to local Room SQLite.\n\n2. Works 100% seamlessly without internet.\n\n3. Cloud Sync: Automatically syncs when internet is available.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(onClick = { showCloudInfoDialog = false }) {
                    Text(if (isHindi) "समझ गया" else "Got It")
                }
            }
        )
    }
}
