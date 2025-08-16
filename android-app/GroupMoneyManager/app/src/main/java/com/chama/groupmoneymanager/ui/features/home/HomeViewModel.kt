package com.chama.groupmoneymanager.ui.features.home

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chama.groupmoneymanager.core.util.Resource
import com.chama.groupmoneymanager.data.remote.DashboardResponse
import com.chama.groupmoneymanager.data.repository.AuthRepository
import com.chama.groupmoneymanager.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeState(
    val isLoading: Boolean = false,
    val dashboardData: DashboardResponse? = null,
    val error: String? = null,
    val userIsManager: Boolean = false,
    val isRepayLoanDialogVisible: Boolean = false,
    val isRequestLoanDialogVisible: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = mutableStateOf(HomeState())
    val state: State<HomeState> = _state

    private val _eventFlow = Channel<UiEvent>()
    val eventFlow = _eventFlow.receiveAsFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, isRepayLoanDialogVisible = false, isRequestLoanDialogVisible = false)
            when (val result = userRepository.getDashboard()) {
                is Resource.Success -> {
                    val isManager = result.data?.userRole.equals("manager", ignoreCase = true)
                    _state.value = _state.value.copy(
                        isLoading = false,
                        dashboardData = result.data,
                        userIsManager = isManager
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(isLoading = false, error = result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }

    // ✅ FUNCTIONS TO MAKE BUTTONS WORK
    fun onRepayLoanClick() {
        _state.value = _state.value.copy(isRepayLoanDialogVisible = true)
    }

    fun onDismissRepayLoanDialog() {
        _state.value = _state.value.copy(isRepayLoanDialogVisible = false)
    }

    fun onRequestLoanClick() {
        _state.value = _state.value.copy(isRequestLoanDialogVisible = true)
    }

    fun onDismissRequestLoanDialog() {
        _state.value = _state.value.copy(isRequestLoanDialogVisible = false)
    }

    fun onLogoutClick() {
        viewModelScope.launch {
            authRepository.logout()
            _eventFlow.send(UiEvent.NavigateToLogin)
        }
    }

    sealed class UiEvent {
        object NavigateToLogin : UiEvent()
    }
}