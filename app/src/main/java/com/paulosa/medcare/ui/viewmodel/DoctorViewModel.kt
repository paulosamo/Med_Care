package com.paulosa.medcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulosa.medcare.data.model.Doctor
import com.paulosa.medcare.data.repository.DoctorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DoctorUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val query: String = "",
    val doctors: List<Doctor> = emptyList()
) {
    val visible: List<Doctor>
        get() = if (query.isBlank()) doctors else doctors.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.specialty.contains(query, ignoreCase = true) ||
                it.hospital.contains(query, ignoreCase = true)
        }
}

class DoctorViewModel(
    private val repository: DoctorRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DoctorUiState())
    val uiState: StateFlow<DoctorUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            try {
                val doctors = repository.getDoctors()
                _uiState.update { it.copy(loading = false, doctors = doctors) }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(loading = false, error = error.message ?: "Could not load doctors.")
                }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }
}
