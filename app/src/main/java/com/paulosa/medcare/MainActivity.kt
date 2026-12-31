package com.paulosa.medcare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.paulosa.medcare.ui.MedCareApp
import com.paulosa.medcare.ui.theme.MedCareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MedCareApplication
        app.initializeAfterUnlock()
        val container = app.container
        setContent {
            MedCareTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    MedCareApp(container = container)
                }
            }
        }
    }
}
