package com.example.somethingapp.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.somethingapp.viewmodel.DashboardViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel,
    currencySymbol: String,
    ownerName: String,
    onNavigateToMembers: () -> Unit,
    onNavigateToAddMember: () -> Unit,
    onNavigateToMemberDetail: (Long) -> Unit,
    onNavigateToRecordPayment: (Long) -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToPlans: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val uiState by dashboardViewModel.uiState.collectAsStateWithLifecycle()

    // Count-up animation states
    val animatedDueToday = remember { Animatable(0f) }
    val animatedCollected = remember { Animatable(0f) }

    LaunchedEffect(uiState.dueTodayCount) {
        animatedDueToday.animateTo(
            targetValue = uiState.dueTodayCount.toFloat(),
            animationSpec = tween(durationMillis = 300)
        )
    }
    LaunchedEffect(uiState.totalCollectedThisMonth) {
        animatedCollected.animateTo(
            targetValue = uiState.totalCollectedThisMonth.toFloat(),
            animationSpec = tween(durationMillis = 300)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (ownerName.isNotBlank()) "Hi, $ownerName 💪" else "Gym Fees Tracker 💪",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${uiState.activeMemberCount} active members",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    // Owner initials avatar
                    val initials = ownerName.split(" ")
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercase() }
                        .joinToString("")
                        .ifBlank { "G" }
                    Box(
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAddMember,
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                text = { Text("Add Member") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary Cards - horizontally scrollable (2 cards: Due Today, Collected)
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    item {
                        SummaryCard(
                            title = "Due Today",
                            value = "${animatedDueToday.value.roundToLong()}",
                            icon = Icons.Default.Warning,
                            iconTint = OverdueRed,
                            modifier = Modifier.width(170.dp),
                            onClick = onNavigateToMembers
                        )
                    }
                    item {
                        SummaryCard(
                            title = "Collected",
                            value = "$currencySymbol${animatedCollected.value.roundToLong()}",
                            icon = Icons.Default.AccountBalanceWallet,
                            iconTint = ActiveGreen,
                            modifier = Modifier.width(170.dp),
                            onClick = onNavigateToReports
                        )
                    }
                }
            }

            // Quick Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionButton(
                        label = "Members",
                        icon = Icons.Default.People,
                        onClick = onNavigateToMembers,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = "Plans",
                        icon = Icons.Default.CardMembership,
                        onClick = onNavigateToPlans,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = "Reports",
                        icon = Icons.Default.Assessment,
                        onClick = onNavigateToReports,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Outstanding Members Header
            item {
                Text(
                    text = "Outstanding Members (${uiState.outstandingMembers.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (uiState.outstandingMembers.isEmpty()) {
                item {
                    EmptyStateMessage(
                        message = "No outstanding members — all payments are up to date.",
                        icon = Icons.Default.CheckCircle
                    )
                }
            } else {
                items(uiState.outstandingMembers) { memberInfo ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Avatar
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(OverdueRed.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = memberInfo.memberName.firstOrNull()?.uppercase() ?: "?",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OverdueRed
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = memberInfo.memberName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    StatusBadge(
                                        text = "${memberInfo.daysSinceExpiry}d overdue",
                                        color = OverdueRed
                                    )
                                }
                                Text(
                                    text = "$currencySymbol${memberInfo.amountDue.toLong()} • ${memberInfo.planTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Due: ${com.example.somethingapp.util.DateUtils.formatDate(memberInfo.expireDate)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OverdueRed.copy(alpha = 0.8f)
                                )
                            }

                            // Collect mini button
                            FilledTonalButton(
                                onClick = { onNavigateToRecordPayment(memberInfo.memberId) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Payment,
                                    contentDescription = "Collect",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Collect", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // Bottom spacer for FAB
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}
