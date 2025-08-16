package com.chama.groupmoneymanager.data.local

import android.content.Context // ✅ THIS IMPORT WAS MISSING
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.auth0.android.jwt.JWT // ✅ THIS IMPORT WAS MISSING
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val tokenManager: TokenManager
) {

    /**
     * Gets the user ID from the stored JWT.
     * This is a suspend function to correctly get the token asynchronously.
     */
    suspend fun getUserId(): Long? {
        // Gets the token from TokenManager
        val token = tokenManager.getToken().firstOrNull() ?: return null

        return try {
            // Decodes the token and extracts the "userId" claim
            val jwt = JWT(token)
            jwt.getClaim("userId").asLong()
        } catch (e: Exception) {
            // If token is invalid or expired, return null
            null
        }
    }
}