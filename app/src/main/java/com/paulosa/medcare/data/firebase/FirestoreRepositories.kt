package com.paulosa.medcare.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.paulosa.medcare.data.model.Appointment
import com.paulosa.medcare.data.model.AppointmentStatus
import com.paulosa.medcare.data.model.Bill
import com.paulosa.medcare.data.model.BillStatus
import com.paulosa.medcare.data.model.Doctor
import com.paulosa.medcare.data.model.MedicalRecord
import com.paulosa.medcare.data.model.Medication
import com.paulosa.medcare.data.model.UserProfile
import com.paulosa.medcare.data.repository.AppointmentRepository
import com.paulosa.medcare.data.repository.BillingRepository
import com.paulosa.medcare.data.repository.DoctorRepository
import com.paulosa.medcare.data.repository.MedicationRepository
import com.paulosa.medcare.data.repository.ProfileRepository
import com.paulosa.medcare.data.repository.RecordRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreProfileRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ProfileRepository {
    override fun observeProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val registration: ListenerRegistration = db.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObject(UserProfile::class.java)?.copy(uid = uid))
            }
        awaitClose { registration.remove() }
    }

    override suspend fun getProfile(uid: String): UserProfile? {
        val snapshot = db.collection("users").document(uid).get().await()
        return snapshot.toObject(UserProfile::class.java)?.copy(uid = uid)
    }

    override suspend fun saveProfile(profile: UserProfile) {
        db.collection("users").document(profile.uid).set(profile, SetOptions.merge()).await()
    }
}

class FirestoreAppointmentRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AppointmentRepository {
    override fun observeAppointments(uid: String): Flow<List<Appointment>> = callbackFlow {
        val registration = userCollection(uid, "appointments")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(Appointment::class.java)?.copy(id = doc.id)
                }
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun book(uid: String, appointment: Appointment): String {
        val ref = userCollection(uid, "appointments").document()
        val stored = appointment.copy(
            id = ref.id,
            status = AppointmentStatus.UPCOMING,
            createdAt = System.currentTimeMillis()
        )
        ref.set(stored).await()
        return ref.id
    }

    override suspend fun cancel(uid: String, appointmentId: String) {
        userCollection(uid, "appointments").document(appointmentId)
            .update("status", AppointmentStatus.CANCELLED)
            .await()
    }

    private fun userCollection(uid: String, name: String) =
        db.collection("users").document(uid).collection(name)
}

class FirestoreDoctorRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val fallback: DoctorRepository
) : DoctorRepository {
    override suspend fun getDoctors(): List<Doctor> {
        return try {
            val snapshot = db.collection("doctors").get().await()
            val remote = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Doctor::class.java)?.copy(id = doc.id)
            }
            remote.ifEmpty { fallback.getDoctors() }
        } catch (_: Exception) {
            fallback.getDoctors()
        }
    }
}

class FirestoreRecordRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : RecordRepository {
    override fun observeRecords(uid: String): Flow<List<MedicalRecord>> = callbackFlow {
        val registration = db.collection("users").document(uid).collection("records")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(MedicalRecord::class.java)?.copy(id = doc.id)
                }
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun add(uid: String, record: MedicalRecord): String {
        val ref = db.collection("users").document(uid).collection("records").document()
        ref.set(record.copy(id = ref.id)).await()
        return ref.id
    }

    override suspend fun delete(uid: String, recordId: String) {
        db.collection("users").document(uid).collection("records").document(recordId).delete().await()
    }
}

class FirestoreMedicationRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : MedicationRepository {
    override fun observeMedications(uid: String): Flow<List<Medication>> = callbackFlow {
        val registration = db.collection("users").document(uid).collection("medications")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(Medication::class.java)?.copy(id = doc.id)
                }
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun save(uid: String, medication: Medication): String {
        val collection = db.collection("users").document(uid).collection("medications")
        val ref = if (medication.id.isBlank()) collection.document() else collection.document(medication.id)
        ref.set(medication.copy(id = ref.id)).await()
        return ref.id
    }

    override suspend fun delete(uid: String, medicationId: String) {
        db.collection("users").document(uid).collection("medications").document(medicationId).delete().await()
    }

    override suspend fun markTaken(uid: String, medicationId: String, date: String) {
        val ref = db.collection("users").document(uid).collection("medications").document(medicationId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(ref)
            val current = snapshot.toObject(Medication::class.java) ?: return@runTransaction
            val dates = (current.takenDates + date).distinct()
            transaction.update(ref, "takenDates", dates)
        }.await()
    }
}

class FirestoreBillingRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : BillingRepository {
    override fun observeBills(uid: String): Flow<List<Bill>> = callbackFlow {
        val registration = db.collection("users").document(uid).collection("bills")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(Bill::class.java)?.copy(id = doc.id)
                }
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun ensureDemoBills(uid: String) {
        val collection = db.collection("users").document(uid).collection("bills")
        val existing = collection.limit(1).get().await()
        if (!existing.isEmpty) return
        val now = System.currentTimeMillis()
        val samples = listOf(
            Bill(title = "Demo consultation", amountKes = 2000, createdAt = now, demo = true),
            Bill(title = "Demo lab test", amountKes = 3500, createdAt = now, demo = true),
            Bill(title = "Demo medication", amountKes = 1200, createdAt = now, demo = true)
        )
        samples.forEach { bill ->
            val ref = collection.document()
            ref.set(bill.copy(id = ref.id, status = BillStatus.UNPAID)).await()
        }
    }

    override suspend fun recordDemoPayment(uid: String, billId: String) {
        db.collection("users").document(uid).collection("bills").document(billId)
            .update("status", BillStatus.DEMO_PAID)
            .await()
    }
}
