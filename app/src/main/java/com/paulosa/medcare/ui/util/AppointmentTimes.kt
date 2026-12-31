package com.paulosa.medcare.ui.util

import com.paulosa.medcare.data.model.Appointment
import com.paulosa.medcare.data.model.AppointmentStatus
import java.text.SimpleDateFormat
import java.util.Locale

object AppointmentTimes {
    private val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    fun millis(appointment: Appointment): Long? {
        if (appointment.date.isBlank() || appointment.time.isBlank()) return null
        return try {
            formatter.parse("${appointment.date} ${appointment.time}")?.time
        } catch (_: Exception) {
            null
        }
    }

    fun isUpcoming(appointment: Appointment, now: Long = System.currentTimeMillis()): Boolean {
        if (appointment.status == AppointmentStatus.CANCELLED) return false
        val at = millis(appointment) ?: return appointment.status == AppointmentStatus.UPCOMING
        return at >= now && appointment.status != AppointmentStatus.COMPLETED
    }

    fun isPast(appointment: Appointment, now: Long = System.currentTimeMillis()): Boolean {
        return !isUpcoming(appointment, now)
    }
}
