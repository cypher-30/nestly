package com.chama.groupmoneymanager.ui.features.auth.login

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chama.groupmoneymanager.core.util.Resource
import com.chama.groupmoneymanager.data.remote.AuthRequest
import com.chama.groupmoneymanager.data.repository.AuthRepository
import com.chama.groupmoneymanager.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginState(
    val phone: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = mutableStateOf(LoginState())
    val state: State<LoginState> = _state

    private val _eventFlow = Channel<UiEvent>()
    val eventFlow = _eventFlow.receiveAsFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EnteredPhone -> {
                _state.value = _state.value.copy(phone = event.value)
            }
            is LoginEvent.EnteredPassword -> {
                _state.value = _state.value.copy(password = event.value)
            }
            LoginEvent.Login -> {
                loginUser()
            }
        }
    }

    private fun loginUser() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val loginRequest = AuthRequest(
                phone = state.value.phone,
                password = state.value.password
            )

            when (val result = authRepository.loginUser(loginRequest)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(isLoading = false)

                    // Check if the user has a nest
                    when (val dashboardResult = userRepository.getDashboard()) {
                        is Resource.Success -> {
                            if (dashboardResult.data != null && (dashboardResult.data.contributionStatus != null || dashboardResult.data.loanStatus != null || dashboardResult.data.penaltyStatus != null)) {
                                _eventFlow.send(UiEvent.NavigateToHome)
                            } else {
                                _eventFlow.send(UiEvent.NavigateToWelcome)
                            }
                        }
                        is Resource.Error -> {
                            _eventFlow.send(UiEvent.NavigateToWelcome) // Default to welcome on error
                        }
                        is Resource.Loading -> {}
                    }
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(isLoading = false, error = result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }

    sealed class UiEvent {
        object NavigateToHome : UiEvent()
        object NavigateToWelcome : UiEvent()
    }
}