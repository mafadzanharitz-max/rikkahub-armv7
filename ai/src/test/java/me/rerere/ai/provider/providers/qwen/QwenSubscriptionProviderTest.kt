package me.rerere.ai.provider.providers.qwen

import kotlinx.coroutines.runBlocking
import me.rerere.ai.provider.AccountCredentialProvider
import me.rerere.ai.provider.OAuthCredential
import me.rerere.ai.provider.ProviderSetting
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CopyOnWriteArrayList

class QwenSubscriptionProviderTest {
    @Test
    fun `model catalog uses AccountAuth and rotates a rejected bearer once`(): Unit = runBlocking {
        val observedAuthorization = CopyOnWriteArrayList<String?>()
        val client = OkHttpClient.Builder()
            .addNetworkInterceptor { chain ->
                val request = chain.request()
                val authorization = request.header("Authorization")
                observedAuthorization += authorization
                val status = if (authorization == "Bearer old-token") 401 else 200
                val body = if (status == 200) {
                    """{"data":[{"id":"qwen3.5-plus","display_name":"Qwen 3.5 Plus","input_modalities":["text","image"],"context_window_tokens":262144,"thinking_strength":[{"level":"high","budget_tokens":8192}]}]}"""
                } else {
                    "{}"
                }
                Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(status)
                    .message(if (status == 200) "OK" else "Unauthorized")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val credentials = AccountCredentialProvider { _, rejected ->
            if (rejected == "old-token") {
                OAuthCredential(accessToken = "new-token", refreshToken = "rotated", plan = "Plus")
            } else {
                OAuthCredential(accessToken = "old-token", refreshToken = "old-refresh", plan = "Plus")
            }
        }
        val setting = ProviderSetting.QwenSubscription()
        val provider = QwenSubscriptionProvider(client, credentials)

        val models = provider.listModels(setting)

        assertEquals(listOf("Bearer old-token", "Bearer new-token"), observedAuthorization)
        assertEquals(1, models.size)
        assertEquals("qwen3.5-plus", models.single().modelId)
        assertEquals("Qwen 3.5 Plus", models.single().displayName)
        assertEquals(262144, models.single().contextLength)
        assertTrue(models.single().inputModalities.containsAll(listOf(
            me.rerere.ai.provider.Modality.TEXT,
            me.rerere.ai.provider.Modality.IMAGE,
        )))
    }
}
