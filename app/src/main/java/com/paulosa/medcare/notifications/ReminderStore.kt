package com.paulosa.medcare.notifications

import android.content.Context
import android.os.Build
import android.os.UserManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.paulosa.medcare.data.model.ReminderSpec

/**
 * Cached reminder schedule used to restore alarms after reboot, including Direct Boot.
 *
 * Device-protected storage is readable before the user unlocks the phone, so this store
 * keeps only what is needed to fire a reminder: medication id, name, dose, and time.
 */
class ReminderStore(
    context: Context,
    private val gson: Gson = Gson()
) {
    private val appContext = context.applicationContext ?: context

    init {
        // Migrate before opening device-protected prefs so moveSharedPreferencesFrom can succeed.
        migrateIfUserUnlocked(appContext)
    }

    private val prefs = storageContext(appContext).getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun save(reminders: List<ReminderSpec>) {
        // Persist only the fields required to show and reschedule a reminder.
        val minimal = reminders.map { spec ->
            ReminderSpec(
                medicationId = spec.medicationId,
                name = spec.name,
                dosage = spec.dosage,
                time = spec.time
            )
        }
        prefs.edit().putString(KEY, gson.toJson(minimal)).apply()
    }

    fun load(): List<ReminderSpec> {
        migrateFromCredentialStorageIfUnlocked()
        val json = prefs.getString(KEY, null) ?: return emptyList()
        val type = object : TypeToken<List<ReminderSpec>>() {}.type
        return gson.fromJson<List<ReminderSpec>>(json, type)
            ?.map { spec ->
                ReminderSpec(
                    medicationId = spec.medicationId.orEmpty(),
                    name = spec.name.orEmpty(),
                    dosage = spec.dosage.orEmpty(),
                    time = spec.time.orEmpty()
                )
            }
            ?.filter { it.medicationId.isNotBlank() && it.time.isNotBlank() }
            ?: emptyList()
    }

    fun clear() {
        prefs.edit().remove(KEY).apply()
    }

    private fun migrateFromCredentialStorageIfUnlocked() {
        migrateIfUserUnlocked(appContext)
    }

    companion object {
        const val PREFS = "medcare_reminders"
        private const val KEY = "scheduled"

        fun storageContext(context: Context): Context {
            // minSdk is 24, so device-protected storage is always available.
            // Keep a fallback in case a future build lowers minSdk below API 24.
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                context.createDeviceProtectedStorageContext()
            } else {
                context
            }
        }

        fun isUserUnlocked(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return true
            val userManager = context.getSystemService(UserManager::class.java) ?: return true
            return userManager.isUserUnlocked
        }

        /**
         * Moves the reminder cache out of credential-encrypted storage once, after unlock.
         * Direct Boot cannot read credential-encrypted prefs, so this is a no-op while locked.
         */
        fun migrateIfUserUnlocked(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
            val appContext = context.applicationContext ?: context
            if (!isUserUnlocked(appContext)) return

            val deviceContext = appContext.createDeviceProtectedStorageContext()
            val moved = deviceContext.moveSharedPreferencesFrom(appContext, PREFS)
            if (moved) return

            val devicePrefs = deviceContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (devicePrefs.contains(KEY)) return

            val credentialPrefs = try {
                appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            } catch (_: IllegalStateException) {
                return
            }
            val json = credentialPrefs.getString(KEY, null) ?: return
            devicePrefs.edit().putString(KEY, json).commit()
            credentialPrefs.edit().remove(KEY).commit()
        }
    }
}
