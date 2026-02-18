package com.example.somethingapp.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.somethingapp.data.entity.Member
import com.example.somethingapp.data.entity.Payment
import com.example.somethingapp.ui.components.SummaryCard
import com.example.somethingapp.ui.theme.ActiveGreen
import com.example.somethingapp.util.DateUtils
import com.example.somethingapp.viewmodel.MemberViewModel
import com.example.somethingapp.viewmodel.PaymentViewModel
import kotlinx.coroutines.flow.first
import java.io.File
import java.io.FileWriter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    paymentViewModel: PaymentViewModel,
    memberViewModel: MemberViewModel,
    currencySymbol: String,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedRange by remember { mutableStateOf("month") } // today, week, month, custom
    var startDate by remember { mutableStateOf(DateUtils.firstDayOfMonth()) }
    var endDate by remember { mutableStateOf(DateUtils.today()) }

    // Update dates based on range
    LaunchedEffect(selectedRange) {
        when (selectedRange) {
            "today" -> {
                startDate = DateUtils.today()
                endDate = DateUtils.today()
            }
            "week" -> {
                startDate = DateUtils.daysAgo(7)
                endDate = DateUtils.today()
            }
            "month" -> {
                startDate = DateUtils.firstDayOfMonth()
                endDate = DateUtils.lastDayOfMonth()
            }
        }
    }

    val totalCollected by paymentViewModel.getTotalCollected(startDate, endDate)
        .collectAsStateWithLifecycle(initialValue = 0.0)
    val paymentCount by paymentViewModel.getPaymentCount(startDate, endDate)
        .collectAsStateWithLifecycle(initialValue = 0)
    val payments by paymentViewModel.getPaymentsByDateRange(startDate, endDate)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val members by memberViewModel.members.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reports & Export") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Date Range Selector
            Text("Time Period", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("today" to "Today", "week" to "7 Days", "month" to "Month").forEach { (key, label) ->
                    FilterChip(
                        selected = selectedRange == key,
                        onClick = { selectedRange = key },
                        label = { Text(label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Date Display
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("From: ${DateUtils.formatDate(startDate)}", style = MaterialTheme.typography.bodyMedium)
                    Text("To: ${DateUtils.formatDate(endDate)}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Summary Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = "Collected",
                    value = "$currencySymbol${totalCollected.toLong()}",
                    icon = Icons.Default.AccountBalanceWallet,
                    iconTint = ActiveGreen,
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Payments",
                    value = "$paymentCount",
                    icon = Icons.Default.Receipt,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Export Button
            Button(
                onClick = {
                    exportCsv(context, payments, members.map { it.member }, startDate, endDate)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium,
                enabled = payments.isNotEmpty()
            ) {
                Icon(Icons.Default.FileDownload, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export CSV (${payments.size} records)")
            }

            // Info
            Text(
                text = "CSV will include: member name, phone, date, amount, method, and note columns.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun exportCsv(
    context: Context,
    payments: List<Payment>,
    members: List<Member>,
    startDate: String,
    endDate: String
) {
    try {
        val exportDir = File(context.cacheDir, "exports")
        exportDir.mkdirs()
        val file = File(exportDir, "gym_fees_${startDate}_to_${endDate}.csv")

        val memberMap = members.associateBy { it.id }

        FileWriter(file).use { writer ->
            writer.write("member_id,member_name,phone,payment_date,amount,method,note\n")
            for (payment in payments) {
                val member = memberMap[payment.memberId]
                val row = listOf(
                    payment.memberId.toString(),
                    "\"${member?.name ?: "Unknown"}\"",
                    "\"${member?.phone ?: ""}\"",
                    payment.date,
                    payment.amount.toString(),
                    payment.method,
                    "\"${payment.note ?: ""}\""
                ).joinToString(",")
                writer.write("$row\n")
            }
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Gym Fees Report ($startDate to $endDate)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share CSV Report"))
    } catch (e: Exception) {
        Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
