package com.example.somethingapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.somethingapp.ui.components.*
import com.example.somethingapp.ui.theme.*
import com.example.somethingapp.util.DateUtils
import com.example.somethingapp.viewmodel.MemberViewModel
import com.example.somethingapp.viewmodel.PaymentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberDetailScreen(
    memberId: Long,
    memberViewModel: MemberViewModel,
    paymentViewModel: PaymentViewModel,
    currencySymbol: String,
    onNavigateBack: () -> Unit,
    onNavigateToEditMember: (Long) -> Unit
) {
    LaunchedEffect(memberId) {
        memberViewModel.loadMember(memberId)
        paymentViewModel.loadPaymentsForMember(memberId)
    }

    val memberWithPlan by memberViewModel.selectedMember.collectAsStateWithLifecycle()
    val payments by paymentViewModel.memberPayments.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPaymentSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Member") },
            text = { Text("Delete member permanently? This will remove payment history.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        memberViewModel.deleteMember(memberId) {
                            showDeleteDialog = false
                            onNavigateBack()
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = OverdueRed)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Record Payment Bottom Sheet
    if (showPaymentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPaymentSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            val mwp = memberWithPlan
            RecordPaymentSheet(
                memberId = memberId,
                memberName = mwp?.member?.name,
                defaultAmount = mwp?.plan?.amount ?: 0.0,
                currencySymbol = currencySymbol,
                paymentViewModel = paymentViewModel,
                onDismiss = { showPaymentSheet = false },
                onSuccess = {
                    showPaymentSheet = false
                    // Refresh payment history
                    paymentViewModel.loadPaymentsForMember(memberId)
                    memberViewModel.loadMember(memberId)
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Member Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToEditMember(memberId) }) {
                        Icon(Icons.Default.Edit, "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, "Delete", tint = OverdueRed)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showPaymentSheet = true },
                icon = { Icon(Icons.Default.Payment, null) },
                text = { Text("Record Payment") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { padding ->
        val mwp = memberWithPlan

        if (mwp == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val nextDue = if (mwp.plan != null && mwp.member.startDate != null) {
            DateUtils.calculateNextDueDate(mwp.member.startDate, mwp.plan.durationDays)
        } else null
        val daysUntil = nextDue?.let { DateUtils.daysUntil(it) }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Profile Header
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mwp.member.name.firstOrNull()?.uppercase() ?: "?",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = mwp.member.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            // Active/Paused status chip
                            val statusColor = when (mwp.member.status) {
                                "active" -> ActiveGreen
                                "paused" -> DueSoonAmber
                                else -> OverdueRed
                            }
                            StatusBadge(
                                text = mwp.member.status.replaceFirstChar { it.uppercase() },
                                color = statusColor
                            )
                        }
                        if (!mwp.member.phone.isNullOrBlank()) {
                            Text(
                                text = mwp.member.phone,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // Status Changer
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Member Status",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val statuses = listOf(
                                Triple("active", "Active", ActiveGreen),
                                Triple("paused", "Paused", DueSoonAmber),
                                Triple("left", "Left", OverdueRed)
                            )
                            statuses.forEach { (value, label, color) ->
                                val isSelected = mwp.member.status == value
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        if (!isSelected) {
                                            memberViewModel.updateMemberStatus(memberId, value)
                                        }
                                    },
                                    label = { Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                    leadingIcon = {
                                        val icon = when (value) {
                                            "active" -> Icons.Default.CheckCircle
                                            "paused" -> Icons.Default.PauseCircle
                                            else -> Icons.Default.Cancel
                                        }
                                        Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Plan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    mwp.plan?.title ?: "No plan",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text("Amount", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "$currencySymbol${mwp.plan?.amount?.toLong() ?: 0}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Start Date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    mwp.member.startDate?.let { DateUtils.formatDate(it) } ?: "N/A",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text("Expire Date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                val expireText = mwp.member.expireDate?.let { DateUtils.formatDate(it) } ?: "N/A"
                                val expireDays = mwp.member.expireDate?.let { DateUtils.daysUntil(it) }
                                val expireColor = when {
                                    expireDays != null && expireDays < 0 -> OverdueRed
                                    expireDays != null && expireDays <= 3 -> DueSoonAmber
                                    else -> ActiveGreen
                                }
                                Text(
                                    expireText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (mwp.member.expireDate != null) expireColor else MaterialTheme.colorScheme.onSurface
                                )
                                if (expireDays != null) {
                                    val label = when {
                                        expireDays < 0 -> "Expired ${-expireDays}d ago"
                                        expireDays == 0 -> "Expires today"
                                        else -> "In $expireDays days"
                                    }
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = expireColor)
                                }
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Next Due", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                val dueColor = when {
                                    daysUntil != null && daysUntil < 0 -> OverdueRed
                                    daysUntil != null && daysUntil <= 3 -> DueSoonAmber
                                    else -> ActiveGreen
                                }
                                Text(
                                    nextDue?.let { DateUtils.formatDate(it) } ?: "N/A",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = dueColor
                                )
                                if (daysUntil != null) {
                                    val label = when {
                                        daysUntil < 0 -> "${-daysUntil} days overdue"
                                        daysUntil == 0 -> "Due today"
                                        else -> "In $daysUntil days"
                                    }
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = dueColor)
                                }
                            }
                        }
                        if (!mwp.member.notes.isNullOrBlank()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                            Text("Notes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(mwp.member.notes, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Payment History Header
            item {
                Text(
                    text = "Payment History (${payments.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (payments.isEmpty()) {
                item {
                    EmptyStateMessage(
                        message = "No payments recorded yet",
                        icon = Icons.Default.ReceiptLong
                    )
                }
            } else {
                items(payments) { payment ->
                    PaymentCard(
                        amount = payment.amount,
                        date = payment.date,
                        method = payment.method,
                        note = payment.note,
                        currencySymbol = currencySymbol
                    )
                }
            }

            // Bottom spacer for FAB
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}
