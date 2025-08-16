package com.chama.groupmoneymanager.ui.features.nests.members

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chama.groupmoneymanager.core.util.Resource
import com.chama.groupmoneymanager.data.repository.ContributionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecordContributionState(
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class RecordContributionViewModel @Inject constructor(
    private val contributionRepository: ContributionRepository
) : ViewModel() {

    private val _state = mutableStateOf(RecordContributionState())
    val state: State<RecordContributionState> = _state

    fun recordContribution(nestId: Long, userId: Long, amount: Double, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            when (val result = contributionRepository.recordContribution(nestId, userId, amount)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(isLoading = false)
                    onSuccess()
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(isLoading = false, error = result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }
}