package com.example.data

import com.squareup.moshi.JsonClass

// --- Gemini API DTOs ---

@JsonClass(generateAdapter = true)
data class GeminiGenerateRequest(val contents: List<GeminiContent>)

@JsonClass(generateAdapter = true)
data class GeminiContent(val role: String, val parts: List<GeminiPart>)

@JsonClass(generateAdapter = true)
data class GeminiPart(val text: String? = null)

@JsonClass(generateAdapter = true)
data class GeminiGenerateResponse(val candidates: List<GeminiCandidate>? = null)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(val content: GeminiContent? = null)

@JsonClass(generateAdapter = true)
data class GeminiModelsResponse(val models: List<GeminiModelInfo>? = null)

@JsonClass(generateAdapter = true)
data class GeminiModelInfo(
  val name: String,
  val displayName: String? = null,
  val supportedGenerationMethods: List<String>? = null,
)

// --- OpenAI API DTOs ---

@JsonClass(generateAdapter = true)
data class OpenAiChatRequest(val model: String, val messages: List<OpenAiMessage>)

@JsonClass(generateAdapter = true)
data class OpenAiMessage(val role: String, val content: String)

@JsonClass(generateAdapter = true)
data class OpenAiChatResponse(val choices: List<OpenAiChoice>? = null)

@JsonClass(generateAdapter = true)
data class OpenAiChoice(val message: OpenAiMessage? = null)

// --- Shared Error DTO ---

@JsonClass(generateAdapter = true)
data class ApiErrorEnvelope(val error: ApiErrorBody? = null)

@JsonClass(generateAdapter = true)
data class ApiErrorBody(
  val code: Any? = null,
  val message: String? = null,
  val status: String? = null,
)
