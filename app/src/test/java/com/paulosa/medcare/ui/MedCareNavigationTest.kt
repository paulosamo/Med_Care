package com.paulosa.medcare.ui

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.paulosa.medcare.fake.FakeAppContainer
import com.paulosa.medcare.ui.theme.MedCareTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class MedCareNavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun signedInUser_canOpenEveryMainDestination() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val container = FakeAppContainer(application, signedIn = true)
        container.onboardingStore.markComplete()

        composeRule.setContent {
            MedCareTheme {
                MedCareApp(container = container)
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTextSafe("Quick Actions")
        }
        composeRule.onNodeWithText("Quick Actions").assertIsDisplayed()

        composeRule.onNodeWithText("Visits").performClick()
        composeRule.onNodeWithText("Appointments").assertIsDisplayed()

        composeRule.onNodeWithText("Doctors").performClick()
        composeRule.onNodeWithText("Find Doctors").assertIsDisplayed()

        composeRule.onNodeWithText("Meds").performClick()
        composeRule.onNodeWithText("Medications").assertIsDisplayed()

        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onNodeWithText("Log out").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("Records").performScrollTo().performClick()
        composeRule.onNodeWithText("Medical Records").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("Quick Actions").assertIsDisplayed()
    }

    @Test
    fun signedOutUser_seesOnboardingThenLogin() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val container = FakeAppContainer(application, signedIn = false)

        composeRule.setContent {
            MedCareTheme {
                MedCareApp(container = container)
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTextSafe("Already have an account? Sign In")
        }
        composeRule.onNodeWithText("Already have an account? Sign In").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTextSafe("Welcome back to your health companion")
        }
        composeRule.onNodeWithText("Welcome back to your health companion").assertIsDisplayed()
        composeRule.onNodeWithText("Continue with Google").performScrollTo().assertIsDisplayed()
    }
}

private fun androidx.compose.ui.test.junit4.ComposeContentTestRule.onAllNodesWithTextSafe(text: String): Boolean {
    return try {
        onAllNodes(androidx.compose.ui.test.hasText(text)).fetchSemanticsNodes().isNotEmpty()
    } catch (_: Throwable) {
        false
    }
}
