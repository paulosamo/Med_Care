package com.paulosa.medcare.data.firebase

import com.paulosa.medcare.data.model.Appointment
import com.paulosa.medcare.data.model.AuthUser
import com.paulosa.medcare.data.model.Bill
import com.paulosa.medcare.data.model.MedicalRecord
import com.paulosa.medcare.data.model.Medication
import com.paulosa.medcare.data.model.UserProfile
import com.paulosa.medcare.data.repository.AppointmentRepository
import com.paulosa.medcare.data.repository.AuthRepository
import com.paulosa.medcare.data.repository.BillingRepository
import com.paulosa.medcare.data.repository.MedicationRepository
import com.paulosa.medcare.data.repository.ProfileRepository
import com.paulosa.medcare.data.repository.RecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow

const val FIREBASE_SETUP_MESSAGE =
    "Firebase is not configured. Add app/google-services.json, then rebuild the app."

class UnavailableAuthRepository : AuthRepository {
    override val firebaseReady: Boolean = false
    override val currentUser: StateFlow<AuthUser?> = MutableStateFlow(null)
    override suspend fun signIn(email: String, password: String) = unavailable()
    override suspend fun signUp(fullName: String, email: String, phone: String, password: String) = unavailable()
    override suspend fun signInWithGoogle(idToken: String) = unavailable()
    override suspend fun sendPasswordReset(email: String) = unavailable()
    override fun signOut() = Unit
    private fun unavailable(): Nothing = error(FIREBASE_SETUP_MESSAGE)
}

class UnavailableProfileRepository : ProfileRepository {
    override fun observeProfile(uid: String): Flow<UserProfile?> = flow { throw IllegalStateException(FIREBASE_SETUP_MESSAGE) }
    override suspend fun getProfile(uid: String): UserProfile? = error(FIREBASE_SETUP_MESSAGE)
    override suspend fun saveProfile(profile: UserProfile) = error(FIREBASE_SETUP_MESSAGE)
}

class UnavailableAppointmentRepository : AppointmentRepository {
    override fun observeAppointments(uid: String): Flow<List<Appointment>> = flow { throw IllegalStateException(FIREBASE_SETUP_MESSAGE) }
    override suspend fun book(uid: String, appointment: Appointment): String = error(FIREBASE_SETUP_MESSAGE)
    override suspend fun cancel(uid: String, appointmentId: String) = error(FIREBASE_SETUP_MESSAGE)
}

class UnavailableRecordRepository : RecordRepository {
    override fun observeRecords(uid: String): Flow<List<MedicalRecord>> = flow { throw IllegalStateException(FIREBASE_SETUP_MESSAGE) }
    override suspend fun add(uid: String, record: MedicalRecord): String = error(FIREBASE_SETUP_MESSAGE)
    override suspend fun delete(uid: String, recordId: String) = error(FIREBASE_SETUP_MESSAGE)
}

class UnavailableMedicationRepository : MedicationRepository {
    override fun observeMedications(uid: String): Flow<List<Medication>> = flow { throw IllegalStateException(FIREBASE_SETUP_MESSAGE) }
    override suspend fun save(uid: String, medication: Medication): String = error(FIREBASE_SETUP_MESSAGE)
    override suspend fun delete(uid: String, medicationId: String) = error(FIREBASE_SETUP_MESSAGE)
    override suspend fun markTaken(uid: String, medicationId: String, date: String) = error(FIREBASE_SETUP_MESSAGE)
}

class UnavailableBillingRepository : BillingRepository {
    override fun observeBills(uid: String): Flow<List<Bill>> = flow { throw IllegalStateException(FIREBASE_SETUP_MESSAGE) }
    override suspend fun ensureDemoBills(uid: String) = error(FIREBASE_SETUP_MESSAGE)
    override suspend fun recordDemoPayment(uid: String, billId: String) = error(FIREBASE_SETUP_MESSAGE)
}
