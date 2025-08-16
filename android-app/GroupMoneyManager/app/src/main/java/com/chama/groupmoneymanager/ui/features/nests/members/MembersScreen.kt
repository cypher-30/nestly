package com.chama.groupmoneymanager.ui.features.nests.members

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.chama.groupmoneymanager.data.remote.MemberStatusDto
// ✅ VERIFY THIS IMPORT IS CORRECT
import com.chama.groupmoneymanager.ui.features.contributions.RecordContributionDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersScreen(
    viewModel: MembersViewModel = hiltViewModel()
) {
    val state = viewModel.state.value

    if (state.selectedMemberForPayment != null) {
        RecordContributionDialog(
            member = state.selectedMemberForPayment,
            nestId = 1L, // Assuming nestId is 1 for now
            onDismiss = { viewModel.onDismissDialog() },
            onSuccess = {
                viewModel.onDismissDialog()
                viewModel.loadMembers() // Refresh the list after success
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nest Members") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            if (state.isLoading) {
                CircularProgressIndicator()
            } else if (state.error != null) {
                Text(text = "Error: ${state.error}", color = MaterialTheme.colorScheme.error)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.members) { member ->
                        MemberCard(
                            member = member,
                            isManager = state.currentUserRole.equals("manager", ignoreCase = true),
                            onRecordPaymentClick = { viewModel.onRecordPaymentClick(member) }
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun MemberCard(
    member: MemberStatusDto,
    isManager: Boolean,
    onRecordPaymentClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = member.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Paid: KES ${member.amountPaid.toInt()} / ${member.totalDue.toInt()}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Status: ${member.status.replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (member.status == "paid") FontWeight.Bold else FontWeight.Normal
                )
            }
            if (isManager) {
                IconButton(onClick = onRecordPaymentClick) {
                    Icon(imageVector = Icons.Default.AddCard, contentDescription = "Record Payment")
                }
            }
        }
    }
}