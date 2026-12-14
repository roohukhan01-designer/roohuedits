package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityStartupTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `MainActivity launches cleanly and renders welcome screen`() {
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Roohu App Hub").assertIsDisplayed()
    val clientId = composeRule.activity.getString(R.string.default_web_client_id)
    assertTrue("default_web_client_id must be non-blank", clientId.isNotBlank())
    composeRule
      .onNodeWithTag("google_sign_in_button")
      .performScrollTo()
      .assertIsDisplayed()
      .performClick()
    composeRule.waitForIdle()
  }
}
