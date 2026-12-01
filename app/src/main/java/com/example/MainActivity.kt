package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AiRepository
import com.example.data.SettingsRepository
import com.example.ui.ChatScreen
import com.example.ui.ChatViewModel
import com.example.ui.theme.KeyAiTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val appContext = applicationContext
    val settingsRepository = SettingsRepository(appContext)
    val aiRepository = AiRepository(appContext)
    val factory = ChatViewModel.Factory(settingsRepository, aiRepository)

    setContent {
      KeyAiTheme {
        val chatViewModel: ChatViewModel = viewModel(factory = factory)
        ChatScreen(viewModel = chatViewModel)
      }
    }
  }
}
