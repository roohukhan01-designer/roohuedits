package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppColorKey
import com.example.data.AppIconKey
import com.example.data.LaunchMode
import com.example.data.SavedApp
import com.example.ui.HubFilter

fun AppIconKey.toImageVector(): ImageVector =
  when (this) {
    AppIconKey.SPARK -> Icons.Rounded.AutoAwesome
    AppIconKey.CODE -> Icons.Rounded.Code
    AppIconKey.PALETTE -> Icons.Rounded.Brush
    AppIconKey.BOLT -> Icons.Rounded.Bolt
    AppIconKey.GLOBE -> Icons.Rounded.Public
    AppIconKey.TERMINAL -> Icons.Rounded.Terminal
  }

@Composable
fun AppBadgeIcon(
  iconKey: AppIconKey,
  colorKey: AppColorKey,
  size: Dp = 48.dp,
  modifier: Modifier = Modifier,
) {
  val iconSize = (size.value * 0.52f).dp
  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(14.dp))
        .background(
          Brush.linearGradient(
            colors =
              listOf(
                colorKey.containerColor,
                colorKey.containerColor.copy(alpha = 0.82f),
              )
          )
        ),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = iconKey.toImageVector(),
      contentDescription = null,
      tint = colorKey.contentColor,
      modifier = Modifier.size(iconSize),
    )
  }
}

@Composable
fun CategoryChipRow(
  selectedFilter: HubFilter,
  onSelectFilter: (HubFilter) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyRow(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = 20.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items(HubFilter.entries, key = { it.name }) { filter ->
      val selected = filter == selectedFilter
      FilterChip(
        selected = selected,
        onClick = { onSelectFilter(filter) },
        label = {
          Text(
            text = filter.label,
            style = MaterialTheme.typography.labelLarge,
          )
        },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
          ),
        modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}"),
      )
    }
  }
}

@Composable
fun PwaPill(modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.secondaryContainer,
    shape = CircleShape,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.InstallMobile,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.size(12.dp),
      )
      Text(
        text = "PWA",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun SavedAppCard(
  app: SavedApp,
  onOpenDetails: () -> Unit,
  onLaunch: () -> Unit,
  onTogglePin: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .border(
          width = 1.dp,
          color =
            if (app.pinned) {
              MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
              MaterialTheme.colorScheme.outlineVariant
            },
          shape = MaterialTheme.shapes.medium,
        )
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onOpenDetails)
        .testTag("saved_app_card_${app.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        AppBadgeIcon(
          iconKey = app.parsedIconKey,
          colorKey = app.parsedColorKey,
          size = 50.dp,
        )
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = app.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = app.displayHost,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        IconButton(
          onClick = onTogglePin,
          modifier = Modifier.testTag("pin_button_${app.id}"),
        ) {
          Icon(
            imageVector = if (app.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
            contentDescription = if (app.pinned) "Unpin app" else "Pin app",
            tint =
              if (app.pinned) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
          )
        }
      }

      if (app.notes.isNotBlank()) {
        Text(
          text = app.notes,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = CircleShape,
          ) {
            Text(
              text = app.parsedCategory.label,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          if (app.pwaSupported) {
            PwaPill()
          }
        }

        FilledTonalButton(
          onClick = onLaunch,
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          modifier = Modifier.height(40.dp).testTag("launch_button_${app.id}"),
        ) {
          Text(
            text =
              if (app.parsedLaunchMode == LaunchMode.EXTERNAL_BROWSER) {
                "Open PWA"
              } else {
                stringResource(R.string.action_launch)
              },
            style = MaterialTheme.typography.labelLarge,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
fun CompactAppRow(
  app: SavedApp,
  onOpenDetails: () -> Unit,
  onLaunch: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surface,
    modifier =
      modifier
        .fillMaxWidth()
        .border(
          width = 1.dp,
          color = MaterialTheme.colorScheme.outlineVariant,
          shape = MaterialTheme.shapes.small,
        )
        .clip(MaterialTheme.shapes.small)
        .clickable(onClick = onOpenDetails)
        .testTag("compact_app_row_${app.id}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AppBadgeIcon(
        iconKey = app.parsedIconKey,
        colorKey = app.parsedColorKey,
        size = 40.dp,
      )
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = app.name,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (app.pwaSupported) {
            PwaPill()
          }
        }
        Text(
          text = "${app.parsedCategory.label} • ${app.displayHost}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(
        onClick = onLaunch,
        modifier = Modifier.testTag("compact_launch_button_${app.id}"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
          contentDescription = "Launch ${app.name}",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}
