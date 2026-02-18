package com.example.somethingapp.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.somethingapp.viewmodel.SettingsViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val pinEnabled by settingsViewModel.pinEnabled.collectAsStateWithLifecycle()
    val pinCode by settingsViewModel.pinCode.collectAsStateWithLifecycle()
    val currencySymbol by settingsViewModel.currencySymbol.collectAsStateWithLifecycle()
    val ownerName by settingsViewModel.ownerName.collectAsStateWithLifecycle()
    val remindersEnabled by settingsViewModel.remindersEnabled.collectAsStateWithLifecycle()
    val darkMode by settingsViewModel.darkMode.collectAsStateWithLifecycle()

    var showPinDialog by remember { mutableStateOf(false) }
    var newPin by remember { mutableStateOf("") }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var newCurrency by remember { mutableStateOf(currencySymbol) }
    var showNameDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf(ownerName) }

    // PIN Dialog
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false; newPin = "" },
            title = { Text(if (pinEnabled) "Change PIN" else "Set PIN") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4) newPin = it.filter { c -> c.isDigit() } },
                    label = { Text("4-digit PIN") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newPin.length == 4) {
                            settingsViewModel.setPinCode(newPin)
                            settingsViewModel.setPinEnabled(true)
                            showPinDialog = false
                            newPin = ""
                            Toast.makeText(context, "PIN set successfully", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = newPin.length == 4
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false; newPin = "" }) { Text("Cancel") }
            }
        )
    }

    // Currency Dialog
    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Currency Symbol") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("₹" to "INR", "$" to "USD", "€" to "EUR", "£" to "GBP").forEach { (symbol, name) ->
                        FilterChip(
                            selected = newCurrency == symbol,
                            onClick = { newCurrency = symbol },
                            label = { Text("$symbol ($name)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = newCurrency,
                        onValueChange = { newCurrency = it },
                        label = { Text("Custom") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    settingsViewModel.setCurrencySymbol(newCurrency)
                    showCurrencyDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCurrencyDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Name Dialog
    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Owner Name") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Your name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    settingsViewModel.setOwnerName(newName.trim())
                    showNameDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Profile Section
            Text(
                "Profile",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp)
            )
            ListItem(
                headlineContent = { Text("Owner Name") },
                supportingContent = { Text(ownerName.ifBlank { "Not set" }) },
                leadingContent = { Icon(Icons.Default.Person, null) },
                modifier = Modifier.clickable { showNameDialog = true; newName = ownerName }
            )
            ListItem(
                headlineContent = { Text("Currency") },
                supportingContent = { Text(currencySymbol) },
                leadingContent = { Icon(Icons.Default.CurrencyRupee, null) },
                modifier = Modifier.clickable { showCurrencyDialog = true; newCurrency = currencySymbol }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Security Section
            Text(
                "Security",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
            )
            ListItem(
                headlineContent = { Text("App Lock (PIN)") },
                supportingContent = { Text(if (pinEnabled) "Enabled" else "Disabled") },
                leadingContent = { Icon(Icons.Default.Lock, null) },
                trailingContent = {
                    Switch(
                        checked = pinEnabled,
                        onCheckedChange = {
                            if (it) showPinDialog = true
                            else settingsViewModel.setPinEnabled(false)
                        }
                    )
                }
            )
            if (pinEnabled) {
                ListItem(
                    headlineContent = { Text("Change PIN") },
                    leadingContent = { Icon(Icons.Default.Password, null) },
                    modifier = Modifier.clickable { showPinDialog = true }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Notifications Section
            Text(
                "Notifications",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
            )
            ListItem(
                headlineContent = { Text("Due Reminders") },
                supportingContent = { Text(if (remindersEnabled) "Enabled" else "Disabled") },
                leadingContent = { Icon(Icons.Default.Notifications, null) },
                trailingContent = {
                    Switch(
                        checked = remindersEnabled,
                        onCheckedChange = { settingsViewModel.setRemindersEnabled(it) }
                    )
                }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Theme / Appearance
            Text(
                "Appearance",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
            )
            val themeOptions = listOf("system" to "System Default", "light" to "Light", "dark" to "Dark")
            themeOptions.forEach { (value, label) ->
                ListItem(
                    headlineContent = { Text(label) },
                    leadingContent = {
                        RadioButton(
                            selected = darkMode == value,
                            onClick = { settingsViewModel.setDarkMode(value) }
                        )
                    },
                    modifier = Modifier.clickable { settingsViewModel.setDarkMode(value) }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Backup Section
            Text(
                "Backup & Data",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
            )
            ListItem(
                headlineContent = { Text("Export Database") },
                supportingContent = { Text("Share a backup of your data") },
                leadingContent = { Icon(Icons.Default.Backup, null) },
                modifier = Modifier.clickable { exportDatabase(context) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // About
            Text(
                "About",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
            )
            ListItem(
                headlineContent = { Text("Gym Fees Tracker") },
                supportingContent = { Text("Version 1.0 • Made with 💪") },
                leadingContent = { Icon(Icons.Default.FitnessCenter, null) }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

private fun exportDatabase(context: Context) {
    try {
        val dbFile = context.getDatabasePath("gym_fees_tracker.db")
        if (!dbFile.exists()) {
            Toast.makeText(context, "No database to export", Toast.LENGTH_SHORT).show()
            return
        }
        val backupDir = File(context.filesDir, "backups")
        backupDir.mkdirs()
        val backupFile = File(backupDir, "gym_fees_backup.db")
        dbFile.copyTo(backupFile, overwrite = true)

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", backupFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Gym Fees Tracker Backup")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Database Backup"))
    } catch (e: Exception) {
        Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
