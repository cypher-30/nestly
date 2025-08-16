package com.chama.groupmoneymanager.ui.features.loans

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.chama.groupmoneymanager.data.remote.LoanDetailsResponse

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanListScreen(
    nestId: Long,
    viewModel: LoanListViewModel = hiltViewModel()
) {
    val state = viewModel.state.value

    LaunchedEffect(key1 = nestId) {
        viewModel.loadLoans(nestId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Loan Requests") },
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
            } else if (state.loans.isEmpty()) {
                Text("No loan requests found.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.loans) { loan ->
                        LoanRequestCard(
                            loan = loan,
                            onApproveClick = { viewModel.approveLoan(loan.loanId, nestId) },
                            onRejectClick = {
                                viewModel.rejectLoan(
                                    loan.loanId,
                                    nestId
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LoanRequestCard(
    loan: LoanDetailsResponse,
    onApproveClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "User ID: ${loan.userId}", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Amount: KES ${loan.principalAmount}", fontWeight = FontWeight.Bold)
            Text(text = "Term: ${loan.termMonths} months")
            Text(text = "Status: ${loan.status.uppercase()}")
            Spacer(modifier = Modifier.height(8.dp))
            if (loan.status.equals("pending", ignoreCase = true)) {
                Button(
                    onClick = onApproveClick,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Approve")
                }
            }
        }
    }
}

// ... (The top part of the file is unchanged) ...

@Composable
fun LoanRequestCard(
    loan: LoanDetailsResponse,
    onApproveClick: () -> Unit,
    onRejectClick: () -> Unit // Add this parameter
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "User ID: ${loan.userId}", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Amount: KES ${loan.principalAmount}", fontWeight = FontWeight.Bold)
            Text(text = "Term: ${loan.termMonths} months")
            Text(text = "Status: ${loan.status.uppercase()}")
            Spacer(modifier = Modifier.height(8.dp))

            // ✅ ADDED BUTTONS FOR MANAGER ACTIONS
            if (loan.status.equals("pending", ignoreCase = true)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onRejectClick) {
                        Text("Reject")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onApproveClick) {
                        Text("Approve")
                    }
                }
            }
        }
    }
}

