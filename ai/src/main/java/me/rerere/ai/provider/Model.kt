package me.rerere.ai.provider

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class Model(
    val modelId: String = "",
    val displayName: String = "",
    val id: Uuid = Uuid.random(),
    val type: ModelType = ModelType.CHAT,
    val customHeaders: List<CustomHeader> = emptyList(),
    val customBodies: List<CustomBody> = emptyList(),
    val inputModalities: List<Modality> = listOf(Modality.TEXT),
    val outputModalities: List<Modality> = listOf(Modality.TEXT),
    val abilities: List<ModelAbility> = emptyList(),
    val tools: Set<BuiltInTools> = emptySet(),
    val providerOverwrite: ProviderSetting? = null,
    // Ordered, explicit cross-provider fallback model references.
    val fallbackModels: List<ModelFallbackReference> = emptyList(),
    // Context-window size in tokens.
    val contextLength: Int = 1_000_000,
)

@Serializable
data class ModelFallbackReference(
    val providerId: Uuid,
    /** Stable internal [Model.id] of the model entry in the referenced provider. */
    val modelId: Uuid,
)

/**
 * Resolve explicitly configured fallback models in their configured order.
 *
 * Invalid, inactive, duplicate, primary, and unavailable references are ignored.
 * The resolver is pure and never guesses equivalent models across providers.
 */
data class ResolvedModelFallback(
    val providerSetting: ProviderSetting,
    val model: Model,
)

const val MAX_MODEL_FALLBACK_CANDIDATES = 3

fun resolveModelFallbacks(
    primaryProviderId: Uuid,
    primaryModel: Model,
    providers: List<ProviderSetting>,
): List<ResolvedModelFallback> {
    val seen = mutableSetOf(primaryProviderId to primaryModel.id)
    val providersById = providers.associateBy { it.id }
    return primaryModel.fallbackModels.asSequence()
        .filter { seen.add(it.providerId to it.modelId) }
        .mapNotNull { reference ->
            val provider = providersById[reference.providerId]
                ?.takeIf { it.enabled }
                ?: return@mapNotNull null
            val model = provider.models.firstOrNull { it.id == reference.modelId }
                ?: return@mapNotNull null
            ResolvedModelFallback(provider, model)
        }
        .take(MAX_MODEL_FALLBACK_CANDIDATES)
        .toList()
}

/**
 * Filter models by space-separated keywords, ignoring case. Every keyword must match part of the model ID or display name,
 * in any order. Return the original list when no keywords are provided.
 */
fun List<Model>.filterByKeywords(query: String): List<Model> {
    val keywords = query.split(" ").filter { it.isNotBlank() }
    if (keywords.isEmpty()) return this
    return filter { model ->
        keywords.all { keyword ->
            model.modelId.contains(keyword, ignoreCase = true) ||
                model.displayName.contains(keyword, ignoreCase = true)
        }
    }
}

@Serializable
enum class ModelType {
    CHAT,
    IMAGE,
    EMBEDDING,
}

@Serializable
enum class Modality {
    TEXT,
    IMAGE,
    AUDIO,
    VIDEO,
}

@Serializable
enum class ModelAbility {
    TOOL,
    REASONING,
}

// Built-in tool options provided by a model (provider).
@Serializable
sealed class BuiltInTools {
    // https://ai.google.dev/gemini-api/docs/google-search?hl=zh-cn
    @Serializable
    @SerialName("search")
    data object Search : BuiltInTools()

    // https://ai.google.dev/gemini-api/docs/url-context?hl=zh-cn
    @Serializable
    @SerialName("url_context")
    data object UrlContext : BuiltInTools()

    @Serializable
    @SerialName("image_generation")
    data object ImageGeneration : BuiltInTools()
}
