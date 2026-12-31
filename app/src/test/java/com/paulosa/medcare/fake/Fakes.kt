package com.paulosa.medcare.fake

import android.app.Application
import com.paulosa.medcare.data.AppContainer
import com.paulosa.medcare.data.model.Appointment
import com.paulosa.medcare.data.model.AuthUser
import com.paulosa.medcare.data.model.Bill
import com.paulosa.medcare.data.model.BillStatus
import com.paulosa.medcare.data.model.Doctor
import com.paulosa.medcare.data.model.MedicalRecord
import com.paulosa.medcare.data.model.Medication
import com.paulosa.medcare.data.model.UserProfile
import com.paulosa.medcare.data.repository.AppointmentRepository
import com.paulosa.medcare.data.repository.AuthRepository
import com.paulosa.medcare.data.repository.BillingRepository
import com.paulosa.medcare.data.repository.DoctorRepository
import com.paulosa.medcare.data.repository.MedicationRepository
import com.paulosa.medcare.data.repository.ProfileRepository
import com.paulosa.medcare.data.repository.RecordRepository
import com.paulosa.medcare.data.repository.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FakeAuthRepository(
    initial: AuthUser? = null,
    override val firebaseReady: Boolean = true
) : AuthRepository {
    private val _currentUser = MutableStateFlow(initial)
    override val currentUser: StateFlow<AuthUser?> = _currentUser
    var lastResetEmail: String? = null
    var failNext: String? = null

    override suspend fun signIn(email: String, password: String) {
        failNext?.let { failNext = null; error(it) }
        _currentUser.value = AuthUser(uid = "user-1", email = email, displayName = "Paul")
    }

    override suspend fun signUp(fullName: String, email: String, phone: String, password: String) {
        failNext?.let { failNext = null; error(it) }
        _currentUser.value = AuthUser(uid = "user-1", email = email, displayName = fullName)
    }

    override suspend fun signInWithGoogle(idToken: String) {
        failNext?.let { failNext = null; error(it) }
        _currentUser.value = AuthUser(uid = "google-1", email = "google@example.com", displayName = "Google User")
    }

    override suspend fun sendPasswordReset(email: String) {
        failNext?.let { failNext = null; error(it) }
        lastResetEmail = email
    }

    override fun signOut() {
        _currentUser.value = null
    }
}

class FakeProfileRepository : ProfileRepository {
    private val profiles = MutableStateFlow<Map<String, UserProfile>>(emptyMap())
    override fun observeProfile(uid: String): Flow<UserProfile?> = profiles.map { it[uid] }
    override suspend fun getProfile(uid: String): UserProfile? = profiles.value[uid]
    override suspend fun saveProfile(profile: UserProfile) {
        profiles.value = profiles.value + (profile.uid to profile)
    }
}

class FakeAppointmentRepository : AppointmentRepository {
    private val data = MutableStateFlow<Map<String, List<Appointment>>>(emptyMap())
    override fun observeAppointments(uid: String): Flow<List<Appointment>> = data.map { it[uid].orEmpty() }
    override suspend fun book(uid: String, appointment: Appointment): String {
        val id = UUID.randomUUID().toString()
        val stored = appointment.copy(id = id)
        data.value = data.value + (uid to (data.value[uid].orEmpty() + stored))
        return id
    }
    override suspend fun cancel(uid: String, appointmentId: String) {
        val updated = data.value[uid].orEmpty().map {
            if (it.id == appointmentId) it.copy(status = "cancelled") else it
        }
        data.value = data.value + (uid to updated)
    }
}

class FakeDoctorRepository(
    private val doctors: List<Doctor> = listOf(
        Doctor(id = "dr-1", name = "Dr. James Mwangi", specialty = "General Physician", hospital = "Nairobi Hospital")
    )
) : DoctorRepository {
    override suspend fun getDoctors(): List<Doctor> = doctors
}

class FakeRecordRepository : RecordRepository {
    private val data = MutableStateFlow<Map<String, List<MedicalRecord>>>(emptyMap())
    override fun observeRecords(uid: String): Flow<List<MedicalRecord>> = data.map { it[uid].orEmpty() }
    override suspend fun add(uid: String, record: MedicalRecord): String {
        val id = UUID.randomUUID().toString()
        data.value = data.value + (uid to (data.value[uid].orEmpty() + record.copy(id = id)))
        return id
    }
    override suspend fun delete(uid: String, recordId: String) {
        data.value = data.value + (uid to data.value[uid].orEmpty().filterNot { it.id == recordId })
    }
}

class FakeMedicationRepository : MedicationRepository {
    private val data = MutableStateFlow<Map<String, List<Medication>>>(emptyMap())
    override fun observeMedications(uid: String): Flow<List<Medication>> = data.map { it[uid].orEmpty() }
    override suspend fun save(uid: String, medication: Medication): String {
        val id = medication.id.ifBlank { UUID.randomUUID().toString() }
        val stored = medication.copy(id = id)
        val current = data.value[uid].orEmpty().filterNot { it.id == id } + stored
        data.value = data.value + (uid to current)
        return id
    }
    override suspend fun delete(uid: String, medicationId: String) {
        data.value = data.value + (uid to data.value[uid].orEmpty().filterNot { it.id == medicationId })
    }
    override suspend fun markTaken(uid: String, medicationId: String, date: String) {
        val updated = data.value[uid].orEmpty().map {
            if (it.id == medicationId) it.copy(takenDates = (it.takenDates + date).distinct()) else it
        }
        data.value = data.value + (uid to updated)
    }
}

class FakeBillingRepository : BillingRepository {
    private val data = MutableStateFlow<Map<String, List<Bill>>>(emptyMap())
    override fun observeBills(uid: String): Flow<List<Bill>> = data.map { it[uid].orEmpty() }
    override suspend fun ensureDemoBills(uid: String) {
        if (data.value[uid].isNullOrEmpty()) {
            data.value = data.value + (uid to listOf(
                Bill(id = "b1", title = "Demo consultation", amountKes = 2000, demo = true)
            ))
        }
    }
    override suspend fun recordDemoPayment(uid: String, billId: String) {
        val updated = data.value[uid].orEmpty().map {
            if (it.id == billId) it.copy(status = BillStatus.DEMO_PAID) else it
        }
        data.value = data.value + (uid to updated)
    }
}

class FakeReminderScheduler : ReminderScheduler {
    var lastSynced: List<Medication> = emptyList()
    var cancelled = false
    override fun sync(medications: List<Medication>) {
        lastSynced = medications
    }
    override fun cancelAll() {
        cancelled = true
        lastSynced = emptyList()
    }
    override fun rescheduleFromCache() = Unit
}

class FakeAppContainer(
    application: Application,
    signedIn: Boolean = false
) : AppContainer(application) {
    private val fakeAuth = FakeAuthRepository(
        initial = if (signedIn) AuthUser("user-1", "paul@example.com", "Paul Osamo") else null
    )
    override val authRepository: AuthRepository = fakeAuth
    override val profileRepository: ProfileRepository = FakeProfileRepository()
    override val appointmentRepository: AppointmentRepository = FakeAppointmentRepository()
    override val doctorRepository: DoctorRepository = FakeDoctorRepository()
    override val recordRepository: RecordRepository = FakeRecordRepository()
    override val medicationRepository: MedicationRepository = FakeMedicationRepository()
    override val billingRepository: BillingRepository = FakeBillingRepository()
    override val reminderScheduler: ReminderScheduler = FakeReminderScheduler()
}
