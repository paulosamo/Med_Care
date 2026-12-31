package com.paulosa.medcare.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.paulosa.medcare.R

object GoogleSignInHelper {
    fun webClientId(context: Context): String {
        val generated = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        val value = if (generated != 0) {
            context.getString(generated)
        } else {
            context.getString(R.string.google_web_client_id)
        }
        return value.trim()
    }

    fun isConfigured(context: Context): Boolean {
        val id = webClientId(context)
        return id.isNotBlank() && !id.startsWith("YOUR_WEB_CLIENT_ID")
    }

    suspend fun requestIdToken(context: Context): Result<String> {
        if (!isConfigured(context)) {
            return Result.failure(
                IllegalStateException(
                    "Google sign-in needs the Web client ID from Firebase. Add google-services.json and enable Google in Authentication."
                )
            )
        }
        return try {
            val option = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId(context))
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val result = CredentialManager.create(context).getCredential(context, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val google = GoogleIdTokenCredential.createFrom(credential.data)
                Result.success(google.idToken)
            } else {
                Result.failure(IllegalStateException("Google sign-in returned an unexpected credential."))
            }
        } catch (cancelled: GetCredentialCancellationException) {
            Result.failure(cancelled)
        } catch (error: GetCredentialException) {
            Result.failure(error)
        } catch (error: Exception) {
            Result.failure(error)
        }
    }
}
