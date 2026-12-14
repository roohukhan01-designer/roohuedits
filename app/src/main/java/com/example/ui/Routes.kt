package com.example.ui

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data class AddEditAppRoute(val appId: String? = null)

@Serializable
data class AppDetailRoute(val appId: String)

@Serializable
data object SettingsRoute
