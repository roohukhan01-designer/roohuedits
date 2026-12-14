package com.example.launcher

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.data.LaunchMode
import com.example.data.SavedApp

object AppLauncher {

  fun launchWebApp(
    context: Context,
    url: String,
    mode: LaunchMode,
    toolbarColorArgb: Int,
  ): Result<Unit> = runCatching {
    val uri = Uri.parse(url)
    when (mode) {
      LaunchMode.CUSTOM_TAB -> {
        val colorParams =
          CustomTabColorSchemeParams.Builder()
            .setToolbarColor(toolbarColorArgb)
            .build()
        val customTabsIntent =
          CustomTabsIntent.Builder()
            .setDefaultColorSchemeParams(colorParams)
            .setShowTitle(true)
            .setUrlBarHidingEnabled(true)
            .setShareState(CustomTabsIntent.SHARE_STATE_ON)
            .build()
        customTabsIntent.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
          customTabsIntent.launchUrl(context, uri)
        } catch (_: Exception) {
          // Fallback to standard browser/PWA view intent if Custom Tabs provider unavailable
          val fallback =
            Intent(Intent.ACTION_VIEW, uri).apply {
              addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
          context.startActivity(fallback)
        }
      }
      LaunchMode.EXTERNAL_BROWSER -> {
        val intent =
          Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
        context.startActivity(intent)
      }
    }
  }

  fun pinShortcutToHomeScreen(context: Context, app: SavedApp): Result<Boolean> = runCatching {
    if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
      return@runCatching false
    }
    val launchIntent =
      Intent(Intent.ACTION_VIEW, Uri.parse(app.url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    val bitmap = createBadgeBitmap(app.name, app.parsedColorKey.containerColor.toArgb())
    val icon = IconCompat.createWithBitmap(bitmap)
    val shortcut =
      ShortcutInfoCompat.Builder(context, "roohu_app_${app.id}")
        .setShortLabel(app.name.take(24))
        .setLongLabel(app.name.take(48))
        .setIcon(icon)
        .setIntent(launchIntent)
        .build()
    ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
  }

  fun copyUrlToClipboard(context: Context, label: String, url: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, url))
  }

  fun shareAppLink(context: Context, name: String, url: String) {
    val shareIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, name)
        putExtra(Intent.EXTRA_TEXT, "$name\n$url")
      }
    val chooser =
      Intent.createChooser(shareIntent, "Share $name").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    context.startActivity(chooser)
  }

  fun exportAppsAsText(context: Context, apps: List<SavedApp>) {
    val body =
      buildString {
        appendLine("Roohu App Hub — Saved Web Apps (${apps.size})")
        appendLine()
        apps.forEachIndexed { index, app ->
          appendLine("${index + 1}. ${app.name} [${app.parsedCategory.label}]")
          appendLine("   ${app.url}")
          if (app.pwaSupported) {
            appendLine("   PWA-ready • ${app.parsedLaunchMode.label}")
          }
          if (app.notes.isNotBlank()) {
            appendLine("   Notes: ${app.notes}")
          }
          appendLine()
        }
      }
    val shareIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Roohu App Hub Export")
        putExtra(Intent.EXTRA_TEXT, body.trim())
      }
    val chooser =
      Intent.createChooser(shareIntent, "Export Saved Apps").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    context.startActivity(chooser)
  }

  private fun createBadgeBitmap(name: String, bgColorArgb: Int): Bitmap {
    val size = 192
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val bgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = bgColorArgb
      }
    canvas.drawRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), 44f, 44f, bgPaint)

    val initials =
      name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "R" }

    val textPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = if (initials.length > 1) 74f else 88f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
      }
    val yPos = size / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText(initials, size / 2f, yPos, textPaint)
    return bitmap
  }
}
