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
    defaultModel = "gemini-3.8-flash",
    models =
      listOf(
        AiModelOption(id = "gemini-3.8-flash", label = "Gemini 3.8 Flash"),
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
    return models.firstOrNull { it.id == modelId }?.label ?: formatModelDisplayName(modelId)
  }

  companion object {
    fun fromName(name: String?): AiProvider {
      return entries.firstOrNull { it.name == name } ?: GEMINI
    }

    fun formatModelDisplayName(modelId: String): String {
      return modelId
        .removePrefix("models/")
        .split("-")
        .joinToString(" ") { part ->
          when {
            part.equals("gpt", ignoreCase = true) -> "GPT"
            part.equals("mini", ignoreCase = true) -> "mini"
            part.firstOrNull()?.isLetter() == true ->
              part.replaceFirstChar { it.uppercaseChar() }
            else -> part
          }
        }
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
