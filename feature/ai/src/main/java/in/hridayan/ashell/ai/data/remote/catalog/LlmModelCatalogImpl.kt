package `in`.hridayan.ashell.ai.data.remote.catalog

import `in`.hridayan.ashell.ai.data.local.CustomProviderStore
import `in`.hridayan.ashell.core.common.domain.model.ai.ModelTier
import `in`.hridayan.ashell.core.common.domain.provider.LlmModelCatalog
import `in`.hridayan.ashell.core.common.domain.provider.LlmProvider
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Serves each provider's fallback chain from its live catalog, local cache, or static seed floor.
 */
@Singleton
class LlmModelCatalogImpl @Inject constructor(
    private val geminiModelCatalog: GeminiModelCatalog,
    private val groqModelCatalog: GroqModelCatalog,
    private val openRouterModelCatalog: OpenRouterModelCatalog,
    private val customProviderStore: CustomProviderStore,
) : LlmModelCatalog {

    override suspend fun chain(
        provider: LlmProvider,
        tier: ModelTier,
        toolsRequired: Boolean,
        preferReasoning: Boolean,
    ): List<String> = when (provider) {
        LlmProvider.Gemini -> geminiModelCatalog.chain(tier, toolsRequired, preferReasoning)
        LlmProvider.Groq -> groqModelCatalog.chain(tier, toolsRequired, preferReasoning)
        LlmProvider.OpenRouter -> openRouterModelCatalog.chain(tier, toolsRequired, preferReasoning)

        // The custom provider has exactly the one model the user typed; there is no catalog to
        // fall back through, and an empty chain surfaces as provider-not-configured.
        LlmProvider.Custom -> listOf(customProviderStore.model()).filter { it.isNotBlank() }
    }
}
