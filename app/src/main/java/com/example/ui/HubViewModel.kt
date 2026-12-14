package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppCategory
import com.example.data.AppHubRepository
import com.example.data.HubPreferences
import com.example.data.LaunchMode
import com.example.data.SavedApp
import com.example.data.SavedAppDraft
import com.example.data.UserPreferencesRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

enum class HubFilter(val label: String) {
  ALL("All"),
  PINNED("Pinned"),
  PWA("PWA"),
  ASSISTANTS("Assistants"),
  CREATIVE("Creative"),
  CODING("Coding"),
  PRODUCTIVITY("Productivity"),
  RESEARCH("Research"),
  OTHER("Other");

  fun matches(app: SavedApp): Boolean =
    when (this) {
      ALL -> true
      PINNED -> app.pinned
      PWA -> app.pwaSupported
      ASSISTANTS -> app.parsedCategory == AppCategory.ASSISTANTS
      CREATIVE -> app.parsedCategory == AppCategory.CREATIVE
      CODING -> app.parsedCategory == AppCategory.CODING
      PRODUCTIVITY -> app.parsedCategory == AppCategory.PRODUCTIVITY
      RESEARCH -> app.parsedCategory == AppCategory.RESEARCH
      OTHER -> app.parsedCategory == AppCategory.OTHER
    }
}

class HubViewModel(
  private val repository: AppHubRepository,
  private val preferencesRepository: UserPreferencesRepository,
  private val currentUserId: String,
) : ViewModel() {

  val appsState: StateFlow<UiState<List<SavedApp>>> =
    repository
      .observeApps(currentUserId)
      .map<List<SavedApp>, UiState<List<SavedApp>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing saved apps", rootError)
        emit(UiState.Error(rootError.localizedMessage ?: "Failed to load saved apps."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val preferences: StateFlow<HubPreferences> =
    preferencesRepository.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = HubPreferences(),
    )

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedFilter = MutableStateFlow(HubFilter.ALL)
  val selectedFilter: StateFlow<HubFilter> = _selectedFilter.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun selectFilter(filter: HubFilter) {
    _selectedFilter.value = filter
  }

  fun saveApp(
    appId: String?,
    draft: SavedAppDraft,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit,
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val result =
        if (appId == null) {
          repository.addApp(currentUserId, draft)
        } else {
          repository.updateApp(currentUserId, appId, draft).map { appId }
        }
      _isSaving.value = false
      result
        .onSuccess(onSuccess)
        .onFailure { error ->
          onError(error.localizedMessage ?: "Could not save app. Please try again.")
        }
    }
  }

  fun togglePinned(app: SavedApp, onError: (String) -> Unit = {}) {
    viewModelScope.launch {
      repository.togglePinned(currentUserId, app.id, !app.pinned).onFailure { error ->
        onError(error.localizedMessage ?: "Could not update pin state.")
      }
    }
  }

  fun recordAppLaunch(app: SavedApp) {
    viewModelScope.launch {
      repository.recordLaunch(currentUserId, app.id)
    }
  }

  fun deleteApp(
    appId: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val result = repository.deleteApp(currentUserId, appId)
      _isSaving.value = false
      result
        .onSuccess { onSuccess() }
        .onFailure { error ->
          onError(error.localizedMessage ?: "Could not delete app.")
        }
    }
  }

  fun clearAllApps(
    appIds: List<String>,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val result = repository.deleteAllApps(currentUserId, appIds)
      _isSaving.value = false
      result
        .onSuccess { onSuccess() }
        .onFailure { error ->
          onError(error.localizedMessage ?: "Could not clear saved apps.")
        }
    }
  }

  fun setDefaultLaunchMode(mode: LaunchMode) {
    viewModelScope.launch {
      preferencesRepository.setDefaultLaunchMode(mode)
    }
  }

  fun setCompactLayout(compact: Boolean) {
    viewModelScope.launch {
      preferencesRepository.setCompactLayout(compact)
    }
  }

  private companion object {
    const val TAG = "HubViewModel"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
