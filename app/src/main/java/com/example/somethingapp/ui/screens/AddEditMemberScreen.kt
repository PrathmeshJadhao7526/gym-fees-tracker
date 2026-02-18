package com.example.somethingapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.somethingapp.util.DateUtils
import com.example.somethingapp.viewmodel.MemberViewModel
import com.example.somethingapp.viewmodel.PlanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMemberScreen(
    memberId: Long?,
    memberViewModel: MemberViewModel,
    planViewModel: PlanViewModel,
    onNavigateBack: () -> Unit
) {
    val isEdit = memberId != null && memberId > 0
    val plans by planViewModel.plans.collectAsStateWithLifecycle()
    val selectedMember by memberViewModel.selectedMember.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedPlanId by remember { mutableStateOf<Long?>(null) }
    var startDate by remember { mutableStateOf(DateUtils.today()) }
    var expireDate by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var customFee by remember { mutableStateOf("") }
    var isLoaded by remember { mutableStateOf(false) }

    // Load existing member data for editing
    LaunchedEffect(memberId) {
        if (isEdit) {
            memberViewModel.loadMember(memberId!!)
        }
    }

    LaunchedEffect(selectedMember) {
        if (isEdit && selectedMember != null && !isLoaded) {
            val m = selectedMember!!.member
            name = m.name
            phone = m.phone ?: ""
            selectedPlanId = m.planId
            startDate = m.startDate ?: DateUtils.today()
            expireDate = m.expireDate ?: ""
            notes = m.notes ?: ""
            customFee = m.customFee?.toLong()?.toString() ?: ""
            isLoaded = true
        }
    }

    // Auto-calculate expire date when plan or start date changes
    LaunchedEffect(selectedPlanId, startDate) {
        if (expireDate.isBlank() || !isEdit) {
            val plan = plans.find { it.id == selectedPlanId }
            if (plan != null && startDate.isNotBlank()) {
                expireDate = DateUtils.addDays(startDate, plan.durationDays)
            }
        }
    }

    // Set default plan for new member
    LaunchedEffect(plans) {
        if (!isEdit && selectedPlanId == null && plans.isNotEmpty()) {
            selectedPlanId = plans.first().id
        }
    }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showExpireDatePicker by remember { mutableStateOf(false) }
    var planDropdownExpanded by remember { mutableStateOf(false) }

    // Start Date Picker
    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val cal = java.util.Calendar.getInstance()
                        cal.timeInMillis = it
                        startDate = DateUtils.toIsoString(cal.time)
                        // Auto-recalculate expire date
                        val plan = plans.find { p -> p.id == selectedPlanId }
                        if (plan != null) {
                            expireDate = DateUtils.addDays(startDate, plan.durationDays)
                        }
                    }
                    showStartDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Expire Date Picker
    if (showExpireDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showExpireDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val cal = java.util.Calendar.getInstance()
                        cal.timeInMillis = it
                        expireDate = DateUtils.toIsoString(cal.time)
                    }
                    showExpireDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showExpireDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Member" else "Add Member") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Name
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name *") },
                leadingIcon = { Icon(Icons.Default.Person, null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Phone
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone") },
                leadingIcon = { Icon(Icons.Default.Phone, null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Plan Dropdown
            ExposedDropdownMenuBox(
                expanded = planDropdownExpanded,
                onExpandedChange = { planDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = plans.find { it.id == selectedPlanId }?.let { "${it.title} (${it.durationDays}d)" } ?: "Select Plan",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Membership Plan") },
                    leadingIcon = { Icon(Icons.Default.CardMembership, null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = planDropdownExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = planDropdownExpanded,
                    onDismissRequest = { planDropdownExpanded = false }
                ) {
                    plans.forEach { plan ->
                        DropdownMenuItem(
                            text = { Text("${plan.title} — ₹${plan.amount.toLong()} / ${plan.durationDays}d") },
                            onClick = {
                                selectedPlanId = plan.id
                                planDropdownExpanded = false
                                // Auto-recalculate expire date
                                if (startDate.isNotBlank()) {
                                    expireDate = DateUtils.addDays(startDate, plan.durationDays)
                                }
                            }
                        )
                    }
                }
            }

            // Custom Fee Override
            OutlinedTextField(
                value = customFee,
                onValueChange = { customFee = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Custom Fee Override") },
                leadingIcon = { Icon(Icons.Default.CurrencyRupee, null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = {
                    Text(
                        "Leave empty to use the plan's default amount.",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            )

            // Start Date
            OutlinedTextField(
                value = DateUtils.formatDate(startDate),
                onValueChange = {},
                readOnly = true,
                label = { Text("Start Date") },
                leadingIcon = { Icon(Icons.Default.CalendarToday, null) },
                trailingIcon = {
                    IconButton(onClick = { showStartDatePicker = true }) {
                        Icon(Icons.Default.EditCalendar, "Pick start date")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Expire Date
            OutlinedTextField(
                value = if (expireDate.isNotBlank()) DateUtils.formatDate(expireDate) else "Not set",
                onValueChange = {},
                readOnly = true,
                label = { Text("Expire Date") },
                leadingIcon = { Icon(Icons.Default.EventBusy, null) },
                trailingIcon = {
                    IconButton(onClick = { showExpireDatePicker = true }) {
                        Icon(Icons.Default.EditCalendar, "Pick expire date")
                    }
                },
                supportingText = {
                    Text(
                        "Auto-calculated from plan. Tap calendar to override.",
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                leadingIcon = { Icon(Icons.Default.Notes, null) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Save Button
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        memberViewModel.saveMember(
                            id = if (isEdit) memberId else null,
                            name = name.trim(),
                            phone = phone.trim().ifBlank { null },
                            planId = selectedPlanId,
                            startDate = startDate,
                            expireDate = expireDate.ifBlank { null },
                            notes = notes.trim().ifBlank { null },
                            photoPath = null,
                            customFee = customFee.toDoubleOrNull(),
                            onComplete = { onNavigateBack() }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = name.isNotBlank(),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Default.Save, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isEdit) "Update Member" else "Add Member")
            }
        }
    }
}
