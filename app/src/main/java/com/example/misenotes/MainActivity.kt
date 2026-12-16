package com.example.misenotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.misenotes.navigation.AppNavigation
import com.example.misenotes.ui.theme.MiseNotesTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MiseNotesTheme {
        AppNavigation()
      }
    }
  }
}
