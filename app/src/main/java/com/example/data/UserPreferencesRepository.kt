package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hubDataStore: DataStore<Preferences> by preferencesDataStore(name = "roohu_hub_prefs")

data class HubPreferences(
  val defaultLaunchMode: LaunchMode = LaunchMode.CUSTOM_TAB,
  val compactLayout: Boolean = false,
)

class UserPreferencesRepository(private val context: Context) {
  private val defaultLaunchKey = stringPreferencesKey("default_launch_mode")
  private val compactLayoutKey = booleanPreferencesKey("compact_layout")

  val preferencesFlow: Flow<HubPreferences> =
    context.applicationContext.hubDataStore.data.map { prefs ->
      HubPreferences(
        defaultLaunchMode = LaunchMode.safeValueOf(prefs[defaultLaunchKey]),
        compactLayout = prefs[compactLayoutKey] ?: false,
      )
    }

  suspend fun setDefaultLaunchMode(mode: LaunchMode) {
    context.applicationContext.hubDataStore.edit { prefs ->
      prefs[defaultLaunchKey] = mode.name
    }
  }

  suspend fun setCompactLayout(compact: Boolean) {
    context.applicationContext.hubDataStore.edit { prefs ->
      prefs[compactLayoutKey] = compact
    }
  }
}
