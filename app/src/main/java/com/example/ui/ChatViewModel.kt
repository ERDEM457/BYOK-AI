package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AiRepository
import com.example.data.AiResponseResult
import com.example.data.ApiSettings
import com.example.data.SettingsRepository
import com.example.model.AiModelOption
import com.example.model.AiProvider
import com.example.model.ChatMessage
import com.example.model.MessageRole
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatUiState(
  val settings: ApiSettings = ApiSettings(),
  val messages: List<ChatMessage> = emptyList(),
  val promptInput: String = "",
  val isLoading: Boolean = false,
  val isKeySheetVisible: Boolean = false,
  val availableModels: List<AiModelOption> = AiProvider.GEMINI.models,
  val isRefreshingModels: Boolean = false,
)

sealed interface ChatUiEvent {
  data class ShowSnackbar(val messageResId: Int) : ChatUiEvent
}

class ChatViewModel(
  private val settingsRepository: SettingsRepository,
  private val aiRepository: AiRepository,
) : ViewModel() {

  private val messagesFlow = MutableStateFlow<List<ChatMessage>>(emptyList())
  private val promptInputFlow = MutableStateFlow("")
  private val isLoadingFlow = MutableStateFlow(false)
  private val isKeySheetVisibleFlow = MutableStateFlow(false)
  private val availableModelsFlow = MutableStateFlow(AiProvider.GEMINI.models)
  private val isRefreshingModelsFlow = MutableStateFlow(false)

  private val _events = MutableSharedFlow<ChatUiEvent>()
  val events: SharedFlow<ChatUiEvent> = _events.asSharedFlow()

  val uiState: StateFlow<ChatUiState> =
    combine(
        settingsRepository.settingsFlow,
        messagesFlow,
        promptInputFlow,
        isLoadingFlow,
        isKeySheetVisibleFlow,
        availableModelsFlow,
        isRefreshingModelsFlow,
      ) { values ->
        val settings = values[0] as ApiSettings
        val messages = values[1] as List<ChatMessage>
        val promptInput = values[2] as String
        val isLoading = values[3] as Boolean
        val isSheetVisible = values[4] as Boolean
        @Suppress("UNCHECKED_CAST")
        val models = values[5] as List<AiModelOption>
        val isRefreshingModels = values[6] as Boolean

        ChatUiState(
          settings = settings,
          messages = messages,
          promptInput = promptInput,
          isLoading = isLoading,
          isKeySheetVisible = isSheetVisible,
          availableModels = models,
          isRefreshingModels = isRefreshingModels,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChatUiState(),
      )

  fun onPromptInputChanged(newValue: String) {
    promptInputFlow.value = newValue
  }

  fun openKeySheet() {
    val current = uiState.value.settings
    availableModelsFlow.value = current.provider.models
    isKeySheetVisibleFlow.value = true
    if (current.hasApiKey && current.provider == AiProvider.GEMINI) {
      refreshModels(current.apiKey, current.provider)
    }
  }

  fun closeKeySheet() {
    isKeySheetVisibleFlow.value = false
  }

  fun refreshModels(apiKey: String, provider: AiProvider) {
    if (provider != AiProvider.GEMINI) {
      availableModelsFlow.value = provider.models
      return
    }
    if (apiKey.isBlank()) {
      availableModelsFlow.value = provider.models
      return
    }
    viewModelScope.launch {
      isRefreshingModelsFlow.value = true
      val fetched = aiRepository.fetchAvailableModels(apiKey, provider)
      availableModelsFlow.value = fetched
      isRefreshingModelsFlow.value = false
    }
  }

  fun saveApiKeySettings(apiKey: String, provider: AiProvider, model: String, snackbarResId: Int) {
    viewModelScope.launch {
      settingsRepository.saveSettings(apiKey = apiKey, provider = provider, model = model)
      isKeySheetVisibleFlow.value = false
      _events.emit(ChatUiEvent.ShowSnackbar(snackbarResId))
    }
  }

  fun removeApiKey(snackbarResId: Int) {
    viewModelScope.launch {
      settingsRepository.clearApiKey()
      isKeySheetVisibleFlow.value = false
      _events.emit(ChatUiEvent.ShowSnackbar(snackbarResId))
    }
  }

  fun sendMessage(overridePrompt: String? = null, missingKeySnackbarResId: Int) {
    if (isLoadingFlow.value) return
    val currentState = uiState.value
    val textToSend = (overridePrompt ?: currentState.promptInput).trim()
    if (textToSend.isEmpty()) return

    if (!currentState.settings.hasApiKey) {
      if (overridePrompt != null) {
        promptInputFlow.value = overridePrompt
      }
      openKeySheet()
      viewModelScope.launch { _events.emit(ChatUiEvent.ShowSnackbar(missingKeySnackbarResId)) }
      return
    }

    if (overridePrompt == null) {
      promptInputFlow.value = ""
    }

    val userMessage = ChatMessage(role = MessageRole.USER, text = textToSend)
    val updatedHistory = messagesFlow.value.filterNot { it.isError } + userMessage
    messagesFlow.value = updatedHistory

    executeCompletion(history = updatedHistory, settings = currentState.settings)
  }

  fun retryLastMessage(missingKeySnackbarResId: Int) {
    if (isLoadingFlow.value) return
    val currentState = uiState.value
    if (!currentState.settings.hasApiKey) {
      openKeySheet()
      viewModelScope.launch { _events.emit(ChatUiEvent.ShowSnackbar(missingKeySnackbarResId)) }
      return
    }

    val historyWithoutTrailingError = messagesFlow.value.dropLastWhile { it.isError }
    if (historyWithoutTrailingError.none { it.role == MessageRole.USER }) return

    messagesFlow.value = historyWithoutTrailingError
    executeCompletion(history = historyWithoutTrailingError, settings = currentState.settings)
  }

  fun clearChat() {
    if (isLoadingFlow.value) return
    messagesFlow.value = emptyList()
  }

  private fun executeCompletion(history: List<ChatMessage>, settings: ApiSettings) {
    viewModelScope.launch {
      isLoadingFlow.value = true
      val modelLabel = settings.provider.labelForModel(settings.model)
      when (
        val result =
          aiRepository.sendChat(
            apiKey = settings.apiKey,
            provider = settings.provider,
            model = settings.model,
            history = history,
          )
      ) {
        is AiResponseResult.Success -> {
          messagesFlow.update { current ->
            current +
              ChatMessage(
                role = MessageRole.ASSISTANT,
                text = result.text,
                modelLabel = modelLabel,
              )
          }
        }
        is AiResponseResult.Failure -> {
          messagesFlow.update { current ->
            current +
              ChatMessage(
                role = MessageRole.ASSISTANT,
                text = result.message,
                modelLabel = modelLabel,
                isError = true,
                isAuthError = result.isAuthError,
              )
          }
        }
      }
      isLoadingFlow.value = false
    }
  }

  class Factory(
    private val settingsRepository: SettingsRepository,
    private val aiRepository: AiRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return ChatViewModel(settingsRepository, aiRepository) as T
    }
  }
}
