package com.example.somethingapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.somethingapp.util.DateUtils
import com.example.somethingapp.viewmodel.PaymentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordPaymentSheet(
    memberId: Long,
    memberName: String?,
    defaultAmount: Double,
    currencySymbol: String,
    paymentViewModel: PaymentViewModel,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    val context = LocalContext.current
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(DateUtils.today()) }
    var selectedMethod by remember { mutableStateOf("cash") }
    var note by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    // Prefill amount
    LaunchedEffect(defaultAmount) {
        if (amount.isBlank() && defaultAmount > 0) {
            amount = defaultAmount.toLong().toString()
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val cal = java.util.Calendar.getInstance()
                        cal.timeInMillis = it
                        date = DateUtils.toIsoString(cal.time)
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val paymentMethods = listOf("cash", "upi", "card", "other")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            text = "Record Payment",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (memberName != null) {
            Text(
                text = memberName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Amount
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("Amount ($currencySymbol)") },
            leadingIcon = { Icon(Icons.Default.CurrencyRupee, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Date
        OutlinedTextField(
            value = DateUtils.formatDate(date),
            onValueChange = {},
            readOnly = true,
            label = { Text("Payment Date") },
            leadingIcon = { Icon(Icons.Default.CalendarToday, null) },
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Default.EditCalendar, "Pick date")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Payment Method
        Text(
            text = "Payment Method",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            paymentMethods.forEach { method ->
                val icon = when (method) {
                    "cash" -> Icons.Default.Money
                    "upi" -> Icons.Default.PhoneAndroid
                    "card" -> Icons.Default.CreditCard
                    else -> Icons.Default.MoreHoriz
                }
                FilterChip(
                    selected = method == selectedMethod,
                    onClick = { selectedMethod = method },
                    label = { Text(method.replaceFirstChar { it.uppercase() }) },
                    leadingIcon = {
                        Icon(icon, null, modifier = Modifier.size(18.dp))
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Note
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note (optional)") },
            leadingIcon = { Icon(Icons.Default.Notes, null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Pay Button
        Button(
            onClick = {
                val amountVal = amount.toDoubleOrNull()
                if (amountVal != null && amountVal > 0) {
                    paymentViewModel.recordPayment(
                        memberId = memberId,
                        amount = amountVal,
                        date = date,
                        method = selectedMethod,
                        note = note.trim().ifBlank { null },
                        onComplete = {
                            val name = memberName ?: "member"
                            Toast.makeText(
                                context,
                                "Payment recorded — $currencySymbol${amountVal.toLong()} received from $name.",
                                Toast.LENGTH_SHORT
                            ).show()
                            onSuccess()
                        }
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = (amount.toDoubleOrNull() ?: 0.0) > 0.0,
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(Icons.Default.Check, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Record Payment")
        }

        // Bottom spacer for navigation bar
        Spacer(modifier = Modifier.height(24.dp))
    }
}
