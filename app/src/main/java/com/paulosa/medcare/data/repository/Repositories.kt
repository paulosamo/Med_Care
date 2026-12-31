package com.paulosa.medcare.data.repository

import com.paulosa.medcare.data.model.Appointment
import com.paulosa.medcare.data.model.AuthUser
import com.paulosa.medcare.data.model.Bill
import com.paulosa.medcare.data.model.Doctor
import com.paulosa.medcare.data.model.MedicalRecord
import com.paulosa.medcare.data.model.Medication
import com.paulosa.medcare.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val firebaseReady: Boolean
    val currentUser: StateFlow<AuthUser?>
    suspend fun signIn(email: String, password: String)
    suspend fun signUp(fullName: String, email: String, phone: String, password: String)
    suspend fun signInWithGoogle(idToken: String)
    suspend fun sendPasswordReset(email: String)
    fun signOut()
}

interface ProfileRepository {
    fun observeProfile(uid: String): Flow<UserProfile?>
    suspend fun getProfile(uid: String): UserProfile?
    suspend fun saveProfile(profile: UserProfile)
}

interface AppointmentRepository {
    fun observeAppointments(uid: String): Flow<List<Appointment>>
    suspend fun book(uid: String, appointment: Appointment): String
    suspend fun cancel(uid: String, appointmentId: String)
}

interface DoctorRepository {
    suspend fun getDoctors(): List<Doctor>
}

interface RecordRepository {
    fun observeRecords(uid: String): Flow<List<MedicalRecord>>
    suspend fun add(uid: String, record: MedicalRecord): String
    suspend fun delete(uid: String, recordId: String)
}

interface MedicationRepository {
    fun observeMedications(uid: String): Flow<List<Medication>>
    suspend fun save(uid: String, medication: Medication): String
    suspend fun delete(uid: String, medicationId: String)
    suspend fun markTaken(uid: String, medicationId: String, date: String)
}

interface BillingRepository {
    fun observeBills(uid: String): Flow<List<Bill>>
    suspend fun ensureDemoBills(uid: String)
    suspend fun recordDemoPayment(uid: String, billId: String)
}

interface ReminderScheduler {
    fun sync(medications: List<Medication>)
    fun cancelAll()
    fun rescheduleFromCache()
}
