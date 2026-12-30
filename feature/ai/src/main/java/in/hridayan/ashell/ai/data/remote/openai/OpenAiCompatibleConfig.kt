package `in`.hridayan.ashell.ai.data.remote.openai

import `in`.hridayan.ashell.ai.data.local.CustomProviderStore
import `in`.hridayan.ashell.core.common.constants.UrlConst
import `in`.hridayan.ashell.core.common.domain.provider.LlmProvider

/**
 * Everything that differs between providers speaking the OpenAI chat-completions protocol.
 *
 * Groq and OpenRouter share request shapes, tool-call semantics and SSE framing, so they share a
 * client. Only the endpoint, the attribution headers and a handful of error dialects differ. The
 * custom provider joins the same client; its endpoint is resolved per request because the user
 * can edit it in settings without restarting the app.
 */
internal data class OpenAiCompatibleConfig(
    val provider: LlmProvider,
    val chatCompletionsUrl: () -> String?,
    val extraHeaders: Map<String, String> = emptyMap(),
    /**
     * Per-request timeout overrides; null keeps the shared client's defaults. A self-hosted
     * endpoint can take far longer to first byte than a hosted API, so the custom provider
     * waits minutes instead of failing verification on a slow first response.
     */
    val socketTimeoutMillis: Long? = null,
    val requestTimeoutMillis: Long? = null,
) {
    companion object {
        private const val GROQ_CHAT_COMPLETIONS_URL =
            "https://api.groq.com/openai/v1/chat/completions"
        private const val OPENROUTER_CHAT_COMPLETIONS_URL =
            "https://openrouter.ai/api/v1/chat/completions"

        private const val HEADER_REFERER = "HTTP-Referer"
        private const val HEADER_TITLE = "X-Title"
        private const val APP_TITLE = "aShell You"

        val Groq = OpenAiCompatibleConfig(
            provider = LlmProvider.Groq,
            chatCompletionsUrl = { GROQ_CHAT_COMPLETIONS_URL },
        )

        val OpenRouter = OpenAiCompatibleConfig(
            provider = LlmProvider.OpenRouter,
            chatCompletionsUrl = { OPENROUTER_CHAT_COMPLETIONS_URL },
            extraHeaders = mapOf(
                HEADER_REFERER to UrlConst.URL_GITHUB_REPO,
                HEADER_TITLE to APP_TITLE,
            ),
        )

        fun custom(store: CustomProviderStore) = OpenAiCompatibleConfig(
            provider = LlmProvider.Custom,
            chatCompletionsUrl = store::chatCompletionsUrl,
            socketTimeoutMillis = CUSTOM_SOCKET_TIMEOUT_MILLIS,
            requestTimeoutMillis = CUSTOM_REQUEST_TIMEOUT_MILLIS,
        )

        private const val CUSTOM_SOCKET_TIMEOUT_MILLIS = 180_000L
        private const val CUSTOM_REQUEST_TIMEOUT_MILLIS = 300_000L
    }
}
