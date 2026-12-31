package com.paulosa.medcare.notifications

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.gson.Gson
import com.paulosa.medcare.data.model.ReminderSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReminderStoreTest {
    private lateinit var context: Context
    private val reminder = ReminderSpec(
        medicationId = "med-1",
        name = "Amoxicillin",
        dosage = "500 mg",
        time = "08:00"
    )

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        ReminderStore.storageContext(context)
            .getSharedPreferences(ReminderStore.PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        context.getSharedPreferences(ReminderStore.PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun saveAndLoad_roundTripMinimalReminderFields() {
        val store = ReminderStore(context)
        store.save(listOf(reminder))

        assertEquals(listOf(reminder), store.load())
    }

    @Test
    fun save_writesDeviceProtectedStorageOnly() {
        ReminderStore(context).save(listOf(reminder))

        val deviceJson = ReminderStore.storageContext(context)
            .getSharedPreferences(ReminderStore.PREFS, Context.MODE_PRIVATE)
            .getString("scheduled", null)
        val credentialJson = context
            .getSharedPreferences(ReminderStore.PREFS, Context.MODE_PRIVATE)
            .getString("scheduled", null)

        assertTrue(deviceJson!!.contains("Amoxicillin"))
        assertTrue(deviceJson.contains("500 mg"))
        assertTrue(deviceJson.contains("08:00"))
        assertTrue(deviceJson.contains("med-1"))
        assertEquals(null, credentialJson)
    }

    @Test
    fun migrate_movesCredentialEncryptedScheduleOnce() {
        val json = Gson().toJson(listOf(reminder))
        context.getSharedPreferences(ReminderStore.PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("scheduled", json)
            .commit()

        val store = ReminderStore(context)

        assertEquals(listOf(reminder), store.load())
        assertFalse(
            context.getSharedPreferences(ReminderStore.PREFS, Context.MODE_PRIVATE)
                .contains("scheduled")
        )
        assertTrue(
            ReminderStore.storageContext(context)
                .getSharedPreferences(ReminderStore.PREFS, Context.MODE_PRIVATE)
                .contains("scheduled")
        )
    }

    @Test
    fun clear_removesCachedSchedule() {
        val store = ReminderStore(context)
        store.save(listOf(reminder))
        store.clear()

        assertEquals(emptyList<ReminderSpec>(), store.load())
    }
}
