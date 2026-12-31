package com.paulosa.medcare

import android.app.Application
import com.paulosa.medcare.data.AppContainer
import com.paulosa.medcare.data.firebase.FirebaseInitializer
import com.paulosa.medcare.notifications.NotificationHelper

class MedCareApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        FirebaseInitializer.init(this)
        container = AppContainer(this)
        NotificationHelper.createChannel(this)
    }
}
