package com.paulosa.medcare.viewmodel

import com.paulosa.medcare.MainDispatcherRule
import com.paulosa.medcare.fake.FakeAuthRepository
import com.paulosa.medcare.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun signIn_setsUser() = runTest(dispatcherRule.dispatcher) {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)
        vm.signIn("paul@example.com", "secret1")
        advanceUntilIdle()
        assertEquals("paul@example.com", vm.uiState.value.user?.email)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun signIn_blankFields_setsError() = runTest(dispatcherRule.dispatcher) {
        val vm = AuthViewModel(FakeAuthRepository())
        vm.signIn("", "")
        assertEquals("Enter your email and password.", vm.uiState.value.error)
    }

    @Test
    fun signUp_shortPassword_setsError() = runTest(dispatcherRule.dispatcher) {
        val vm = AuthViewModel(FakeAuthRepository())
        vm.signUp("Paul", "paul@example.com", "0700", "123")
        assertEquals("Password must be at least 6 characters.", vm.uiState.value.error)
    }

    @Test
    fun passwordReset_recordsEmail() = runTest(dispatcherRule.dispatcher) {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)
        vm.sendPasswordReset("paul@example.com")
        advanceUntilIdle()
        assertEquals("paul@example.com", repo.lastResetEmail)
        assertNotNull(vm.uiState.value.info)
    }

    @Test
    fun signOut_clearsUser() = runTest(dispatcherRule.dispatcher) {
        val repo = FakeAuthRepository()
        val vm = AuthViewModel(repo)
        vm.signIn("paul@example.com", "secret1")
        advanceUntilIdle()
        vm.signOut()
        advanceUntilIdle()
        assertNull(vm.uiState.value.user)
    }

    @Test
    fun googleSignIn_setsUser() = runTest(dispatcherRule.dispatcher) {
        val vm = AuthViewModel(FakeAuthRepository())
        vm.signInWithGoogle("token")
        advanceUntilIdle()
        assertEquals("google-1", vm.uiState.value.user?.uid)
    }
}
