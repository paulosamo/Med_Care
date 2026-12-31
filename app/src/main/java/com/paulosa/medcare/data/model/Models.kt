package com.paulosa.medcare.data.model

data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?
)

data class UserProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val age: String = "",
    val bloodGroup: String = "",
    val emergencyContact: String = "",
    val allergies: String = "",
    val conditions: String = ""
)

data class Doctor(
    val id: String = "",
    val name: String = "",
    val specialty: String = "",
    val experience: String = "",
    val rating: Double = 0.0,
    val reviews: Int = 0,
    val hospital: String = "",
    val availability: String = "",
    val bio: String = ""
)

data class Appointment(
    val id: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val specialty: String = "",
    val hospital: String = "",
    val date: String = "",
    val time: String = "",
    val reason: String = "",
    val status: String = AppointmentStatus.UPCOMING,
    val createdAt: Long = 0L
)

object AppointmentStatus {
    const val UPCOMING = "upcoming"
    const val CANCELLED = "cancelled"
    const val COMPLETED = "completed"
}

data class MedicalRecord(
    val id: String = "",
    val title: String = "",
    val type: String = "visit",
    val date: String = "",
    val details: String = "",
    val doctorName: String = ""
)

data class Medication(
    val id: String = "",
    val name: String = "",
    val dosage: String = "",
    val frequency: String = "",
    val times: List<String> = emptyList(),
    val remainingDays: Int = 0,
    val notes: String = "",
    val reminderEnabled: Boolean = true,
    val takenDates: List<String> = emptyList()
)

data class Bill(
    val id: String = "",
    val title: String = "",
    val amountKes: Int = 0,
    val status: String = BillStatus.UNPAID,
    val createdAt: Long = 0L,
    val demo: Boolean = true
)

object BillStatus {
    const val UNPAID = "unpaid"
    const val DEMO_PAID = "demo_paid"
}

data class ReminderSpec(
    val medicationId: String,
    val name: String,
    val dosage: String,
    val time: String
)
