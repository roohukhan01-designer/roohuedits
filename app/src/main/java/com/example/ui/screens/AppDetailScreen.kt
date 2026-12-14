package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AddToHomeScreen
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LaunchMode
import com.example.data.SavedApp
import com.example.ui.components.AppBadgeIcon
import com.example.ui.components.PwaPill
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailScreen(
  app: SavedApp?,
  onNavigateBack: () -> Unit,
  onEdit: (SavedApp) -> Unit,
  onDelete: (SavedApp) -> Unit,
  onLaunchWithMode: (SavedApp, LaunchMode) -> Unit,
  onTogglePin: (SavedApp) -> Unit,
  onPinToHomeScreen: (SavedApp) -> Unit,
  onCopyUrl: (SavedApp) -> Unit,
  onShare: (SavedApp) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showDeleteDialog by remember { mutableStateOf(false) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "App Details",
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("detail_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back",
            )
          }
        },
        actions = {
          if (app != null) {
            IconButton(
              onClick = { onTogglePin(app) },
              modifier = Modifier.testTag("detail_toggle_pin_button"),
            ) {
              Icon(
                imageVector = if (app.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                contentDescription = if (app.pinned) "Unpin app" else "Pin app",
                tint =
                  if (app.pinned) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = { onEdit(app) },
              modifier = Modifier.testTag("detail_edit_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Edit app",
              )
            }
            IconButton(
              onClick = { showDeleteDialog = true },
              modifier = Modifier.testTag("detail_delete_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Delete app",
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
          ),
      )
    },
  ) { innerPadding ->
    if (app == null) {
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "App not found",
            style = MaterialTheme.typography.titleLarge,
          )
          Button(onClick = onNavigateBack) {
            Text("Back to Home")
          }
        }
      }
      return@Scaffold
    }

    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Hero app identity card
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          modifier =
            Modifier
              .fillMaxWidth()
              .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.shapes.large,
              ),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              AppBadgeIcon(
                iconKey = app.parsedIconKey,
                colorKey = app.parsedColorKey,
                size = 64.dp,
              )
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = app.name,
                  style = MaterialTheme.typography.headlineSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = CircleShape,
                  ) {
                    Text(
                      text = app.parsedCategory.label,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                  }
                  if (app.pwaSupported) PwaPill()
                }
              }
            }

            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = app.url,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(12.dp),
              )
            }

            // Primary Launch Button
            Button(
              onClick = { onLaunchWithMode(app, app.parsedLaunchMode) },
              shape = MaterialTheme.shapes.medium,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(52.dp)
                  .testTag("detail_primary_launch_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.RocketLaunch,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Launch (${app.parsedLaunchMode.label})",
                style = MaterialTheme.typography.titleMedium,
              )
            }

            // Secondary explicit launch modes
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              FilledTonalButton(
                onClick = { onLaunchWithMode(app, LaunchMode.EXTERNAL_BROWSER) },
                shape = MaterialTheme.shapes.small,
                modifier =
                  Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("detail_open_pwa_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.InstallMobile,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Browser / PWA",
                  style = MaterialTheme.typography.labelLarge,
                )
              }

              OutlinedButton(
                onClick = { onLaunchWithMode(app, LaunchMode.CUSTOM_TAB) },
                shape = MaterialTheme.shapes.small,
                modifier =
                  Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("detail_open_tab_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "In-App Tab",
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }

        // Quick Actions (Pin to Home Screen, Copy URL, Share)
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
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Quick Actions",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )

            OutlinedButton(
              onClick = { onPinToHomeScreen(app) },
              shape = MaterialTheme.shapes.small,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("detail_pin_home_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.AddToHomeScreen,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = stringResource(R.string.action_pin_home))
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = { onCopyUrl(app) },
                shape = MaterialTheme.shapes.small,
                modifier =
                  Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("detail_copy_url_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.ContentCopy,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.action_copy_url))
              }

              OutlinedButton(
                onClick = { onShare(app) },
                shape = MaterialTheme.shapes.small,
                modifier =
                  Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("detail_share_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Share,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.action_share_app))
              }
            }
          }
        }

        // PWA Install Guide
        if (app.pwaSupported) {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.InstallMobile,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = "Installable PWA Tip",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
              Text(
                text =
                  "Tap \"Browser / PWA\" above to open this app in your browser. If the web app provides a manifest, choose \"Install app\" or \"Add to Home screen\" in Chrome to install it as a standalone PWA.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        }

        // Notes
        if (app.notes.isNotBlank()) {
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
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "Notes",
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = app.notes,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        // Launch Stats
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
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Activity",
              style = MaterialTheme.typography.titleSmall,
            )
            DetailStatRow("Total Launches", app.launchCount.toString())
            DetailStatRow(
              "Last Launched",
              formatTimestamp(app.lastLaunchedAt?.toDate()) ?: "Not launched yet",
            )
            DetailStatRow(
              "Saved On",
              formatTimestamp(app.createdAt?.toDate()) ?: "Just now",
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }

  if (showDeleteDialog && app != null) {
    AlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = { Text("Remove ${app.name}?") },
      text = {
        Text("This removes the saved shortcut from your Roohu Hub cloud library.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            showDeleteDialog = false
            onDelete(app)
          },
          modifier = Modifier.testTag("confirm_delete_button"),
        ) {
          Text("Remove", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDialog = false }) {
          Text("Cancel")
        }
      },
    )
  }
}

@Composable
private fun DetailStatRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

private fun formatTimestamp(date: Date?): String? {
  if (date == null) return null
  return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(date)
}
