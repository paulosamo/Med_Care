package com.paulosa.medcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulosa.medcare.data.model.Appointment
import com.paulosa.medcare.data.model.UserProfile
import com.paulosa.medcare.data.repository.AppointmentRepository
import com.paulosa.medcare.data.repository.ProfileRepository
import com.paulosa.medcare.ui.util.AppointmentTimes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val profile: UserProfile? = null,
    val nextAppointment: Appointment? = null
)

class HomeViewModel(
    private val uid: String,
    private val profiles: ProfileRepository,
    private val appointments: AppointmentRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                profiles.observeProfile(uid),
                appointments.observeAppointments(uid)
            ) { profile, list ->
                val next = list
                    .filter { AppointmentTimes.isUpcoming(it) }
                    .minByOrNull { AppointmentTimes.millis(it) ?: Long.MAX_VALUE }
                HomeUiState(loading = false, profile = profile, nextAppointment = next)
            }.catch { error ->
                emit(HomeUiState(loading = false, error = error.message ?: "Could not load home."))
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun retry() {
        _uiState.update { it.copy(loading = true, error = null) }
    }
}
