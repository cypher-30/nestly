package com.chama.groupmoneymanager.ui.features.loans

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chama.groupmoneymanager.core.util.Resource
import com.chama.groupmoneymanager.data.remote.LoanDetailsResponse
import com.chama.groupmoneymanager.data.repository.LoanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoanListState(
    val isLoading: Boolean = false,
    val loans: List<LoanDetailsResponse> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class LoanListViewModel @Inject constructor(
    private val loanRepository: LoanRepository
) : ViewModel() {

    private val _state = mutableStateOf(LoanListState())
    val state: State<LoanListState> = _state

    fun loadLoans(nestId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            when (val result = loanRepository.getNestLoans(nestId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        loans = result.data ?: emptyList(),
                        isLoading = false
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = result.message,
                        isLoading = false
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun approveLoan(loanId: Long, nestId: Long) {
        viewModelScope.launch {
            when (loanRepository.approveLoan(loanId)) {
                is Resource.Success -> loadLoans(nestId) // Refresh list on success
                is Resource.Error -> {
                    // Optionally, handle the error (e.g., show a toast)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun rejectLoan(loanId: Long, nestId: Long) {
        viewModelScope.launch {
            when (loanRepository.rejectLoan(loanId)) {
                is Resource.Success -> loadLoans(nestId) // Refresh list on success
                is Resource.Error -> {
                    // Optionally, handle the error
                }

                is Resource.Loading -> {}
            }
        }

    }
}