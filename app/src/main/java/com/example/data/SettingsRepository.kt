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

  val settingsFlow: Flow<ApiSettings> =
    context.settingsDataStore.data.map { prefs ->
      val provider = AiProvider.fromName(prefs[Keys.PROVIDER])
      val savedModel = prefs[Keys.MODEL]
      val validModel =
        if (savedModel != null && provider.models.any { it.id == savedModel }) {
          savedModel
        } else {
          provider.defaultModel
        }
      ApiSettings(
        apiKey = prefs[Keys.API_KEY].orEmpty(),
        provider = provider,
        model = validModel,
      )
    }

  suspend fun saveSettings(apiKey: String, provider: AiProvider, model: String) {
    val cleanKey = apiKey.trim()
    val validModel =
      if (provider.models.any { it.id == model }) model else provider.defaultModel
    context.settingsDataStore.edit { prefs ->
      prefs[Keys.API_KEY] = cleanKey
      prefs[Keys.PROVIDER] = provider.name
      prefs[Keys.MODEL] = validModel
    }
  }

  suspend fun clearApiKey() {
    context.settingsDataStore.edit { prefs -> prefs.remove(Keys.API_KEY) }
  }
}
