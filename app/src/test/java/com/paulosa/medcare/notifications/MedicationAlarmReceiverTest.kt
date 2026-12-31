package com.paulosa.medcare.notifications

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.paulosa.medcare.data.model.ReminderSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MedicationAlarmReceiverTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        ReminderStore.storageContext(context)
            .getSharedPreferences(ReminderStore.PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        context.getSystemService(NotificationManager::class.java).cancelAll()
    }

    @Test
    fun onReceive_showsNotificationFromAlarmExtrasWithoutFirestore() {
        val spec = ReminderSpec("med-1", "Amoxicillin", "500 mg", "08:00")
        ReminderStore(context).save(listOf(spec))
        val intent = Intent(context, MedicationAlarmReceiver::class.java).apply {
            action = MedicationAlarmScheduler.ACTION_FIRE
            putExtra(MedicationAlarmScheduler.EXTRA_ID, spec.medicationId)
            putExtra(MedicationAlarmScheduler.EXTRA_NAME, spec.name)
            putExtra(MedicationAlarmScheduler.EXTRA_DOSAGE, spec.dosage)
            putExtra(MedicationAlarmScheduler.EXTRA_TIME, spec.time)
        }

        MedicationAlarmReceiver().onReceive(context, intent)

        val manager = context.getSystemService(NotificationManager::class.java)
        val posted = shadowOf(manager).allNotifications
        assertEquals(1, posted.size)
        assertEquals("Time for Amoxicillin", posted.first().extras.getString("android.title"))
        assertTrue(posted.first().extras.getString("android.text")!!.contains("500 mg"))
    }
}
