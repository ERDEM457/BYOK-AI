package com.example.model

import java.util.UUID

enum class AiProvider(
  val displayName: String,
  val keyHint: String,
  val defaultModel: String,
  val models: List<AiModelOption>,
) {
  GEMINI(
    displayName = "Gemini",
    keyHint = "AIzaSy...",
    defaultModel = "gemini-2.5-flash",
    models =
      listOf(
        AiModelOption(id = "gemini-2.5-flash", label = "Gemini 2.5 Flash"),
        AiModelOption(id = "gemini-2.5-pro", label = "Gemini 2.5 Pro"),
        AiModelOption(id = "gemini-2.0-flash", label = "Gemini 2.0 Flash"),
      ),
  ),
  OPENAI(
    displayName = "OpenAI",
    keyHint = "sk-...",
    defaultModel = "gpt-4o-mini",
    models =
      listOf(
        AiModelOption(id = "gpt-4o-mini", label = "GPT-4o mini"),
        AiModelOption(id = "gpt-4o", label = "GPT-4o"),
      ),
  );

  fun labelForModel(modelId: String): String {
    return models.firstOrNull { it.id == modelId }?.label ?: modelId
  }

  companion object {
    fun fromName(name: String?): AiProvider {
      return entries.firstOrNull { it.name == name } ?: GEMINI
    }
  }
}

data class AiModelOption(val id: String, val label: String)

enum class MessageRole {
  USER,
  ASSISTANT,
}

data class ChatMessage(
  val id: String = UUID.randomUUID().toString(),
  val role: MessageRole,
  val text: String,
  val modelLabel: String? = null,
  val isError: Boolean = false,
  val isAuthError: Boolean = false,
)
