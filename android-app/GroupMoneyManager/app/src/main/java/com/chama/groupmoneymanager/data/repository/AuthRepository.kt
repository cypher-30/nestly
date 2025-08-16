package com.chama.groupmoneymanager.data.repository

import com.chama.groupmoneymanager.core.util.Resource
import com.chama.groupmoneymanager.data.remote.AuthRequest
import com.chama.groupmoneymanager.data.remote.AuthResponse
import com.chama.groupmoneymanager.data.remote.RegisterRequest
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun registerUser(request: RegisterRequest): Resource<AuthResponse>
    suspend fun loginUser(request: AuthRequest): Resource<AuthResponse>

    // ✅ CORRECTED: This must be a suspend function
    suspend fun logout()

    // ✅ CORRECTED: This should return a Flow to be observed
    fun getAuthToken(): Flow<String?>
}