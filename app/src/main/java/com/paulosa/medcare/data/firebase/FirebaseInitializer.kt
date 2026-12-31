package com.paulosa.medcare.data.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp

object FirebaseInitializer {
    @Volatile
    var ready: Boolean = false
        private set

    fun init(context: Context) {
        ready = try {
            val appId = context.resources.getIdentifier(
                "google_app_id",
                "string",
                context.packageName
            )
            if (appId == 0) {
                Log.w(TAG, "google-services.json is missing; Firebase is disabled.")
                false
            } else {
                if (FirebaseApp.getApps(context).isEmpty()) {
                    FirebaseApp.initializeApp(context) != null
                } else {
                    true
                }
            }
        } catch (error: Exception) {
            Log.w(TAG, "Firebase initialization failed", error)
            false
        }
    }

    private const val TAG = "FirebaseInitializer"
}
