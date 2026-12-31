package com.paulosa.medcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulosa.medcare.data.model.Medication
import com.paulosa.medcare.data.repository.MedicationRepository
import com.paulosa.medcare.data.repository.ReminderScheduler
import com.paulosa.medcare.ui.util.DateFormats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MedicationUiState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val medications: List<Medication> = emptyList()
)

class MedicationViewModel(
    private val uid: String,
    private val repository: MedicationRepository,
    private val scheduler: ReminderScheduler
) : ViewModel() {
    private val _uiState = MutableStateFlow(MedicationUiState())
    val uiState: StateFlow<MedicationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeMedications(uid)
                .catch { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "Could not load medications.")
                    }
                }
                .collect { medications ->
                    scheduler.sync(medications)
                    _uiState.update {
                        it.copy(loading = false, error = null, medications = medications)
                    }
                }
        }
    }

    fun save(
        name: String,
        dosage: String,
        frequency: String,
        time: String,
        remainingDays: Int,
        notes: String
    ) {
        if (name.isBlank() || dosage.isBlank() || time.isBlank()) {
            _uiState.update { it.copy(error = "Name, dosage, and reminder time are required.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null) }
            try {
                repository.save(
                    uid,
                    Medication(
                        name = name.trim(),
                        dosage = dosage.trim(),
                        frequency = frequency.trim().ifBlank { "Daily" },
                        times = listOf(time),
                        remainingDays = remainingDays,
                        notes = notes.trim(),
                        reminderEnabled = true
                    )
                )
                _uiState.update { it.copy(saving = false) }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(saving = false, error = error.message ?: "Could not save medication.")
                }
            }
        }
    }

    fun markTaken(medicationId: String) {
        viewModelScope.launch {
            try {
                repository.markTaken(uid, medicationId, DateFormats.today())
            } catch (error: Exception) {
                _uiState.update { it.copy(error = error.message ?: "Could not update medication.") }
            }
        }
    }

    fun delete(medicationId: String) {
        viewModelScope.launch {
            try {
                repository.delete(uid, medicationId)
            } catch (error: Exception) {
                _uiState.update { it.copy(error = error.message ?: "Could not delete medication.") }
            }
        }
    }
}
