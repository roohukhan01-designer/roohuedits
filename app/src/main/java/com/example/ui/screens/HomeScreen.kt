package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SavedApp
import com.example.ui.HubFilter
import com.example.ui.UiState
import com.example.ui.components.AppBadgeIcon
import com.example.ui.components.CategoryChipRow
import com.example.ui.components.CompactAppRow
import com.example.ui.components.SavedAppCard

@Composable
fun HomeScreen(
  appsState: UiState<List<SavedApp>>,
  searchQuery: String,
  selectedFilter: HubFilter,
  compactLayout: Boolean,
  onSearchQueryChange: (String) -> Unit,
  onSelectFilter: (HubFilter) -> Unit,
  onAddApp: () -> Unit,
  onOpenDetail: (SavedApp) -> Unit,
  onLaunchApp: (SavedApp) -> Unit,
  onTogglePin: (SavedApp) -> Unit,
  onOpenAiStudioPortal: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    floatingActionButton = {
      FloatingActionButton(
        onClick = onAddApp,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("fab_add_app"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = stringResource(R.string.nav_add),
        )
      }
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(top = innerPadding.calculateTopPadding())
    ) {
      // Top header bar
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier =
            Modifier
              .clip(CircleShape)
              .clickable(onClick = onOpenAiStudioPortal)
              .testTag("open_aistudio_portal_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "AI Studio",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
              contentDescription = "Open Google AI Studio",
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }

      when (appsState) {
        is UiState.Loading -> {
          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(modifier = Modifier.testTag("home_loading"))
          }
        }

        is UiState.Error -> {
          Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier.widthIn(max = 460.dp),
            ) {
              Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ErrorOutline,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.size(32.dp),
                )
                Text(
                  text = "Unable to sync your apps",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                  text = appsState.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }

        is UiState.Success -> {
          val allApps = appsState.data
          if (allApps.isEmpty()) {
            EmptyHubView(
              onAddApp = onAddApp,
              modifier = Modifier.fillMaxSize().padding(bottom = 64.dp),
            )
          } else {
            val filteredApps by
              remember(allApps, searchQuery, selectedFilter) {
                derivedStateOf {
                  val query = searchQuery.trim().lowercase()
                  allApps.filter { app ->
                    selectedFilter.matches(app) &&
                      (query.isEmpty() ||
                        app.name.lowercase().contains(query) ||
                        app.url.lowercase().contains(query) ||
                        app.notes.lowercase().contains(query))
                  }
                }
              }

            val pinnedApps by
              remember(allApps) {
                derivedStateOf { allApps.filter { it.pinned } }
              }

            // Search bar
            OutlinedTextField(
              value = searchQuery,
              onValueChange = onSearchQueryChange,
              placeholder = {
                Text(
                  text = stringResource(R.string.home_search_hint),
                  style = MaterialTheme.typography.bodyMedium,
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Outlined.Search,
                  contentDescription = null,
                )
              },
              trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                  IconButton(onClick = { onSearchQueryChange("") }) {
                    Icon(
                      imageVector = Icons.Outlined.Clear,
                      contentDescription = "Clear search",
                    )
                  }
                }
              },
              singleLine = true,
              shape = MaterialTheme.shapes.medium,
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = MaterialTheme.colorScheme.surface,
                  unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 20.dp)
                  .testTag("home_search_input"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            CategoryChipRow(
              selectedFilter = selectedFilter,
              onSelectFilter = onSelectFilter,
            )

            Spacer(modifier = Modifier.height(8.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
              val columns = if (maxWidth >= 600.dp) 2 else 1

              LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding =
                  PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 8.dp,
                    bottom = 96.dp,
                  ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
              ) {
                if (pinnedApps.isNotEmpty() &&
                  searchQuery.isBlank() &&
                  selectedFilter == HubFilter.ALL
                ) {
                  item(span = { GridItemSpan(maxLineSpan) }) {
                    PinnedQuickLaunchStrip(
                      pinnedApps = pinnedApps,
                      onLaunch = onLaunchApp,
                      onOpenDetails = onOpenDetail,
                    )
                  }
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text =
                        if (selectedFilter == HubFilter.ALL) {
                          "Saved Apps (${filteredApps.size})"
                        } else {
                          "${selectedFilter.label} (${filteredApps.size})"
                        },
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onBackground,
                    )
                  }
                }

                if (filteredApps.isEmpty()) {
                  item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                      color = MaterialTheme.colorScheme.surface,
                      shape = MaterialTheme.shapes.medium,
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
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Text(
                          text = "No matching apps",
                          style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                          text = "Try a different search term or switch category filters.",
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                          textAlign = TextAlign.Center,
                        )
                      }
                    }
                  }
                } else {
                  items(filteredApps, key = { it.id }) { app ->
                    if (compactLayout) {
                      CompactAppRow(
                        app = app,
                        onOpenDetails = { onOpenDetail(app) },
                        onLaunch = { onLaunchApp(app) },
                        modifier = Modifier.animateItem(),
                      )
                    } else {
                      SavedAppCard(
                        app = app,
                        onOpenDetails = { onOpenDetail(app) },
                        onLaunch = { onLaunchApp(app) },
                        onTogglePin = { onTogglePin(app) },
                        modifier = Modifier.animateItem(),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PinnedQuickLaunchStrip(
  pinnedApps: List<SavedApp>,
  onLaunch: (SavedApp) -> Unit,
  onOpenDetails: (SavedApp) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.PushPin,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = "Quick Launch",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )
    }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      items(pinnedApps, key = { "pinned_${it.id}" }) { app ->
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          modifier =
            Modifier
              .width(148.dp)
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = MaterialTheme.shapes.medium,
              )
              .clip(MaterialTheme.shapes.medium)
              .clickable { onLaunch(app) }
              .testTag("quick_launch_tile_${app.id}"),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              AppBadgeIcon(
                iconKey = app.parsedIconKey,
                colorKey = app.parsedColorKey,
                size = 40.dp,
              )
              IconButton(
                onClick = { onOpenDetails(app) },
                modifier = Modifier.size(28.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                  contentDescription = "Details for ${app.name}",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
            Text(
              text = app.name,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Tap to launch",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyHubView(
  onAddApp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.padding(horizontal = 24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 420.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_empty_hub),
        contentDescription = "Empty app launchpad illustration",
        contentScale = ContentScale.Crop,
        modifier =
          Modifier
            .fillMaxWidth(0.85f)
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(24.dp))
            .border(
              1.dp,
              MaterialTheme.colorScheme.outlineVariant,
              RoundedCornerShape(24.dp),
            ),
      )

      Text(
        text = stringResource(R.string.home_empty_title),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
      )

      Text(
        text = stringResource(R.string.home_empty_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      Button(
        onClick = onAddApp,
        shape = MaterialTheme.shapes.medium,
        modifier =
          Modifier
            .height(50.dp)
            .testTag("empty_add_app_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.home_add_first_app),
          style = MaterialTheme.typography.titleSmall,
        )
      }
    }
  }
}
