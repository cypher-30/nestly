package com.chama.groupmoneymanager.ui.features.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chama.groupmoneymanager.core.util.Resource
import com.chama.groupmoneymanager.data.repository.AuthRepository
import com.chama.groupmoneymanager.data.repository.UserRepository
import com.chama.groupmoneymanager.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    authRepository: AuthRepository,
    private val userRepository: UserRepository // Add this
) : ViewModel() {

    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination

    init {
        viewModelScope.launch {
            val token = authRepository.getAuthToken().first()
            if (token.isNullOrEmpty()) {
                _startDestination.value = Screen.Login.route
            } else {
                // Check if the user is part of a nest
                when (val result = userRepository.getDashboard()) {
                    is Resource.Success -> {
                        // If dashboard is empty (no nest), go to Welcome. Otherwise, go Home.
                        if (result.data?.contributionStatus == null && result.data?.loanStatus == null) {
                            _startDestination.value = Screen.Welcome.route
                        } else {
                            _startDestination.value = Screen.Home.route
                        }
                    }
                    else -> {
                        // If there's an error fetching dashboard (e.g. user deleted), default to login
                        _startDestination.value = Screen.Login.route
                    }
                }
            }
        }
    }
}