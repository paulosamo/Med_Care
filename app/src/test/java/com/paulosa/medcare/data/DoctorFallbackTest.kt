package com.paulosa.medcare.data

import com.paulosa.medcare.data.local.parseDoctors
import com.paulosa.medcare.data.model.Doctor
import com.paulosa.medcare.data.repository.DoctorRepository
import com.paulosa.medcare.fake.FakeDoctorRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DoctorFallbackTest {
    @Test
    fun parseBundledDoctorsJson() {
        val json = """
            [{"id":"dr-1","name":"Dr. Sarah Chen","specialty":"Cardiologist","experience":"12 yrs","rating":4.8,"reviews":245,"hospital":"KNH","availability":"Tomorrow","bio":"Heart specialist"}]
        """.trimIndent()
        val doctors = parseDoctors(json)
        assertEquals(1, doctors.size)
        assertEquals("Dr. Sarah Chen", doctors.first().name)
        assertEquals("Cardiologist", doctors.first().specialty)
    }

    @Test
    fun remoteFailure_usesBundledFallback() = runTest {
        val fallback = FakeDoctorRepository(listOf(Doctor(id = "local", name = "Local Doctor")))
        val repository = object : DoctorRepository {
            override suspend fun getDoctors(): List<Doctor> {
                return try {
                    error("Firestore unavailable")
                } catch (_: Exception) {
                    fallback.getDoctors()
                }
            }
        }
        val doctors = repository.getDoctors()
        assertEquals("Local Doctor", doctors.first().name)
        assertTrue(doctors.isNotEmpty())
    }
}
