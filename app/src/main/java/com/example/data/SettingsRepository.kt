package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AiProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "keyai_settings")

data class ApiSettings(
  val apiKey: String = "",
  val provider: AiProvider = AiProvider.GEMINI,
  val model: String = AiProvider.GEMINI.defaultModel,
) {
  val hasApiKey: Boolean
    get() = apiKey.isNotBlank()

  val maskedKey: String
    get() {
      val trimmed = apiKey.trim()
      if (trimmed.isEmpty()) return ""
      if (trimmed.length <= 6) return "••••"
      return "••••${trimmed.takeLast(4)}"
    }
}

class SettingsRepository(private val context: Context) {

  private object Keys {
    val API_KEY = stringPreferencesKey("api_key")
    val PROVIDER = stringPreferencesKey("provider")
    val MODEL = stringPreferencesKey("model")
  }

  private val deprecatedGeminiModels =
    setOf("gemini-2.5-flash", "gemini-2.5-pro", "gemini-2.0-flash")

  val settingsFlow: Flow<ApiSettings> =
    context.settingsDataStore.data.map { prefs ->
      val provider = AiProvider.fromName(prefs[Keys.PROVIDER])
      val savedModel = prefs[Keys.MODEL]?.trim().orEmpty()
      val resolvedModel =
        when {
          savedModel.isEmpty() -> provider.defaultModel
          provider == AiProvider.GEMINI && savedModel in deprecatedGeminiModels ->
            provider.defaultModel
          provider == AiProvider.OPENAI && provider.models.none { it.id == savedModel } ->
            provider.defaultModel
          else -> savedModel
        }
      ApiSettings(
        apiKey = prefs[Keys.API_KEY].orEmpty(),
        provider = provider,
        model = resolvedModel,
      )
    }

  suspend fun saveSettings(apiKey: String, provider: AiProvider, model: String) {
    val cleanKey = apiKey.trim()
    val cleanModel = model.trim().ifEmpty { provider.defaultModel }
    context.settingsDataStore.edit { prefs ->
      prefs[Keys.API_KEY] = cleanKey
      prefs[Keys.PROVIDER] = provider.name
      prefs[Keys.MODEL] = cleanModel
    }
  }

  suspend fun clearApiKey() {
    context.settingsDataStore.edit { prefs -> prefs.remove(Keys.API_KEY) }
  }
}
