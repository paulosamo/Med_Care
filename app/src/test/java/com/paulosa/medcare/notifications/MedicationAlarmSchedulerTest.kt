package com.paulosa.medcare.notifications

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.paulosa.medcare.data.model.Medication
import com.paulosa.medcare.data.model.ReminderSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MedicationAlarmSchedulerTest {
    private lateinit var context: Context
    private lateinit var store: ReminderStore
    private lateinit var scheduler: MedicationAlarmScheduler

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        ReminderStore.storageContext(context)
            .getSharedPreferences(ReminderStore.PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        store = ReminderStore(context)
        store.clear()
        scheduler = MedicationAlarmScheduler(context, store)
    }

    @Test
    fun nextTriggerMillis_rollsToTomorrowWhenTimeHasPassed() {
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val trigger = MedicationAlarmScheduler.nextTriggerMillis("08:00", now)
        val calendar = Calendar.getInstance().apply { timeInMillis = trigger }

        assertEquals(8, calendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, calendar.get(Calendar.MINUTE))
        assertTrue(trigger > now)
    }

    @Test
    fun sync_persistsEnabledRemindersAndSchedulesAlarms() {
        scheduler.sync(
            listOf(
                Medication(
                    id = "med-1",
                    name = "Amoxicillin",
                    dosage = "500 mg",
                    times = listOf("08:00"),
                    reminderEnabled = true
                ),
                Medication(
                    id = "med-2",
                    name = "Vitamin D",
                    dosage = "1 tablet",
                    times = listOf("21:00"),
                    reminderEnabled = false
                )
            )
        )

        assertEquals(
            listOf(ReminderSpec("med-1", "Amoxicillin", "500 mg", "08:00")),
            store.load()
        )
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        assertEquals(1, shadowOf(alarmManager).scheduledAlarms.size)
    }

    @Test
    fun rescheduleFromCache_restoresAlarmsFromDeviceProtectedStore() {
        store.save(listOf(ReminderSpec("med-1", "Amoxicillin", "500 mg", "08:00")))

        scheduler.rescheduleFromCache()

        val alarmManager = context.getSystemService(AlarmManager::class.java)
        assertEquals(1, shadowOf(alarmManager).scheduledAlarms.size)
    }

    @Test
    fun bootReceiver_reschedulesCachedRemindersOnLockedBoot() {
        store.save(listOf(ReminderSpec("med-1", "Amoxicillin", "500 mg", "08:00")))

        BootReceiver().onReceive(context, Intent(Intent.ACTION_LOCKED_BOOT_COMPLETED))

        val alarmManager = context.getSystemService(AlarmManager::class.java)
        assertEquals(1, shadowOf(alarmManager).scheduledAlarms.size)
    }
}
