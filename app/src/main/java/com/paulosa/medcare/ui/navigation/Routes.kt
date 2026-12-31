package com.paulosa.medcare.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val HOME = "home"
    const val APPOINTMENTS = "appointments"
    const val DOCTORS = "doctors"
    const val MEDICATIONS = "medications"
    const val PROFILE = "profile"
    const val HEALTH_PROFILE = "health_profile"
    const val RECORDS = "records"
    const val BILLING = "billing"
    const val EMERGENCY = "emergency"
    const val BOOK = "book?doctorId={doctorId}"

    fun book(doctorId: String? = null): String =
        if (doctorId.isNullOrBlank()) "book?doctorId=" else "book?doctorId=$doctorId"

    val bottomBarRoutes = setOf(HOME, APPOINTMENTS, DOCTORS, MEDICATIONS, PROFILE)
}
