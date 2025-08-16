package com.chama.groupmoneymanager.ui.features.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.chama.groupmoneymanager.data.remote.ContributionStatusDto
import com.chama.groupmoneymanager.data.remote.LoanStatusDto
import com.chama.groupmoneymanager.data.remote.PenaltyStatusDto
import com.chama.groupmoneymanager.ui.features.loans.RepayLoanDialog
import com.chama.groupmoneymanager.ui.features.loans.RequestLoanDialog
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToLogin: () -> Unit,
    onNavigateToMembers: (Long) -> Unit,
    onNavigateToManageLoans: (Long) -> Unit
) {
    val state = viewModel.state.value
    val dashboardData = state.dashboardData

    LaunchedEffect(key1 = true) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is HomeViewModel.UiEvent.NavigateToLogin -> onNavigateToLogin()
            }
        }
    }

    if (state.isRepayLoanDialogVisible && state.dashboardData?.loanStatus != null) {
        RepayLoanDialog(
            loanId = state.dashboardData.loanStatus.loanId,
            outstandingBalance = state.dashboardData.loanStatus.outstandingBalance,
            onDismiss = viewModel::onDismissRepayLoanDialog,
            onSuccess = viewModel::loadDashboard
        )
    }

    if (state.isRequestLoanDialogVisible) {
        RequestLoanDialog(
            nestId = 1L, // You might want to pass this dynamically in the future
            onDismiss = viewModel::onDismissRequestLoanDialog,
            onSuccess = viewModel::loadDashboard
        )
    }

    Scaffold(
        // Inside the HomeScreen composable's Scaffold
        topBar = {
            TopAppBar(
                title = { Text("My Dashboard") },
                actions = {
                    IconButton(onClick = viewModel::onLogoutClick) {
                        // ✅ FIX for the warning
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            if (state.isLoading) {
                CircularProgressIndicator()
            } else if (state.error != null) {
                Text(text = "Error: ${state.error}", color = MaterialTheme.colorScheme.error)
            } else if (dashboardData != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Change this line in the main HomeScreen composable
                    dashboardData.contributionStatus?.let { ContributionProgressCircle(it) }
                    dashboardData.loanStatus?.let { LoanCard(it, onRepayClick = viewModel::onRepayLoanClick) }
                    dashboardData.penaltyStatus?.let { if (it.totalUnpaid > 0) PenaltyCard(it) }

                    Button(
                        onClick = { onNavigateToMembers(1L) }, // Hardcoded nestId
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Manage Members") }

                    if (state.userIsManager) {
                        Button(
                            onClick = { onNavigateToManageLoans(1L) }, // Hardcoded nestId
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Manage Loan Requests") }
                    } else {
                        Button(
                            onClick = viewModel::onRequestLoanClick,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = dashboardData.loanStatus == null
                        ) { Text("Request a Loan") }
                    }
                }
            } else {
                Text("No dashboard data available.")
            }
        }
    }
}

// ✅ FIX: ADDED THE MISSING COMPOSABLE FUNCTIONS
// ✅ NEW VERSION - USE THIS INSTEAD
@Composable
fun ContributionProgressCircle(status: ContributionStatusDto) {
    val progress by animateFloatAsState(
        targetValue = (status.amountPaid / status.amountDue).toFloat(),
        animationSpec = tween(durationMillis = 1000),
        label = "ContributionProgressAnimation"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Contribution Progress", style = MaterialTheme.typography.titleLarge)
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(150.dp),
                strokeWidth = 10.dp,
                strokeCap = StrokeCap.Round,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Paid: KES ${status.amountPaid.toInt()} / ${status.amountDue.toInt()}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Due: ${status.dueDate}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun LoanCard(status: LoanStatusDto, onRepayClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Active Loan", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "KES ${status.outstandingBalance.toInt()}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = "Outstanding Balance", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onRepayClick, modifier = Modifier.align(Alignment.End)) {
                Text("Make a Payment")
            }
        }
    }
}

@Composable
fun PenaltyCard(status: PenaltyStatusDto) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Unpaid Penalties",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "KES ${status.totalUnpaid.toInt()}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}