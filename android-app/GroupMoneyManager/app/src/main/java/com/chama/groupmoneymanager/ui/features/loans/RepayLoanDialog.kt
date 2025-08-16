package com.chama.groupmoneymanager.ui.features.loans

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun RepayLoanDialog(
    loanId: Long,
    outstandingBalance: Double,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: RepayLoanViewModel = hiltViewModel()
) {
    var amount by remember { mutableStateOf("") }
    val state = viewModel.state.value

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Repay Loan") },
        text = {
            Column {
                Text("Outstanding balance: KES ${outstandingBalance.toInt()}")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount to pay") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (state.error != null) {
                    Text(state.error, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountDouble = amount.toDoubleOrNull()
                    if (amountDouble != null) {
                        viewModel.repayLoan(loanId, amountDouble, onSuccess)
                    }
                },
                enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("Confirm Payment")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}