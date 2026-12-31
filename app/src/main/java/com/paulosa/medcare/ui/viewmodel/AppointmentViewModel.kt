package com.paulosa.medcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulosa.medcare.data.model.Appointment
import com.paulosa.medcare.data.model.Doctor
import com.paulosa.medcare.data.repository.AppointmentRepository
import com.paulosa.medcare.data.repository.DoctorRepository
import com.paulosa.medcare.ui.util.AppointmentTimes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppointmentUiState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val upcoming: List<Appointment> = emptyList(),
    val past: List<Appointment> = emptyList(),
    val doctors: List<Doctor> = emptyList()
)

class AppointmentViewModel(
    private val uid: String,
    private val appointments: AppointmentRepository,
    private val doctors: DoctorRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AppointmentUiState())
    val uiState: StateFlow<AppointmentUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val doctorList = doctors.getDoctors()
                _uiState.update { it.copy(doctors = doctorList) }
            } catch (error: Exception) {
                _uiState.update { it.copy(error = error.message ?: "Could not load doctors.") }
            }
        }
        viewModelScope.launch {
            appointments.observeAppointments(uid)
                .catch { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "Could not load appointments.")
                    }
                }
                .collect { list ->
                    val now = System.currentTimeMillis()
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = null,
                            upcoming = list.filter { item -> AppointmentTimes.isUpcoming(item, now) }
                                .sortedBy { item -> AppointmentTimes.millis(item) ?: Long.MAX_VALUE },
                            past = list.filter { item -> AppointmentTimes.isPast(item, now) }
                                .sortedByDescending { item -> AppointmentTimes.millis(item) ?: 0L }
                        )
                    }
                }
        }
    }

    fun book(
        doctor: Doctor?,
        date: String,
        time: String,
        reason: String
    ) {
        if (doctor == null) {
            _uiState.update { it.copy(error = "Choose a doctor.") }
            return
        }
        if (date.isBlank() || time.isBlank()) {
            _uiState.update { it.copy(error = "Choose a date and time.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null, message = null) }
            try {
                appointments.book(
                    uid,
                    Appointment(
                        doctorId = doctor.id,
                        doctorName = doctor.name,
                        specialty = doctor.specialty,
                        hospital = doctor.hospital,
                        date = date,
                        time = time,
                        reason = reason.trim()
                    )
                )
                _uiState.update { it.copy(saving = false, message = "Appointment booked.") }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(saving = false, error = error.message ?: "Could not book appointment.")
                }
            }
        }
    }

    fun cancel(appointmentId: String) {
        viewModelScope.launch {
            try {
                appointments.cancel(uid, appointmentId)
                _uiState.update { it.copy(message = "Appointment cancelled.") }
            } catch (error: Exception) {
                _uiState.update { it.copy(error = error.message ?: "Could not cancel appointment.") }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null, error = null) }
    }
}
