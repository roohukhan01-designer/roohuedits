package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppCategory
import com.example.data.AppColorKey
import com.example.data.AppHubRepository
import com.example.data.AppIconKey
import com.example.data.LaunchMode
import com.example.data.SavedApp
import com.example.data.SavedAppDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app_name matches Roohu Hub`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Roohu Hub", appName)
  }

  @Test
  fun `normalizeUrl adds https prefix when omitted`() {
    assertEquals(
      "https://aistudio.google.com/apps",
      AppHubRepository.normalizeUrl("aistudio.google.com/apps"),
    )
    assertEquals(
      "https://example.com",
      AppHubRepository.normalizeUrl("  https://example.com  "),
    )
  }

  @Test
  fun `isValidWebUrl validates web URLs and rejects invalid schemes`() {
    assertTrue(AppHubRepository.isValidWebUrl("https://aistudio.google.com/"))
    assertTrue(AppHubRepository.isValidWebUrl("aistudio.google.com/apps"))
    assertFalse(AppHubRepository.isValidWebUrl("javascript:alert(1)"))
    assertFalse(AppHubRepository.isValidWebUrl(""))
  }

  @Test
  fun `validateAndNormalizeDraft trims fields and enforces bounds`() {
    val normalized =
      AppHubRepository.validateAndNormalizeDraft(
        SavedAppDraft(
          name = "  Prompt Studio  ",
          url = "aistudio.google.com",
          category = AppCategory.CODING,
          launchMode = LaunchMode.EXTERNAL_BROWSER,
          iconKey = AppIconKey.CODE,
          colorKey = AppColorKey.TEAL,
          notes = "  Useful helper  ",
          pwaSupported = true,
          pinned = true,
        )
      )
    assertEquals("Prompt Studio", normalized.name)
    assertEquals("https://aistudio.google.com", normalized.url)
    assertEquals("Useful helper", normalized.notes)
  }

  @Test
  fun `SavedApp safe enum parsing and displayHost work with unknown values`() {
    val app =
      SavedApp(
        id = "app_1",
        name = "Demo",
        url = "https://aistudio.google.com/apps/demo",
        category = "UNKNOWN_CAT",
        launchMode = "UNKNOWN_MODE",
      )
    assertEquals(AppCategory.OTHER, app.parsedCategory)
    assertEquals(LaunchMode.CUSTOM_TAB, app.parsedLaunchMode)
    assertEquals("aistudio.google.com", app.displayHost)
  }
}
