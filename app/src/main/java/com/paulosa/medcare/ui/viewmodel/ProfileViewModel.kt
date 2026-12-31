package com.paulosa.medcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulosa.medcare.data.model.UserProfile
import com.paulosa.medcare.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
    val profile: UserProfile = UserProfile()
)

class ProfileViewModel(
    private val uid: String,
    private val email: String?,
    private val displayName: String?,
    private val repository: ProfileRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        observe()
    }

    private fun observe() {
        viewModelScope.launch {
            repository.observeProfile(uid)
                .catch { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "Could not load profile.")
                    }
                }
                .collect { profile ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = null,
                            profile = profile ?: UserProfile(
                                uid = uid,
                                fullName = displayName.orEmpty(),
                                email = email.orEmpty()
                            )
                        )
                    }
                }
        }
    }

    fun save(profile: UserProfile) {
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null, saved = false) }
            try {
                repository.saveProfile(profile.copy(uid = uid, email = profile.email.ifBlank { email.orEmpty() }))
                _uiState.update { it.copy(saving = false, saved = true, profile = profile.copy(uid = uid)) }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(saving = false, error = error.message ?: "Could not save profile.")
                }
            }
        }
    }
}
