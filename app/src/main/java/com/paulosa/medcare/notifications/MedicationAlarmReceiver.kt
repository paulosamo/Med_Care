package com.paulosa.medcare.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.paulosa.medcare.data.model.ReminderSpec

class MedicationAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != MedicationAlarmScheduler.ACTION_FIRE) return
        val id = intent.getStringExtra(MedicationAlarmScheduler.EXTRA_ID).orEmpty()
        val name = intent.getStringExtra(MedicationAlarmScheduler.EXTRA_NAME).orEmpty()
        val dosage = intent.getStringExtra(MedicationAlarmScheduler.EXTRA_DOSAGE).orEmpty()
        val time = intent.getStringExtra(MedicationAlarmScheduler.EXTRA_TIME).orEmpty()
        val spec = ReminderSpec(id, name, dosage, time)
        NotificationHelper.showMedicationReminder(
            context = context,
            notificationId = MedicationAlarmScheduler.requestCode(spec),
            medicine = name.ifBlank { "your medicine" },
            dosage = dosage
        )
        MedicationAlarmScheduler(context).schedule(spec)
    }
}
