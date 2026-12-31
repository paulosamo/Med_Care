package com.paulosa.medcare.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.paulosa.medcare.data.model.Medication
import com.paulosa.medcare.data.model.ReminderSpec
import com.paulosa.medcare.data.repository.ReminderScheduler
import java.util.Calendar

class MedicationAlarmScheduler(
    context: Context,
    private val store: ReminderStore = ReminderStore(context)
) : ReminderScheduler {
    private val context = context.applicationContext ?: context

    override fun sync(medications: List<Medication>) {
        cancelAll()
        val reminders = medications
            .filter { it.reminderEnabled }
            .flatMap { medication ->
                medication.times.filter { it.isNotBlank() }.map { time ->
                    ReminderSpec(
                        medicationId = medication.id,
                        name = medication.name,
                        dosage = medication.dosage,
                        time = time
                    )
                }
            }
        store.save(reminders)
        reminders.forEach { schedule(it) }
    }

    override fun cancelAll() {
        store.load().forEach { cancel(it) }
        store.clear()
    }

    override fun rescheduleFromCache() {
        store.load().forEach { schedule(it) }
    }

    fun schedule(spec: ReminderSpec) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = nextTriggerMillis(spec.time)
        val pending = pendingIntent(spec)
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    private fun cancel(spec: ReminderSpec) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(spec))
    }

    private fun pendingIntent(spec: ReminderSpec): PendingIntent {
        val intent = Intent(context, MedicationAlarmReceiver::class.java).apply {
            action = ACTION_FIRE
            putExtra(EXTRA_ID, spec.medicationId)
            putExtra(EXTRA_NAME, spec.name)
            putExtra(EXTRA_DOSAGE, spec.dosage)
            putExtra(EXTRA_TIME, spec.time)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode(spec),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_FIRE = "com.paulosa.medcare.MEDICATION_REMINDER"
        const val EXTRA_ID = "medication_id"
        const val EXTRA_NAME = "medication_name"
        const val EXTRA_DOSAGE = "medication_dosage"
        const val EXTRA_TIME = "medication_time"

        fun requestCode(spec: ReminderSpec): Int =
            (spec.medicationId + "|" + spec.time).hashCode()

        fun nextTriggerMillis(time: String, now: Long = System.currentTimeMillis()): Long {
            val parts = time.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: 8
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val calendar = Calendar.getInstance().apply {
                timeInMillis = now
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (calendar.timeInMillis <= now) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            return calendar.timeInMillis
        }
    }
}
