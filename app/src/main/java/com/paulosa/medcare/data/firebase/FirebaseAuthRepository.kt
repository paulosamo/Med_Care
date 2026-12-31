package com.paulosa.medcare.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.paulosa.medcare.data.model.AuthUser
import com.paulosa.medcare.data.model.UserProfile
import com.paulosa.medcare.data.repository.AuthRepository
import com.paulosa.medcare.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val profiles: ProfileRepository
) : AuthRepository {

    override val firebaseReady: Boolean = true

    private val _currentUser = MutableStateFlow(auth.currentUser?.toAuthUser())
    override val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _currentUser.value = firebaseAuth.currentUser?.toAuthUser()
        }
    }

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
    }

    override suspend fun signUp(fullName: String, email: String, phone: String, password: String) {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("Account was created but no user was returned.")
        user.updateProfile(
            UserProfileChangeRequest.Builder().setDisplayName(fullName.trim()).build()
        ).await()
        profiles.saveProfile(
            UserProfile(
                uid = user.uid,
                fullName = fullName.trim(),
                email = email.trim(),
                phone = phone.trim()
            )
        )
        _currentUser.value = user.toAuthUser()
    }

    override suspend fun signInWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = auth.signInWithCredential(credential).await()
        val user = result.user ?: error("Google sign-in did not return a user.")
        val existing = profiles.getProfile(user.uid)
        if (existing == null) {
            profiles.saveProfile(
                UserProfile(
                    uid = user.uid,
                    fullName = user.displayName.orEmpty(),
                    email = user.email.orEmpty()
                )
            )
        }
        _currentUser.value = user.toAuthUser()
    }

    override suspend fun sendPasswordReset(email: String) {
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    override fun signOut() {
        auth.signOut()
        _currentUser.value = null
    }
}

private fun com.google.firebase.auth.FirebaseUser.toAuthUser() = AuthUser(
    uid = uid,
    email = email,
    displayName = displayName
)
