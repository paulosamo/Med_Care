package com.paulosa.medcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulosa.medcare.data.model.MedicalRecord
import com.paulosa.medcare.data.repository.RecordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecordUiState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val records: List<MedicalRecord> = emptyList()
)

class RecordViewModel(
    private val uid: String,
    private val repository: RecordRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(RecordUiState())
    val uiState: StateFlow<RecordUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeRecords(uid)
                .catch { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "Could not load records.")
                    }
                }
                .collect { records ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = null,
                            records = records.sortedByDescending { record -> record.date }
                        )
                    }
                }
        }
    }

    fun add(title: String, type: String, date: String, details: String, doctorName: String) {
        if (title.isBlank() || date.isBlank()) {
            _uiState.update { it.copy(error = "Title and date are required.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null) }
            try {
                repository.add(
                    uid,
                    MedicalRecord(
                        title = title.trim(),
                        type = type,
                        date = date,
                        details = details.trim(),
                        doctorName = doctorName.trim()
                    )
                )
                _uiState.update { it.copy(saving = false) }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(saving = false, error = error.message ?: "Could not save record.")
                }
            }
        }
    }

    fun delete(recordId: String) {
        viewModelScope.launch {
            try {
                repository.delete(uid, recordId)
            } catch (error: Exception) {
                _uiState.update { it.copy(error = error.message ?: "Could not delete record.") }
            }
        }
    }
}
