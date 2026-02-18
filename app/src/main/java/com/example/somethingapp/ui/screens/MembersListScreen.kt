package com.example.somethingapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.somethingapp.ui.components.*
import com.example.somethingapp.util.DateUtils
import com.example.somethingapp.viewmodel.MemberViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersListScreen(
    memberViewModel: MemberViewModel,
    currencySymbol: String,
    onNavigateBack: () -> Unit,
    onNavigateToMemberDetail: (Long) -> Unit,
    onNavigateToAddMember: () -> Unit
) {
    val members by memberViewModel.members.collectAsStateWithLifecycle()
    val searchQuery by memberViewModel.searchQuery.collectAsStateWithLifecycle()
    val filterStatus by memberViewModel.filterStatus.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Members") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToAddMember) {
                        Icon(Icons.Default.PersonAdd, "Add Member")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { memberViewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search by name or phone...") },
                leadingIcon = { Icon(Icons.Default.Search, "Search") },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { memberViewModel.updateSearchQuery("") }) {
                            Icon(Icons.Default.Clear, "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.large
            )

            // Filter Chips
            FilterChipRow(
                options = listOf("all", "active", "paused", "left"),
                selectedOption = filterStatus,
                onOptionSelected = { memberViewModel.updateFilter(it) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Members List
            if (members.isEmpty()) {
                EmptyStateMessage(
                    message = "No members found",
                    icon = Icons.Default.PersonOff
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(members) { mwp ->
                        val nextDue = if (mwp.plan != null && mwp.member.startDate != null) {
                            DateUtils.calculateNextDueDate(mwp.member.startDate, mwp.plan.durationDays)
                        } else null
                        val daysUntil = nextDue?.let { DateUtils.daysUntil(it) }

                        MemberCard(
                            name = mwp.member.name,
                            phone = mwp.member.phone,
                            planTitle = mwp.plan?.title,
                            nextDueDate = nextDue,
                            daysUntilDue = daysUntil,
                            status = mwp.member.status,
                            currencySymbol = currencySymbol,
                            amountDue = mwp.plan?.amount,
                            onClick = { onNavigateToMemberDetail(mwp.member.id) }
                        )
                    }
                }
            }
        }
    }
}
