package com.example.somethingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.somethingapp.navigation.NavGraph
import com.example.somethingapp.navigation.Screen
import com.example.somethingapp.ui.theme.GymFeesTrackerTheme
import com.example.somethingapp.viewmodel.SettingsViewModel
import com.example.somethingapp.worker.DueReminderWorker
import com.example.somethingapp.worker.NotificationHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Setup notification channel
        NotificationHelper.createNotificationChannel(this)

        // Schedule reminder worker
        DueReminderWorker.schedule(this)

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val onboardingComplete by settingsViewModel.onboardingComplete.collectAsStateWithLifecycle()
            val pinEnabled by settingsViewModel.pinEnabled.collectAsStateWithLifecycle()
            val pinCode by settingsViewModel.pinCode.collectAsStateWithLifecycle()
            val darkMode by settingsViewModel.darkMode.collectAsStateWithLifecycle()

            var isUnlocked by remember { mutableStateOf(false) }

            GymFeesTrackerTheme(darkModePreference = darkMode) {
                if (pinEnabled && !isUnlocked && onboardingComplete) {
                    PinLockScreen(
                        correctPin = pinCode,
                        onUnlocked = { isUnlocked = true }
                    )
                } else {
                    val navController = rememberNavController()

                    NavGraph(
                        navController = navController,
                        settingsViewModel = settingsViewModel,
                        startDestination = Screen.Splash.route
                    )
                }
            }
        }
    }
}

@Composable
fun PinLockScreen(correctPin: String, onUnlocked: () -> Unit) {
    var enteredPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Gym Fees Tracker",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Enter your 4-digit PIN to unlock",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(32.dp))

            // PIN dots
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { index ->
                    val filled = index < enteredPin.length
                    Surface(
                        modifier = Modifier.size(16.dp),
                        shape = MaterialTheme.shapes.small,
                        color = if (filled) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ) {}
                }
            }

            if (error) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Incorrect PIN. Try again.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Number pad
            val buttons = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "⌫")
            )

            buttons.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    row.forEach { digit ->
                        if (digit.isBlank()) {
                            Spacer(modifier = Modifier.size(72.dp))
                        } else {
                            FilledTonalButton(
                                onClick = {
                                    error = false
                                    if (digit == "⌫") {
                                        if (enteredPin.isNotEmpty()) {
                                            enteredPin = enteredPin.dropLast(1)
                                        }
                                    } else if (enteredPin.length < 4) {
                                        enteredPin += digit
                                        if (enteredPin.length == 4) {
                                            if (enteredPin == correctPin) {
                                                onUnlocked()
                                            } else {
                                                error = true
                                                enteredPin = ""
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.size(72.dp),
                                shape = MaterialTheme.shapes.large
                            ) {
                                Text(
                                    text = digit,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}