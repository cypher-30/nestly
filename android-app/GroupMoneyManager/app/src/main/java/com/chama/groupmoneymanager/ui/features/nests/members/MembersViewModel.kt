package com.chama.groupmoneymanager.ui.features.nests.members

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chama.groupmoneymanager.core.util.Resource
import com.chama.groupmoneymanager.data.local.SessionManager
import com.chama.groupmoneymanager.data.remote.MemberStatusDto
import com.chama.groupmoneymanager.data.repository.NestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MembersState(
    val members: List<MemberStatusDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedMemberForPayment: MemberStatusDto? = null,
    val currentUserRole: String = "member"
)

@HiltViewModel
class MembersViewModel @Inject constructor(
    private val repository: NestRepository,
    private val sessionManager: SessionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = mutableStateOf(MembersState())
    val state: State<MembersState> = _state

    private val nestId: Long = savedStateHandle.get<Long>("nestId") ?: 0L

    init {
        if (nestId > 0) {
            loadMembers()
        }
    }

    fun loadMembers() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            when (val result = repository.getNestMembers(nestId)) {
                is Resource.Success -> {
                    val members = result.data ?: emptyList()
                    val currentUserId = sessionManager.getUserId()
                    val currentUserRole = members.find { it.userId == currentUserId }?.role ?: "member"

                    _state.value = _state.value.copy(
                        members = members,
                        isLoading = false,
                        error = null,
                        currentUserRole = currentUserRole
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun onRecordPaymentClick(member: MemberStatusDto) {
        _state.value = _state.value.copy(selectedMemberForPayment = member)
    }

    fun onDismissDialog() {
        _state.value = _state.value.copy(selectedMemberForPayment = null)
    }
}