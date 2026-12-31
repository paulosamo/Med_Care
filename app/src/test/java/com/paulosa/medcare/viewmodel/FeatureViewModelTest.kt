package com.paulosa.medcare.viewmodel

import com.paulosa.medcare.MainDispatcherRule
import com.paulosa.medcare.data.model.Appointment
import com.paulosa.medcare.data.model.Doctor
import com.paulosa.medcare.data.model.UserProfile
import com.paulosa.medcare.fake.FakeAppointmentRepository
import com.paulosa.medcare.fake.FakeBillingRepository
import com.paulosa.medcare.fake.FakeDoctorRepository
import com.paulosa.medcare.fake.FakeMedicationRepository
import com.paulosa.medcare.fake.FakeProfileRepository
import com.paulosa.medcare.fake.FakeRecordRepository
import com.paulosa.medcare.fake.FakeReminderScheduler
import com.paulosa.medcare.ui.util.AppointmentTimes
import com.paulosa.medcare.ui.viewmodel.AppointmentViewModel
import com.paulosa.medcare.ui.viewmodel.BillingViewModel
import com.paulosa.medcare.ui.viewmodel.DoctorViewModel
import com.paulosa.medcare.ui.viewmodel.MedicationViewModel
import com.paulosa.medcare.ui.viewmodel.ProfileViewModel
import com.paulosa.medcare.ui.viewmodel.RecordViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeatureViewModelTest {
    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun profileSave_persistsEdits() = runTest(dispatcherRule.dispatcher) {
        val repo = FakeProfileRepository()
        val vm = ProfileViewModel("user-1", "paul@example.com", "Paul", repo)
        advanceUntilIdle()
        vm.save(UserProfile(fullName = "Paul Osamo", bloodGroup = "O+", phone = "0700"))
        advanceUntilIdle()
        assertEquals("O+", repo.getProfile("user-1")?.bloodGroup)
        assertTrue(vm.uiState.value.saved)
    }

    @Test
    fun appointmentBookAndCancel() = runTest(dispatcherRule.dispatcher) {
        val appointments = FakeAppointmentRepository()
        val doctors = FakeDoctorRepository()
        val vm = AppointmentViewModel("user-1", appointments, doctors)
        advanceUntilIdle()
        val doctor = Doctor(id = "dr-1", name = "Dr. James Mwangi", specialty = "GP", hospital = "Nairobi Hospital")
        vm.book(doctor, "2099-01-15", "10:30", "Checkup")
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.upcoming.size)
        val id = vm.uiState.value.upcoming.first().id
        vm.cancel(id)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.upcoming.isEmpty())
        assertEquals("cancelled", vm.uiState.value.past.first().status)
    }

    @Test
    fun appointmentTimes_splitUpcomingAndPast() {
        val upcoming = Appointment(date = "2099-01-01", time = "09:00", status = "upcoming")
        val past = Appointment(date = "2020-01-01", time = "09:00", status = "upcoming")
        assertTrue(AppointmentTimes.isUpcoming(upcoming))
        assertTrue(AppointmentTimes.isPast(past))
        assertFalse(AppointmentTimes.isUpcoming(upcoming.copy(status = "cancelled")))
    }

    @Test
    fun medicationSave_syncsReminders() = runTest(dispatcherRule.dispatcher) {
        val repo = FakeMedicationRepository()
        val scheduler = FakeReminderScheduler()
        val vm = MedicationViewModel("user-1", repo, scheduler)
        advanceUntilIdle()
        vm.save("Amoxicillin", "500mg", "Daily", "08:00", 7, "")
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.medications.size)
        assertEquals("Amoxicillin", scheduler.lastSynced.first().name)
    }

    @Test
    fun recordsAddAndDelete() = runTest(dispatcherRule.dispatcher) {
        val repo = FakeRecordRepository()
        val vm = RecordViewModel("user-1", repo)
        advanceUntilIdle()
        vm.add("Blood test", "lab", "2026-05-15", "Normal", "Dr. Chen")
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.records.size)
        vm.delete(vm.uiState.value.records.first().id)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.records.isEmpty())
    }

    @Test
    fun doctorsFilterByQuery() = runTest(dispatcherRule.dispatcher) {
        val vm = DoctorViewModel(
            FakeDoctorRepository(
                listOf(
                    Doctor(id = "1", name = "Dr. Sarah Chen", specialty = "Cardiologist"),
                    Doctor(id = "2", name = "Dr. James Mwangi", specialty = "General Physician")
                )
            )
        )
        advanceUntilIdle()
        vm.onQueryChange("cardio")
        assertEquals(1, vm.uiState.value.visible.size)
        assertEquals("Dr. Sarah Chen", vm.uiState.value.visible.first().name)
    }

    @Test
    fun billingDemoPayment_doesNotClaimRealCharge() = runTest(dispatcherRule.dispatcher) {
        val repo = FakeBillingRepository()
        val vm = BillingViewModel("user-1", repo)
        advanceUntilIdle()
        val billId = vm.uiState.value.bills.first().id
        vm.recordDemoPayment(billId)
        advanceUntilIdle()
        assertEquals("demo_paid", vm.uiState.value.bills.first().status)
        assertTrue(vm.uiState.value.message!!.contains("No money was charged"))
    }
}
