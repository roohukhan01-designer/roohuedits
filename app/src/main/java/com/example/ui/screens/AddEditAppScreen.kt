package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppCategory
import com.example.data.AppColorKey
import com.example.data.AppHubRepository
import com.example.data.AppIconKey
import com.example.data.LaunchMode
import com.example.data.SavedApp
import com.example.data.SavedAppDraft
import com.example.ui.components.AppBadgeIcon
import com.example.ui.components.PwaPill
import com.example.ui.components.toImageVector

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditAppScreen(
  existingApp: SavedApp?,
  defaultLaunchMode: LaunchMode,
  isSaving: Boolean,
  onNavigateBack: () -> Unit,
  onSave: (SavedAppDraft) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isEditing = existingApp != null

  var name by rememberSaveable(existingApp?.id) { mutableStateOf(existingApp?.name ?: "") }
  var url by rememberSaveable(existingApp?.id) { mutableStateOf(existingApp?.url ?: "") }
  var notes by rememberSaveable(existingApp?.id) { mutableStateOf(existingApp?.notes ?: "") }
  var category by rememberSaveable(existingApp?.id) {
    mutableStateOf(existingApp?.parsedCategory ?: AppCategory.ASSISTANTS)
  }
  var launchMode by rememberSaveable(existingApp?.id) {
    mutableStateOf(existingApp?.parsedLaunchMode ?: defaultLaunchMode)
  }
  var iconKey by rememberSaveable(existingApp?.id) {
    mutableStateOf(existingApp?.parsedIconKey ?: AppIconKey.SPARK)
  }
  var colorKey by rememberSaveable(existingApp?.id) {
    mutableStateOf(existingApp?.parsedColorKey ?: AppColorKey.INDIGO)
  }
  var pwaSupported by rememberSaveable(existingApp?.id) {
    mutableStateOf(existingApp?.pwaSupported ?: true)
  }
  var pinned by rememberSaveable(existingApp?.id) {
    mutableStateOf(existingApp?.pinned ?: false)
  }

  var nameError by remember { mutableStateOf<String?>(null) }
  var urlError by remember { mutableStateOf<String?>(null) }
  var notesError by remember { mutableStateOf<String?>(null) }

  val invalidNameMsg = stringResource(R.string.error_invalid_name)
  val invalidUrlMsg = stringResource(R.string.error_invalid_url)
  val notesTooLongMsg = stringResource(R.string.error_notes_too_long)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = if (isEditing) "Edit Saved App" else "Add Web App",
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("add_edit_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back",
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
          ),
      )
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // Live card preview
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          modifier =
            Modifier
              .fillMaxWidth()
              .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.shapes.medium,
              ),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            AppBadgeIcon(
              iconKey = iconKey,
              colorKey = colorKey,
              size = 54.dp,
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = name.trim().ifBlank { "App Preview" },
                  style = MaterialTheme.typography.titleMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false),
                )
                if (pwaSupported) PwaPill()
              }
              Text(
                text =
                  AppHubRepository.normalizeUrl(url)
                    .removePrefix("https://")
                    .removePrefix("http://")
                    .ifBlank { "aistudio.google.com/apps/..." },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        // App Name
        OutlinedTextField(
          value = name,
          onValueChange = {
            if (it.length <= 60) {
              name = it
              nameError = null
            }
          },
          label = { Text("App Name") },
          placeholder = { Text("e.g., Gemini Prompt Lab") },
          isError = nameError != null,
          supportingText = {
            if (nameError != null) Text(nameError!!)
            else Text("${name.length}/60")
          },
          singleLine = true,
          keyboardOptions =
            KeyboardOptions(
              capitalization = KeyboardCapitalization.Words,
              imeAction = ImeAction.Next,
            ),
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().testTag("app_name_input"),
        )

        // Web Address (URL)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = url,
            onValueChange = {
              if (it.length <= 500) {
                url = it
                urlError = null
              }
            },
            label = { Text("Web Address (URL)") },
            placeholder = { Text("https://aistudio.google.com/...") },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = null,
              )
            },
            isError = urlError != null,
            supportingText = {
              if (urlError != null) Text(urlError!!)
              else Text("Supports Google AI Studio web apps and installable PWAs")
            },
            singleLine = true,
            keyboardOptions =
              KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Next,
              ),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().testTag("app_url_input"),
          )

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(
              onClick = {
                url = "https://aistudio.google.com/"
                urlError = null
              },
              label = { Text("aistudio.google.com") },
            )
            AssistChip(
              onClick = {
                url = "https://aistudio.google.com/apps"
                urlError = null
              },
              label = { Text("AI Studio Apps") },
            )
          }
        }

        // Category picker
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Category",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AppCategory.entries.forEach { option ->
              FilterChip(
                selected = category == option,
                onClick = { category = option },
                label = { Text(option.label) },
              )
            }
          }
        }

        // Launch Mode picker
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Launch Mode",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LaunchMode.entries.forEach { mode ->
              val selected = launchMode == mode
              Surface(
                shape = MaterialTheme.shapes.small,
                color =
                  if (selected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                  } else {
                    MaterialTheme.colorScheme.surface
                  },
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .border(
                      width = if (selected) 1.5.dp else 1.dp,
                      color =
                        if (selected) {
                          MaterialTheme.colorScheme.primary
                        } else {
                          MaterialTheme.colorScheme.outlineVariant
                        },
                      shape = MaterialTheme.shapes.small,
                    )
                    .clip(MaterialTheme.shapes.small)
                    .clickable { launchMode = mode }
                    .testTag("launch_mode_${mode.name.lowercase()}"),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Text(
                      text = mode.label,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = mode.subtitle,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  if (selected) {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = "Selected",
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
              }
            }
          }
        }

        // Toggles: Installable PWA & Pin
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          modifier =
            Modifier
              .fillMaxWidth()
              .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.shapes.medium,
              ),
        ) {
          Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.InstallMobile,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                )
                Column {
                  Text(
                    text = "Installable PWA Support",
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Text(
                    text = "Show PWA badge and home-screen install guide",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = pwaSupported,
                onCheckedChange = { pwaSupported = it },
                modifier = Modifier.testTag("pwa_switch"),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PushPin,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Column {
                  Text(
                    text = "Pin to Quick Launch",
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Text(
                    text = "Keep this app at the top of Home",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = pinned,
                onCheckedChange = { pinned = it },
                modifier = Modifier.testTag("pin_switch"),
              )
            }
          }
        }

        // Badge Color & Icon customization
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Badge Style",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            AppColorKey.entries.forEach { option ->
              val selected = colorKey == option
              Box(
                modifier =
                  Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(option.containerColor)
                    .border(
                      width = if (selected) 3.dp else 0.dp,
                      color =
                        if (selected) MaterialTheme.colorScheme.onBackground
                        else option.containerColor,
                      shape = CircleShape,
                    )
                    .clickable { colorKey = option },
                contentAlignment = Alignment.Center,
              ) {
                if (selected) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "${option.label} selected",
                    tint = option.contentColor,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }

          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            AppIconKey.entries.forEach { option ->
              val selected = iconKey == option
              Box(
                modifier =
                  Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                      if (selected) MaterialTheme.colorScheme.primaryContainer
                      else MaterialTheme.colorScheme.surface
                    )
                    .border(
                      width = if (selected) 1.5.dp else 1.dp,
                      color =
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                      shape = RoundedCornerShape(12.dp),
                    )
                    .clickable { iconKey = option },
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = option.toImageVector(),
                  contentDescription = option.label,
                  tint =
                    if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        // Notes
        OutlinedTextField(
          value = notes,
          onValueChange = {
            if (it.length <= 240) {
              notes = it
              notesError = null
            }
          },
          label = { Text("Notes (Optional)") },
          placeholder = { Text("Prompt tips, workspace notes, or shortcut details") },
          isError = notesError != null,
          supportingText = {
            if (notesError != null) Text(notesError!!)
            else Text("${notes.length}/240")
          },
          minLines = 2,
          maxLines = 4,
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().testTag("app_notes_input"),
        )

        // Save button
        Button(
          onClick = {
            val cleanName = name.trim()
            val validName = cleanName.length in 1..60
            val validUrl = AppHubRepository.isValidWebUrl(url)
            val validNotes = notes.trim().length <= 240

            nameError = if (!validName) invalidNameMsg else null
            urlError = if (!validUrl) invalidUrlMsg else null
            notesError = if (!validNotes) notesTooLongMsg else null

            if (validName && validUrl && validNotes) {
              onSave(
                SavedAppDraft(
                  name = cleanName,
                  url = AppHubRepository.normalizeUrl(url),
                  category = category,
                  launchMode = launchMode,
                  iconKey = iconKey,
                  colorKey = colorKey,
                  notes = notes.trim(),
                  pwaSupported = pwaSupported,
                  pinned = pinned,
                )
              )
            }
          },
          enabled = !isSaving,
          shape = MaterialTheme.shapes.medium,
          modifier =
            Modifier
              .fillMaxWidth()
              .height(54.dp)
              .testTag("save_app_button"),
        ) {
          if (isSaving) {
            CircularProgressIndicator(
              modifier = Modifier.size(22.dp),
              color = MaterialTheme.colorScheme.onPrimary,
              strokeWidth = 2.5.dp,
            )
          } else {
            Text(
              text = if (isEditing) "Save Changes" else "Save to Roohu Hub",
              style = MaterialTheme.typography.titleMedium,
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}
