package com.paulosa.medcare.data

import android.app.Application
import com.paulosa.medcare.data.firebase.FirebaseAuthRepository
import com.paulosa.medcare.data.firebase.FirebaseInitializer
import com.paulosa.medcare.data.firebase.FirestoreAppointmentRepository
import com.paulosa.medcare.data.firebase.FirestoreBillingRepository
import com.paulosa.medcare.data.firebase.FirestoreDoctorRepository
import com.paulosa.medcare.data.firebase.FirestoreMedicationRepository
import com.paulosa.medcare.data.firebase.FirestoreProfileRepository
import com.paulosa.medcare.data.firebase.FirestoreRecordRepository
import com.paulosa.medcare.data.firebase.UnavailableAppointmentRepository
import com.paulosa.medcare.data.firebase.UnavailableAuthRepository
import com.paulosa.medcare.data.firebase.UnavailableBillingRepository
import com.paulosa.medcare.data.firebase.UnavailableMedicationRepository
import com.paulosa.medcare.data.firebase.UnavailableProfileRepository
import com.paulosa.medcare.data.firebase.UnavailableRecordRepository
import com.paulosa.medcare.data.local.AssetDoctorRepository
import com.paulosa.medcare.data.local.OnboardingStore
import com.paulosa.medcare.data.repository.AppointmentRepository
import com.paulosa.medcare.data.repository.AuthRepository
import com.paulosa.medcare.data.repository.BillingRepository
import com.paulosa.medcare.data.repository.DoctorRepository
import com.paulosa.medcare.data.repository.MedicationRepository
import com.paulosa.medcare.data.repository.ProfileRepository
import com.paulosa.medcare.data.repository.RecordRepository
import com.paulosa.medcare.data.repository.ReminderScheduler
import com.paulosa.medcare.notifications.MedicationAlarmScheduler

open class AppContainer(application: Application) {
    val onboardingStore = OnboardingStore(application)
    val firebaseReady: Boolean = FirebaseInitializer.ready

    private val assetDoctors: DoctorRepository = AssetDoctorRepository(application)

    open val profileRepository: ProfileRepository =
        if (firebaseReady) FirestoreProfileRepository() else UnavailableProfileRepository()

    open val authRepository: AuthRepository =
        if (firebaseReady) FirebaseAuthRepository(profiles = profileRepository) else UnavailableAuthRepository()

    open val appointmentRepository: AppointmentRepository =
        if (firebaseReady) FirestoreAppointmentRepository() else UnavailableAppointmentRepository()

    open val doctorRepository: DoctorRepository =
        if (firebaseReady) FirestoreDoctorRepository(fallback = assetDoctors) else assetDoctors

    open val recordRepository: RecordRepository =
        if (firebaseReady) FirestoreRecordRepository() else UnavailableRecordRepository()

    open val medicationRepository: MedicationRepository =
        if (firebaseReady) FirestoreMedicationRepository() else UnavailableMedicationRepository()

    open val billingRepository: BillingRepository =
        if (firebaseReady) FirestoreBillingRepository() else UnavailableBillingRepository()

    open val reminderScheduler: ReminderScheduler = MedicationAlarmScheduler(application)
}
