package com.paulosa.medcare.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.paulosa.medcare.data.model.ReminderSpec

class MedicationAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != MedicationAlarmScheduler.ACTION_FIRE) return
        val appContext = context.applicationContext ?: context
        val spec = reminderFromIntent(intent) ?: reminderFromStore(appContext, intent) ?: return
        NotificationHelper.showMedicationReminder(
            context = appContext,
            notificationId = MedicationAlarmScheduler.requestCode(spec),
            medicine = spec.name.ifBlank { "your medicine" },
            dosage = spec.dosage
        )
        MedicationAlarmScheduler(appContext).schedule(spec)
    }

    private fun reminderFromIntent(intent: Intent): ReminderSpec? {
        val id = intent.getStringExtra(MedicationAlarmScheduler.EXTRA_ID).orEmpty()
        val time = intent.getStringExtra(MedicationAlarmScheduler.EXTRA_TIME).orEmpty()
        if (id.isBlank() || time.isBlank()) return null
        return ReminderSpec(
            medicationId = id,
            name = intent.getStringExtra(MedicationAlarmScheduler.EXTRA_NAME).orEmpty(),
            dosage = intent.getStringExtra(MedicationAlarmScheduler.EXTRA_DOSAGE).orEmpty(),
            time = time
        )
    }

    private fun reminderFromStore(context: Context, intent: Intent): ReminderSpec? {
        val id = intent.getStringExtra(MedicationAlarmScheduler.EXTRA_ID).orEmpty()
        val time = intent.getStringExtra(MedicationAlarmScheduler.EXTRA_TIME).orEmpty()
        return ReminderStore(context).load().firstOrNull { spec ->
            (id.isBlank() || spec.medicationId == id) && (time.isBlank() || spec.time == time)
        }
    }
}
