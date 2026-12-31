package com.paulosa.medcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulosa.medcare.data.model.AuthUser
import com.paulosa.medcare.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val user: AuthUser? = null,
    val firebaseReady: Boolean = true,
    val loading: Boolean = false,
    val error: String? = null,
    val info: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            user = authRepository.currentUser.value,
            firebaseReady = authRepository.firebaseReady
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                _uiState.update { it.copy(user = user) }
            }
        }
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "Enter your email and password.") }
            return
        }
        runAuth { authRepository.signIn(email, password) }
    }

    fun signUp(fullName: String, email: String, phone: String, password: String) {
        if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "Name, email, and password are required.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(error = "Password must be at least 6 characters.") }
            return
        }
        runAuth { authRepository.signUp(fullName, email, phone, password) }
    }

    fun signInWithGoogle(idToken: String) {
        runAuth { authRepository.signInWithGoogle(idToken) }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _uiState.update { it.copy(error = "Enter the email for your account.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null, info = null) }
            try {
                authRepository.sendPasswordReset(email)
                _uiState.update {
                    it.copy(loading = false, info = "Password reset email sent. Check your inbox.")
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(loading = false, error = error.message ?: "Could not send reset email.")
                }
            }
        }
    }

    fun signOut() {
        authRepository.signOut()
        _uiState.update { it.copy(user = null, error = null, info = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, info = null) }
    }

    fun showError(message: String) {
        _uiState.update { it.copy(loading = false, error = message) }
    }

    private fun runAuth(block: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null, info = null) }
            try {
                block()
                _uiState.update { it.copy(loading = false, user = authRepository.currentUser.value) }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(loading = false, error = error.message ?: "Authentication failed.")
                }
            }
        }
    }
}
