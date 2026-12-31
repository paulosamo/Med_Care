package com.paulosa.medcare.data.local

import android.content.Context

class OnboardingStore(context: Context) {
    private val prefs = context.getSharedPreferences("medcare_prefs", Context.MODE_PRIVATE)

    fun isComplete(): Boolean = prefs.getBoolean(KEY, false)

    fun markComplete() {
        prefs.edit().putBoolean(KEY, true).apply()
    }

    companion object {
        private const val KEY = "onboarding_complete"
    }
}
