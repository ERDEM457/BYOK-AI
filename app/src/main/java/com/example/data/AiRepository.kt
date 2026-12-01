package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AiProvider
import com.example.model.ChatMessage
import com.example.model.MessageRole
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

sealed class AiResponseResult {
  data class Success(val text: String) : AiResponseResult()

  data class Failure(val message: String, val isAuthError: Boolean = false) : AiResponseResult()
}

class AiRepository(
  private val context: Context,
  private val geminiService: GeminiApiService = AiNetworkClient.geminiService,
  private val openAiService: OpenAiApiService = AiNetworkClient.openAiService,
) {
  private val errorAdapter by lazy { AiNetworkClient.moshi.adapter(ApiErrorEnvelope::class.java) }

  suspend fun sendChat(
    apiKey: String,
    provider: AiProvider,
    model: String,
    history: List<ChatMessage>,
  ): AiResponseResult =
    withContext(Dispatchers.IO) {
      val trimmedKey = apiKey.trim()
      if (trimmedKey.isEmpty()) {
        return@withContext AiResponseResult.Failure(
          message = context.getString(R.string.error_no_api_key),
          isAuthError = true,
        )
      }

      val cleanHistory = history.filter { !it.isError && it.text.isNotBlank() }

      try {
        when (provider) {
          AiProvider.GEMINI -> callGemini(trimmedKey, model, cleanHistory)
          AiProvider.OPENAI -> callOpenAi(trimmedKey, model, cleanHistory)
        }
      } catch (_: IOException) {
        AiResponseResult.Failure(message = context.getString(R.string.error_network))
      } catch (e: Exception) {
        AiResponseResult.Failure(
          message = context.getString(R.string.error_generic, e.localizedMessage ?: "Bilinmeyen")
        )
      }
    }

  private suspend fun callGemini(
    apiKey: String,
    model: String,
    history: List<ChatMessage>,
  ): AiResponseResult {
    val contents =
      history.map { msg ->
        GeminiContent(
          role = if (msg.role == MessageRole.USER) "user" else "model",
          parts = listOf(GeminiPart(text = msg.text)),
        )
      }

    val response =
      geminiService.generateContent(
        model = model,
        apiKey = apiKey,
        request = GeminiGenerateRequest(contents = contents),
      )

    if (!response.isSuccessful) {
      return mapHttpError(response)
    }

    val text =
      response.body()
        ?.candidates
        ?.firstOrNull()
        ?.content
        ?.parts
        ?.mapNotNull { it.text }
        ?.joinToString(separator = "")
        ?.trim()
        .orEmpty()

    return if (text.isNotEmpty()) {
      AiResponseResult.Success(text)
    } else {
      AiResponseResult.Failure(context.getString(R.string.error_empty_response))
    }
  }

  private suspend fun callOpenAi(
    apiKey: String,
    model: String,
    history: List<ChatMessage>,
  ): AiResponseResult {
    val messages =
      history.map { msg ->
        OpenAiMessage(
          role = if (msg.role == MessageRole.USER) "user" else "assistant",
          content = msg.text,
        )
      }

    val response =
      openAiService.createChatCompletion(
        authorization = "Bearer $apiKey",
        request = OpenAiChatRequest(model = model, messages = messages),
      )

    if (!response.isSuccessful) {
      return mapHttpError(response)
    }

    val text = response.body()?.choices?.firstOrNull()?.message?.content?.trim().orEmpty()
    return if (text.isNotEmpty()) {
      AiResponseResult.Success(text)
    } else {
      AiResponseResult.Failure(context.getString(R.string.error_empty_response))
    }
  }

  private fun <T> mapHttpError(response: Response<T>): AiResponseResult.Failure {
    val code = response.code()
    val rawError = response.errorBody()?.string()
    val serverMessage =
      rawError?.let { body ->
        runCatching { errorAdapter.fromJson(body)?.error?.message }.getOrNull()
      }

    val isAuth =
      code == 401 ||
        code == 403 ||
        (code == 400 && serverMessage?.contains("API key", ignoreCase = true) == true)

    val friendlyMessage =
      when {
        isAuth -> context.getString(R.string.error_invalid_key)
        code == 429 -> context.getString(R.string.error_rate_limit)
        !serverMessage.isNullOrBlank() -> serverMessage
        else -> context.getString(R.string.error_generic, "HTTP $code")
      }
    return AiResponseResult.Failure(message = friendlyMessage, isAuthError = isAuth)
  }
}
