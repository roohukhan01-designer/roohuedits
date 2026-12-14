package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.R
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.AppHubRepository
import com.example.data.LaunchMode
import com.example.data.SavedApp
import com.example.data.UserPreferencesRepository
import com.example.launcher.AppLauncher
import com.example.ui.screens.AddEditAppScreen
import com.example.ui.screens.AppDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@Composable
fun RoohuHubApp() {
  val authInstance =
    remember {
      runCatching { Firebase.auth }.getOrNull()
    }
  if (authInstance == null) {
    AuthScreen(onAuthSuccess = {})
    return
  }

  var currentUser by remember { mutableStateOf(authInstance.currentUser) }

  DisposableEffect(authInstance) {
    val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
    authInstance.addAuthStateListener(listener)
    onDispose { authInstance.removeAuthStateListener(listener) }
  }

  val user = currentUser
  if (user == null) {
    AuthScreen(
      onAuthSuccess = { currentUser = authInstance.currentUser }
    )
  } else {
    key(user.uid) {
      AuthenticatedHub(user = user)
    }
  }
}

@Composable
private fun AuthenticatedHub(user: FirebaseUser) {
  val uid = user.uid
  val hubViewModel: HubViewModel =
    viewModel(
      key = uid,
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) {
                "APPLICATION_KEY missing from CreationExtras"
              }
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            HubViewModel(
              repository = AppHubRepository(db),
              preferencesRepository = UserPreferencesRepository(app),
              currentUserId = uid,
            )
          }
        },
    )

  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = backStackEntry?.destination

  val appsState by hubViewModel.appsState.collectAsStateWithLifecycle()
  val searchQuery by hubViewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedFilter by hubViewModel.selectedFilter.collectAsStateWithLifecycle()
  val isSaving by hubViewModel.isSaving.collectAsStateWithLifecycle()
  val preferences by hubViewModel.preferences.collectAsStateWithLifecycle()

  val toolbarColorArgb = MaterialTheme.colorScheme.primary.toArgb()

  fun showMessage(msg: String) {
    scope.launch { snackbarHostState.showSnackbar(msg) }
  }

  fun launchApp(app: SavedApp, modeOverride: LaunchMode? = null) {
    val mode = modeOverride ?: app.parsedLaunchMode
    AppLauncher.launchWebApp(context, app.url, mode, toolbarColorArgb)
      .onSuccess { hubViewModel.recordAppLaunch(app) }
      .onFailure {
        showMessage("No browser found on this device to open ${app.displayHost}.")
      }
  }

  val isHomeSelected = currentDestination?.hasRoute<HomeRoute>() == true
  val isSettingsSelected = currentDestination?.hasRoute<SettingsRoute>() == true
  val showTopLevelNav = isHomeSelected || isSettingsSelected

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      contentWindowInsets = WindowInsets.navigationBars,
      bottomBar = {
        if (showTopLevelNav && !useRail) {
          NavigationBar(
            windowInsets = WindowInsets.navigationBars,
          ) {
            NavigationBarItem(
              selected = isHomeSelected,
              onClick = {
                navController.navigate(HomeRoute) {
                  popUpTo(HomeRoute) { inclusive = false }
                  launchSingleTop = true
                }
              },
              icon = {
                Icon(
                  imageVector =
                    if (isHomeSelected) Icons.Rounded.Apps
                    else Icons.Outlined.Apps,
                  contentDescription = stringResource(R.string.nav_home),
                )
              },
              label = { Text(stringResource(R.string.nav_home)) },
              modifier = Modifier.testTag("nav_home_tab"),
            )
            NavigationBarItem(
              selected = false,
              onClick = {
                navController.navigate(AddEditAppRoute(appId = null)) {
                  launchSingleTop = true
                }
              },
              icon = {
                Icon(
                  imageVector = Icons.Outlined.AddBox,
                  contentDescription = stringResource(R.string.nav_add),
                )
              },
              label = { Text(stringResource(R.string.nav_add)) },
              modifier = Modifier.testTag("nav_add_tab"),
            )
            NavigationBarItem(
              selected = isSettingsSelected,
              onClick = {
                navController.navigate(SettingsRoute) {
                  popUpTo(HomeRoute) { inclusive = false }
                  launchSingleTop = true
                }
              },
              icon = {
                Icon(
                  imageVector =
                    if (isSettingsSelected) {
                      Icons.Rounded.Settings
                    } else {
                      Icons.Outlined.Settings
                    },
                  contentDescription = stringResource(R.string.nav_settings),
                )
              },
              label = { Text(stringResource(R.string.nav_settings)) },
              modifier = Modifier.testTag("nav_settings_tab"),
            )
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (showTopLevelNav && useRail) {
          NavigationRail {
            NavigationRailItem(
              selected = isHomeSelected,
              onClick = {
                navController.navigate(HomeRoute) {
                  popUpTo(HomeRoute) { inclusive = false }
                  launchSingleTop = true
                }
              },
              icon = {
                Icon(
                  imageVector =
                    if (isHomeSelected) Icons.Rounded.Apps
                    else Icons.Outlined.Apps,
                  contentDescription = stringResource(R.string.nav_home),
                )
              },
              label = { Text(stringResource(R.string.nav_home)) },
            )
            NavigationRailItem(
              selected = false,
              onClick = {
                navController.navigate(AddEditAppRoute(appId = null)) {
                  launchSingleTop = true
                }
              },
              icon = {
                Icon(
                  imageVector = Icons.Rounded.AddBox,
                  contentDescription = stringResource(R.string.nav_add),
                )
              },
              label = { Text(stringResource(R.string.nav_add)) },
            )
            NavigationRailItem(
              selected = isSettingsSelected,
              onClick = {
                navController.navigate(SettingsRoute) {
                  popUpTo(HomeRoute) { inclusive = false }
                  launchSingleTop = true
                }
              },
              icon = {
                Icon(
                  imageVector =
                    if (isSettingsSelected) {
                      Icons.Rounded.Settings
                    } else {
                      Icons.Outlined.Settings
                    },
                  contentDescription = stringResource(R.string.nav_settings),
                )
              },
              label = { Text(stringResource(R.string.nav_settings)) },
            )
          }
        }

        NavHost(
          navController = navController,
          startDestination = HomeRoute,
          modifier = Modifier.weight(1f).fillMaxSize(),
        ) {
          composable<HomeRoute> {
            HomeScreen(
              appsState = appsState,
              searchQuery = searchQuery,
              selectedFilter = selectedFilter,
              compactLayout = preferences.compactLayout,
              onSearchQueryChange = hubViewModel::updateSearchQuery,
              onSelectFilter = hubViewModel::selectFilter,
              onAddApp = {
                navController.navigate(AddEditAppRoute(appId = null))
              },
              onOpenDetail = { app ->
                navController.navigate(AppDetailRoute(appId = app.id))
              },
              onLaunchApp = { app -> launchApp(app) },
              onTogglePin = { app ->
                hubViewModel.togglePinned(app) { msg -> showMessage(msg) }
              },
              onOpenAiStudioPortal = {
                AppLauncher.launchWebApp(
                  context = context,
                  url = "https://aistudio.google.com/",
                  mode = LaunchMode.CUSTOM_TAB,
                  toolbarColorArgb = toolbarColorArgb,
                ).onFailure {
                  showMessage("Could not open Google AI Studio in browser.")
                }
              },
            )
          }

          composable<AddEditAppRoute> { entry ->
            val route = entry.toRoute<AddEditAppRoute>()
            val existingApp =
              (appsState as? UiState.Success)?.data?.firstOrNull { it.id == route.appId }

            AddEditAppScreen(
              existingApp = existingApp,
              defaultLaunchMode = preferences.defaultLaunchMode,
              isSaving = isSaving,
              onNavigateBack = { navController.popBackStack() },
              onSave = { draft ->
                hubViewModel.saveApp(
                  appId = route.appId,
                  draft = draft,
                  onSuccess = {
                    showMessage(if (route.appId == null) "App saved to Roohu Hub" else "App updated")
                    navController.popBackStack()
                  },
                  onError = { msg -> showMessage(msg) },
                )
              },
            )
          }

          composable<AppDetailRoute> { entry ->
            val route = entry.toRoute<AppDetailRoute>()
            val app = (appsState as? UiState.Success)?.data?.firstOrNull { it.id == route.appId }

            AppDetailScreen(
              app = app,
              onNavigateBack = { navController.popBackStack() },
              onEdit = { target ->
                navController.navigate(AddEditAppRoute(appId = target.id))
              },
              onDelete = { target ->
                hubViewModel.deleteApp(
                  appId = target.id,
                  onSuccess = {
                    showMessage("Removed ${target.name}")
                    navController.popBackStack()
                  },
                  onError = { msg -> showMessage(msg) },
                )
              },
              onLaunchWithMode = { target, mode -> launchApp(target, mode) },
              onTogglePin = { target ->
                hubViewModel.togglePinned(target) { msg -> showMessage(msg) }
              },
              onPinToHomeScreen = { target ->
                AppLauncher.pinShortcutToHomeScreen(context, target)
                  .onSuccess { supported ->
                    if (supported) {
                      showMessage("Home screen shortcut requested for ${target.name}")
                    } else {
                      showMessage("Your launcher doesn't support automatic shortcut pinning.")
                    }
                  }
                  .onFailure {
                    showMessage("Unable to create home screen shortcut.")
                  }
              },
              onCopyUrl = { target ->
                AppLauncher.copyUrlToClipboard(context, target.name, target.url)
                showMessage("Copied URL to clipboard")
              },
              onShare = { target ->
                AppLauncher.shareAppLink(context, target.name, target.url)
              },
            )
          }

          composable<SettingsRoute> {
            val savedApps = (appsState as? UiState.Success)?.data.orEmpty()
            SettingsScreen(
              userDisplayName = user.displayName,
              userEmail = user.email,
              savedApps = savedApps,
              preferences = preferences,
              onSetDefaultLaunchMode = hubViewModel::setDefaultLaunchMode,
              onSetCompactLayout = hubViewModel::setCompactLayout,
              onExportApps = {
                AppLauncher.exportAppsAsText(context, savedApps)
              },
              onClearAllApps = {
                hubViewModel.clearAllApps(
                  appIds = savedApps.map { it.id },
                  onSuccess = { showMessage("Cleared all saved apps") },
                  onError = { msg -> showMessage(msg) },
                )
              },
              onSignOut = {
                signOut(
                  credentialManager = credentialManager,
                  scope = scope,
                )
              },
            )
          }
        }
      }
    }
  }
}
