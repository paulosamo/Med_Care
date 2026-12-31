package com.paulosa.medcare

import android.app.Application
import com.paulosa.medcare.data.AppContainer
import com.paulosa.medcare.data.firebase.FirebaseInitializer
import com.paulosa.medcare.notifications.NotificationHelper
import com.paulosa.medcare.notifications.ReminderStore

class MedCareApplication : Application() {
    @Volatile
    private var containerOrNull: AppContainer? = null

    val container: AppContainer
        get() = containerOrNull
            ?: error("AppContainer is unavailable until the user unlocks the device.")

    override fun onCreate() {
        super.onCreate()
        // Channel creation and reminder cache migration must work during Direct Boot.
        NotificationHelper.createChannel(this)
        ReminderStore.migrateIfUserUnlocked(this)
        initializeAfterUnlock()
    }

    /**
     * Firebase, Firestore, and credential-encrypted stores are unavailable before first unlock.
     * Call this from unlocked entry points such as [MainActivity].
     */
    fun initializeAfterUnlock() {
        if (containerOrNull != null) return
        if (!ReminderStore.isUserUnlocked(this)) return
        synchronized(this) {
            if (containerOrNull != null) return
            if (!ReminderStore.isUserUnlocked(this)) return
            ReminderStore.migrateIfUserUnlocked(this)
            FirebaseInitializer.init(this)
            containerOrNull = AppContainer(this)
        }
    }
}
