package me.rerere.ai.provider.providers.qwen

import kotlinx.coroutines.runBlocking
import me.rerere.ai.provider.AccountCredentialProvider
import me.rerere.ai.provider.Modality
import me.rerere.ai.provider.OAuthCredential
import me.rerere.ai.provider.ProviderSetting
import me.rerere.ai.provider.providers.AccountTokenAuthenticator
import me.rerere.ai.provider.providers.configureAccountAuth
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QwenSubscriptionProviderTest {
    @Test
    fun `model catalog parses the Qwen model metadata`(): Unit = runBlocking {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                val body = """{"data":[{"id":"qwen3.5-plus","display_name":"Qwen 3.5 Plus","input_modalities":["text","image"],"context_window_tokens":262144,"thinking_strength":[{"level":"high","budget_tokens":8192}]}]}"""
                Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val credentials = AccountCredentialProvider { _, _ ->
            OAuthCredential(accessToken = "old-token", refreshToken = "old-refresh", plan = "Plus")
        }
        val setting = ProviderSetting.QwenSubscription()
        val provider = QwenSubscriptionProvider(client, credentials)

        val models = provider.listModels(setting)

        assertEquals(1, models.size)
        assertEquals("qwen3.5-plus", models.single().modelId)
        assertEquals("Qwen 3.5 Plus", models.single().displayName)
        assertEquals(262144, models.single().contextLength)
        assertTrue(models.single().inputModalities.containsAll(listOf(
            Modality.TEXT,
            Modality.IMAGE,
        )))
    }

    @Test
    fun accountAuthRotatesARejectedQwenBearerExactlyOnce(): Unit = runBlocking {
        val rejectedTokens = mutableListOf<String?>()
        val setting = ProviderSetting.QwenSubscription()
        val credentials = AccountCredentialProvider { _, rejected ->
            rejectedTokens += rejected
            if (rejected == "old-token") {
                OAuthCredential(accessToken = "new-token", refreshToken = "rotated", plan = "Plus")
            } else {
                OAuthCredential(accessToken = "old-token", refreshToken = "old-refresh", plan = "Plus")
            }
        }
        val requestBuilder = Request.Builder().url("https://api.qwen.ai/models")
        requestBuilder.configureAccountAuth(credentials, setting, emptyList()) {}
        val rejectedRequest = requestBuilder.build()
        val rejectedResponse = Response.Builder()
            .request(rejectedRequest)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .body("{}".toResponseBody("application/json".toMediaType()))
            .build()

        val retry = AccountTokenAuthenticator(credentials).authenticate(null, rejectedResponse)

        assertNotNull(retry)
        assertEquals("Bearer new-token", retry?.header("Authorization"))
        assertEquals(listOf(null, "old-token"), rejectedTokens)

        val priorResponse = rejectedResponse.newBuilder().body(null).build()
        val repeatedUnauthorized = Response.Builder()
            .request(requireNotNull(retry))
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .body("{}".toResponseBody("application/json".toMediaType()))
            .priorResponse(priorResponse)
            .build()

        assertNull(AccountTokenAuthenticator(credentials).authenticate(null, repeatedUnauthorized))
        assertEquals("A rejected Qwen token must only trigger one refresh", 2, rejectedTokens.size)
    }
}
