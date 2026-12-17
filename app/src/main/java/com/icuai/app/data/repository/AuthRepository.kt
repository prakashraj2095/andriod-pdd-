package com.icuai.app.data.repository

import com.icuai.app.data.models.UserProfile
import kotlinx.coroutines.flow.StateFlow

sealed interface AuthSessionState {
    data object Checking : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class Authenticated(
        val uid: String,
        val email: String,
        val profile: UserProfile?,
        val isProfileIncomplete: Boolean = false
    ) : AuthSessionState
}

sealed interface AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>
    data class Error(val message: String, val code: String? = null) : AuthResult<Nothing>
}

/**
 * Contract for authentication and user profile operations.
 */
interface AuthRepository {
    val sessionState: StateFlow<AuthSessionState>
    val isFirebaseConfigured: Boolean

    suspend fun login(email: String, password: String): AuthResult<UserProfile?>
    suspend fun register(fullName: String, email: String, password: String): AuthResult<UserProfile>
    suspend fun sendPasswordReset(email: String): AuthResult<Unit>
    suspend fun refreshUserProfile(): AuthResult<UserProfile?>
    suspend fun logout()
}
