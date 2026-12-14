package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.RoohuHubApp
import com.example.ui.theme.RoohuHubTheme
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    runCatching {
      if (FirebaseApp.getApps(this).isEmpty()) {
        FirebaseApp.initializeApp(this)
      }
    }.onFailure { error ->
      Log.e("MainActivity", "FirebaseApp initialization failed", error)
    }
    enableEdgeToEdge()
    setContent {
      RoohuHubTheme {
        RoohuHubApp()
      }
    }
  }
}
