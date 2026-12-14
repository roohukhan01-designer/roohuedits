package com.example.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppCategory(val label: String) {
  ASSISTANTS("Assistants"),
  CREATIVE("Creative"),
  CODING("Coding"),
  PRODUCTIVITY("Productivity"),
  RESEARCH("Research"),
  OTHER("Other");

  companion object {
    fun safeValueOf(raw: String?): AppCategory =
      entries.firstOrNull { it.name == raw } ?: OTHER
  }
}

enum class LaunchMode(val label: String, val subtitle: String) {
  CUSTOM_TAB(
    label = "In-App Tab",
    subtitle = "Fast Chrome Custom Tab with shared Google session",
  ),
  EXTERNAL_BROWSER(
    label = "Browser / PWA",
    subtitle = "Opens installed PWA standalone or system browser",
  );

  companion object {
    fun safeValueOf(raw: String?): LaunchMode =
      entries.firstOrNull { it.name == raw } ?: CUSTOM_TAB
  }
}

enum class AppIconKey(val label: String) {
  SPARK("Spark"),
  CODE("Code"),
  PALETTE("Creative"),
  BOLT("Fast"),
  GLOBE("Web App"),
  TERMINAL("Studio");

  companion object {
    fun safeValueOf(raw: String?): AppIconKey =
      entries.firstOrNull { it.name == raw } ?: SPARK
  }
}

enum class AppColorKey(
  val label: String,
  val containerColor: Color,
  val contentColor: Color,
) {
  INDIGO("Indigo", Color(0xFF4338CA), Color(0xFFFFFFFF)),
  TEAL("Teal", Color(0xFF0F766E), Color(0xFFFFFFFF)),
  AMBER("Amber", Color(0xFFD97706), Color(0xFFFFFFFF)),
  CORAL("Coral", Color(0xFFE11D48), Color(0xFFFFFFFF)),
  EMERALD("Emerald", Color(0xFF059669), Color(0xFFFFFFFF)),
  SLATE("Slate", Color(0xFF334155), Color(0xFFFFFFFF));

  companion object {
    fun safeValueOf(raw: String?): AppColorKey =
      entries.firstOrNull { it.name == raw } ?: INDIGO
  }
}

@Keep
@IgnoreExtraProperties
data class SavedApp(
  @DocumentId val id: String = "",
  val userId: String = "",
  val name: String = "",
  val url: String = "",
  val category: String = AppCategory.ASSISTANTS.name,
  val launchMode: String = LaunchMode.CUSTOM_TAB.name,
  val iconKey: String = AppIconKey.SPARK.name,
  val colorKey: String = AppColorKey.INDIGO.name,
  val notes: String = "",
  val pwaSupported: Boolean = true,
  val pinned: Boolean = false,
  val launchCount: Long = 0L,
  val lastLaunchedAt: Timestamp? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val parsedCategory: AppCategory
    get() = AppCategory.safeValueOf(category)

  val parsedLaunchMode: LaunchMode
    get() = LaunchMode.safeValueOf(launchMode)

  val parsedIconKey: AppIconKey
    get() = AppIconKey.safeValueOf(iconKey)

  val parsedColorKey: AppColorKey
    get() = AppColorKey.safeValueOf(colorKey)

  val displayHost: String
    get() {
      val clean = url.removePrefix("https://").removePrefix("http://").trimEnd('/')
      return clean.substringBefore('/')
        .ifBlank { clean }
    }
}
