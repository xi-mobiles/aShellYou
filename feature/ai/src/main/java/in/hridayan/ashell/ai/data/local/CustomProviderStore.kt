package `in`.hridayan.ashell.ai.data.local

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * User-entered endpoint for the custom OpenAI-compatible provider.
 *
 * The API key itself lives in the encrypted API key repository like every other provider; only
 * the base URL and model name are kept here, in plain preferences, because neither is a secret
 * and the settings screen has to show them back for editing.
 */
data class CustomProviderConfig(
    val baseUrl: String = "",
    val model: String = "",
) {
    val isConfigured: Boolean
        get() = chatCompletionsUrl(baseUrl) != null && model.isNotBlank()

    companion object {
        private const val CHAT_COMPLETIONS_PATH = "/chat/completions"

        /**
         * Resolves what the user typed into the chat-completions endpoint, or null when it cannot
         * be one. Accepts a bare origin (`http://host:8097`), a versioned base
         * (`http://host:8097/v1`) and the full endpoint, because all three are what different
         * OpenAI-compatible servers document as their "base URL".
         */
        fun chatCompletionsUrl(baseUrl: String): String? {
            val trimmed = baseUrl.trim().trimEnd('/')
            if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return null
            val host = trimmed.substringAfter("://").substringBefore('/')
            if (host.isBlank()) return null
            return if (trimmed.endsWith(CHAT_COMPLETIONS_PATH)) {
                trimmed
            } else {
                trimmed + CHAT_COMPLETIONS_PATH
            }
        }
    }
}

@Singleton
class CustomProviderStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _config = MutableStateFlow(
        CustomProviderConfig(
            baseUrl = prefs.getString(KEY_BASE_URL, "").orEmpty(),
            model = prefs.getString(KEY_MODEL, "").orEmpty(),
        )
    )
    val config: StateFlow<CustomProviderConfig> = _config.asStateFlow()

    fun save(baseUrl: String, model: String) {
        val updated = CustomProviderConfig(baseUrl = baseUrl.trim(), model = model.trim())
        prefs.edit {
            putString(KEY_BASE_URL, updated.baseUrl)
            putString(KEY_MODEL, updated.model)
        }
        _config.value = updated
    }

    /** The endpoint to POST to right now, or null when the user has not configured one yet. */
    fun chatCompletionsUrl(): String? = CustomProviderConfig.chatCompletionsUrl(_config.value.baseUrl)

    fun model(): String = _config.value.model

    private companion object {
        const val PREFS_NAME = "custom_provider"
        const val KEY_BASE_URL = "base_url"
        const val KEY_MODEL = "model"
    }
}
