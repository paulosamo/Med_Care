package com.paulosa.medcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.paulosa.medcare.data.AppContainer
import com.paulosa.medcare.data.model.AuthUser

class MedCareViewModelFactory(
    private val container: AppContainer,
    private val user: AuthUser? = container.authRepository.currentUser.value
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val uid = user?.uid.orEmpty()
        val viewModel = when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(container.authRepository)
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(uid, container.profileRepository, container.appointmentRepository)
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(uid, user?.email, user?.displayName, container.profileRepository)
            modelClass.isAssignableFrom(AppointmentViewModel::class.java) ->
                AppointmentViewModel(uid, container.appointmentRepository, container.doctorRepository)
            modelClass.isAssignableFrom(DoctorViewModel::class.java) ->
                DoctorViewModel(container.doctorRepository)
            modelClass.isAssignableFrom(RecordViewModel::class.java) ->
                RecordViewModel(uid, container.recordRepository)
            modelClass.isAssignableFrom(MedicationViewModel::class.java) ->
                MedicationViewModel(uid, container.medicationRepository, container.reminderScheduler)
            modelClass.isAssignableFrom(BillingViewModel::class.java) ->
                BillingViewModel(uid, container.billingRepository)
            else -> throw IllegalArgumentException("Unknown ViewModel ${modelClass.name}")
        }
        return viewModel as T
    }
}
