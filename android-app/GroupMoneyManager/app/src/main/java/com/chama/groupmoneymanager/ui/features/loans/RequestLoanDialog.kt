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
fun RequestLoanDialog(
    nestId: Long,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: RequestLoanViewModel = hiltViewModel()
) {
    var amount by remember { mutableStateOf("") }
    var term by remember { mutableStateOf("") }
    val state = viewModel.state.value

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request a Loan") },
        text = {
            Column {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = term,
                    onValueChange = { term = it },
                    label = { Text("Term (Months)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (state.error != null) {
                    Text(state.error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountDouble = amount.toDoubleOrNull()
                    val termInt = term.toIntOrNull()
                    if (amountDouble != null && termInt != null) {
                        viewModel.requestLoan(nestId, amountDouble, termInt, onSuccess)
                    }
                },
                enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("Submit")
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