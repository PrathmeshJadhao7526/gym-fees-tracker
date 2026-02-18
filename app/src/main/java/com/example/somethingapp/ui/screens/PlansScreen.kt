package com.example.somethingapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.somethingapp.ui.theme.OverdueRed
import com.example.somethingapp.viewmodel.PlanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlansScreen(
    planViewModel: PlanViewModel,
    currencySymbol: String,
    onNavigateBack: () -> Unit
) {
    val plans by planViewModel.plans.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingPlanId by remember { mutableStateOf<Long?>(null) }
    var editTitle by remember { mutableStateOf("") }
    var editAmount by remember { mutableStateOf("") }
    var editDays by remember { mutableStateOf("") }
    var editDescription by remember { mutableStateOf("") }
    var deletePlanId by remember { mutableStateOf<Long?>(null) }

    fun resetEditState() {
        editingPlanId = null
        editTitle = ""
        editAmount = ""
        editDays = ""
        editDescription = ""
        showAddDialog = false
    }

    // Delete confirmation dialog
    if (deletePlanId != null) {
        AlertDialog(
            onDismissRequest = { deletePlanId = null },
            title = { Text("Delete Plan") },
            text = { Text("Are you sure you want to delete this plan? Members using it won't be affected.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        planViewModel.deletePlan(deletePlanId!!)
                        deletePlanId = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = OverdueRed)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletePlanId = null }) { Text("Cancel") }
            }
        )
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { resetEditState() },
            title = { Text(if (editingPlanId != null) "Edit Plan" else "Add Plan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editAmount,
                        onValueChange = { editAmount = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Amount ($currencySymbol) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editDays,
                        onValueChange = { editDays = it.filter { c -> c.isDigit() } },
                        label = { Text("Duration (days) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editDescription,
                        onValueChange = { editDescription = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val amount = editAmount.toDoubleOrNull()
                        val days = editDays.toIntOrNull()
                        if (editTitle.isNotBlank() && amount != null && days != null) {
                            planViewModel.savePlan(
                                id = editingPlanId,
                                title = editTitle.trim(),
                                amount = amount,
                                durationDays = days,
                                description = editDescription.trim().ifBlank { null },
                                onComplete = { resetEditState() }
                            )
                        }
                    },
                    enabled = editTitle.isNotBlank() && editAmount.toDoubleOrNull() != null && editDays.toIntOrNull() != null
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { resetEditState() }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Membership Plans") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Add Plan") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { padding ->
        if (plans.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No plans yet. Add your first plan!")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(plans) { plan ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CardMembership,
                                null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = plan.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$currencySymbol${plan.amount.toLong()} / ${plan.durationDays} days",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (!plan.description.isNullOrBlank()) {
                                    Text(
                                        text = plan.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = {
                                editingPlanId = plan.id
                                editTitle = plan.title
                                editAmount = plan.amount.toLong().toString()
                                editDays = plan.durationDays.toString()
                                editDescription = plan.description ?: ""
                                showAddDialog = true
                            }) {
                                Icon(Icons.Default.Edit, "Edit")
                            }
                            IconButton(onClick = { deletePlanId = plan.id }) {
                                Icon(Icons.Default.Delete, "Delete", tint = OverdueRed)
                            }
                        }
                    }
                }
            }
        }
    }
}
