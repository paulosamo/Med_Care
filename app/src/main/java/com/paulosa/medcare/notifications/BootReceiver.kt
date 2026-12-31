package com.paulosa.medcare.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val appContext = context.applicationContext ?: context
            NotificationHelper.createChannel(appContext)
            ReminderStore.migrateIfUserUnlocked(appContext)
            MedicationAlarmScheduler(appContext).rescheduleFromCache()
        }
    }
}
