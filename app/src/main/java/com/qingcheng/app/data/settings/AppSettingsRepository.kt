package com.qingcheng.app.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

private val Context.settingsDataStore by preferencesDataStore(name = "qingcheng-settings")

enum class AppTheme(val storageValue: String) {
    MINIMAL("minimal"),
    GAME("game");

    companion object {
        fun fromStorage(value: String?): AppTheme =
            entries.firstOrNull { it.storageValue == value } ?: MINIMAL
    }
}

data class ModelSettings(
    val baseUrl: String = "",
    val modelName: String = "",
    val apiKey: String = "",
    val modelDisplayName: String = "",
    val reasoningEffort: String = "",
    val inputModalities: List<String> = emptyList(),
    val outputModalities: List<String> = emptyList(),
) {
    val isConfigured: Boolean
        get() = baseUrl.isNotBlank() && modelName.isNotBlank() && apiKey.isNotBlank()
}

class AppSettingsRepository(
    context: Context,
) {
    private val dataStore = context.applicationContext.settingsDataStore
    private val cipher = ApiKeyCipher()

    suspend fun modelSettings(): ModelSettings {
        val preferences = dataStore.data.first()
        return ModelSettings(
            baseUrl = preferences[BASE_URL].orEmpty(),
            modelName = preferences[MODEL_NAME].orEmpty(),
            modelDisplayName = preferences[MODEL_DISPLAY_NAME].orEmpty(),
            reasoningEffort = preferences[REASONING_EFFORT].orEmpty(),
            inputModalities = preferences[INPUT_MODALITIES].toModalityList(),
            outputModalities = preferences[OUTPUT_MODALITIES].toModalityList(),
            apiKey = withContext(Dispatchers.IO) {
                cipher.decrypt(preferences[ENCRYPTED_API_KEY].orEmpty())
            },
        )
    }

    suspend fun saveModelSettings(settings: ModelSettings) {
        val encryptedKey = withContext(Dispatchers.IO) {
            cipher.encrypt(settings.apiKey.trim())
        }
        dataStore.edit { preferences ->
            preferences[BASE_URL] = settings.baseUrl.trim()
            preferences[MODEL_NAME] = settings.modelName.trim()
            preferences[MODEL_DISPLAY_NAME] = settings.modelDisplayName.trim()
            preferences[REASONING_EFFORT] = settings.reasoningEffort.trim()
            preferences[INPUT_MODALITIES] = settings.inputModalities.joinToString(",")
            preferences[OUTPUT_MODALITIES] = settings.outputModalities.joinToString(",")
            preferences[ENCRYPTED_API_KEY] = encryptedKey
        }
    }

    suspend fun lastUpdateCheckEpochMillis(): Long =
        dataStore.data.first()[LAST_UPDATE_CHECK] ?: 0L

    suspend fun markUpdateChecked(at: Long) {
        dataStore.edit { it[LAST_UPDATE_CHECK] = at }
    }

    suspend fun appTheme(): AppTheme =
        AppTheme.fromStorage(dataStore.data.first()[APP_THEME])

    suspend fun saveAppTheme(theme: AppTheme) {
        dataStore.edit { it[APP_THEME] = theme.storageValue }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val BASE_URL = stringPreferencesKey("model_base_url")
        val MODEL_NAME = stringPreferencesKey("model_name")
        val MODEL_DISPLAY_NAME = stringPreferencesKey("model_display_name")
        val REASONING_EFFORT = stringPreferencesKey("model_reasoning_effort")
        val INPUT_MODALITIES = stringPreferencesKey("model_input_modalities")
        val OUTPUT_MODALITIES = stringPreferencesKey("model_output_modalities")
        val ENCRYPTED_API_KEY = stringPreferencesKey("model_api_key_encrypted")
        val LAST_UPDATE_CHECK = longPreferencesKey("last_update_check")
        val APP_THEME = stringPreferencesKey("app_theme")
    }
}

private fun String?.toModalityList(): List<String> =
    this?.split(',')
        ?.map(String::trim)
        ?.filter(String::isNotBlank)
        ?.takeIf(List<String>::isNotEmpty)
        ?: emptyList()
