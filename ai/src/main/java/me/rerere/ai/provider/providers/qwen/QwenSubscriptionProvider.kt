package me.rerere.ai.provider.providers.qwen

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import me.rerere.ai.provider.AccountCredentialProvider
import me.rerere.ai.provider.Model
import me.rerere.ai.provider.ModelAbility
import me.rerere.ai.provider.Modality
import me.rerere.ai.provider.Provider
import me.rerere.ai.provider.ProviderHttpException
import me.rerere.ai.provider.ProviderSetting
import me.rerere.ai.provider.TextGenerationParams
import me.rerere.ai.provider.TextGenerationResult
import me.rerere.ai.provider.providers.configureAccountAuth
import me.rerere.ai.provider.providers.openai.OpenAIProvider
import me.rerere.ai.provider.providers.withAccountAuthenticator
import me.rerere.ai.ui.StreamChunk
import me.rerere.ai.ui.UIMessage
import me.rerere.ai.util.json
import me.rerere.common.http.await
import okhttp3.OkHttpClient
import okhttp3.Request

internal const val QWEN_SUBSCRIPTION_BASE_URL = "https://api.qwen.ai/compatible-mode/v1"

class QwenSubscriptionProvider(
    private val client: OkHttpClient,
    private val credentials: AccountCredentialProvider,
) : Provider<ProviderSetting.QwenSubscription> {
    override val inputModalities = setOf(Modality.TEXT, Modality.IMAGE)

    override suspend fun listModels(providerSetting: ProviderSetting.QwenSubscription): List<Model> {
        requireActiveSubscription(providerSetting)
        val request = Request.Builder()
            .url("$QWEN_SUBSCRIPTION_BASE_URL/models")
            .get()
            .build()
        val response = accountClient(providerSetting).newCall(request).await()
        return response.use {
            if (!it.isSuccessful) throw ProviderHttpException(it.code)
            val data = json.parseToJsonElement(it.body?.string().orEmpty())
                .jsonObject["data"] as? JsonArray ?: return@use emptyList()
            data.mapNotNull { element ->
                val row = element as? JsonObject ?: return@mapNotNull null
                val id = row["id"]?.jsonPrimitive?.contentOrNull?.takeIf(String::isNotBlank)
                    ?: return@mapNotNull null
                val modalities = row["input_modalities"]?.jsonArray
                    ?.mapNotNull { value ->
                        when (value.jsonPrimitive.contentOrNull) {
                            "text" -> Modality.TEXT
                            "image" -> Modality.IMAGE
                            else -> null
                        }
                    }?.distinct()?.ifEmpty { null } ?: listOf(Modality.TEXT)
                val abilities = buildList {
                    add(ModelAbility.TOOL)
                    if (row["thinking_strength"]?.jsonArray?.isNotEmpty() == true) {
                        add(ModelAbility.REASONING)
                    }
                }
                Model(
                    modelId = id,
                    displayName = row["display_name"]?.jsonPrimitive?.contentOrNull ?: id,
                    inputModalities = modalities,
                    abilities = abilities,
                    contextLength = row["context_window_tokens"]?.jsonPrimitive?.intOrNull
                        ?: 1_000_000,
                )
            }
        }
    }

    override suspend fun generateText(
        providerSetting: ProviderSetting.QwenSubscription,
        messages: List<UIMessage>,
        params: TextGenerationParams,
    ): TextGenerationResult {
        requireActiveSubscription(providerSetting)
        return openAI(providerSetting).generateText(openAISetting(providerSetting), messages, params)
    }

    override suspend fun streamText(
        providerSetting: ProviderSetting.QwenSubscription,
        messages: List<UIMessage>,
        params: TextGenerationParams,
    ): kotlinx.coroutines.flow.Flow<StreamChunk> {
        requireActiveSubscription(providerSetting)
        return openAI(providerSetting).streamText(openAISetting(providerSetting), messages, params)
    }

    private suspend fun requireActiveSubscription(setting: ProviderSetting.QwenSubscription) {
        val credential = credentials.getCredential(setting, rejectedAccessToken = null)
        check(
            credential.plan?.contains("plus", ignoreCase = true) == true ||
                credential.plan?.contains("pro", ignoreCase = true) == true
        ) {
            "An active Qwen Plus or Pro subscription is required."
        }
    }

    /**
     * The shared AccountAuth path supplies the Bearer token and tags requests so a 401
     * can rotate the token pair once. Redirects stay disabled on this credential-bearing client.
     */
    private fun accountClient(setting: ProviderSetting.QwenSubscription): OkHttpClient {
        val clientWithAccountHeaders = client.newBuilder()
            .addInterceptor { chain ->
                val builder = chain.request().newBuilder()
                runBlocking {
                    builder.configureAccountAuth(credentials, setting, setting.customHeaders) {}
                }
                chain.proceed(builder.build())
            }
            .build()
        return clientWithAccountHeaders.withAccountAuthenticator(credentials)
    }

    private fun openAI(setting: ProviderSetting.QwenSubscription) =
        OpenAIProvider(accountClient(setting))

    private fun openAISetting(setting: ProviderSetting.QwenSubscription) =
        ProviderSetting.OpenAI(
            id = setting.id,
            enabled = setting.enabled,
            name = setting.name,
            models = setting.models,
            apiKey = "qwen-account-managed",
            baseUrl = QWEN_SUBSCRIPTION_BASE_URL,
            chatCompletionsPath = "/chat/completions",
        )
}
