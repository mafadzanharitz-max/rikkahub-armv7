package me.rerere.ai.provider

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.toList
import me.rerere.ai.provider.providers.openai.OpenAIProvider
import me.rerere.ai.ui.UIMessage
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.atomic.AtomicReference

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class OpenAICompatibleProviderIntegrationTest {
    @Test
    fun `new OpenAI compatible presets send chat requests and decode SSE deltas`(): Unit = runBlocking {
        val presets = listOf(
            "APIMart" to "https://api.apimart.ai/v1",
            "STA1N API🍪" to "https://sta1n.ai/v1",
            "小力孩文游AI" to "https://wen.ygxnhzy.cn/v1",
            "钠API" to "https://naapi.cc/v1",
            "Sean AI" to "https://api.seanaiai.org/v1",
            "砂糖酒馆" to "https://ai.ota1245.top/v1",
        )
        val params = TextGenerationParams(model = Model(modelId = "test-model"))
        val messages = listOf(UIMessage.user("hello"))

        presets.forEach { (name, baseUrl) ->
            val setting = ProviderSetting.OpenAI(
                name = name,
                baseUrl = baseUrl,
                apiKey = "test-key",
            )
            val captured = AtomicReference<Request>()
            val response = """
                {"id":"chatcmpl-test","model":"test-model","choices":[{"message":{"role":"assistant","content":"hello"},"finish_reason":"stop"}]}
            """.trimIndent()
            val provider = OpenAIProvider(clientReturning(response, "application/json", captured))

            val result = provider.generateText(setting, messages, params)
            assertEquals("$name response model", "test-model", result.model)
            assertEquals("$name chat endpoint", "$baseUrl/chat/completions", captured.get().url.toString())
            assertEquals("$name authorization", "Bearer test-key", captured.get().header("Authorization"))

            val streamClient = clientReturning(
                """
                    data: {"id":"chatcmpl-test","object":"chat.completion.chunk","model":"test-model","choices":[{"index":0,"delta":{"content":"hello"},"finish_reason":null}]}

                    data: [DONE]

                """.trimIndent(),
                "text/event-stream",
            )
            val chunks = OpenAIProvider(streamClient).streamText(setting, messages, params).toList()
            assertTrue("$name should emit at least one SSE chunk", chunks.isNotEmpty())
        }
    }

    @Test
    fun `MaruCode Responses API preset decodes SSE text deltas`(): Unit = runBlocking {
        val setting = ProviderSetting.OpenAI(
            name = "MaruCode",
            baseUrl = "https://api.muteki.site/v1",
            apiKey = "test-key",
            useResponseApi = true,
        )
        val captured = AtomicReference<Request>()
        val stream = """
            event: response.output_text.delta
            data: {"type":"response.output_text.delta","item_id":"item_1","delta":"hello"}

            data: [DONE]

        """.trimIndent()
        val provider = OpenAIProvider(clientReturning(stream, "text/event-stream", captured))
        val chunks = provider.streamText(
            setting,
            listOf(UIMessage.user("hello")),
            TextGenerationParams(model = Model(modelId = "test-model")),
        ).toList()

        assertEquals("https://api.muteki.site/v1/responses", captured.get().url.toString())
        assertTrue("MaruCode should emit at least one Responses API SSE chunk", chunks.isNotEmpty())
    }

    @Test
    fun `new OpenAI compatible presets surface HTTP status errors`(): Unit = runBlocking {
        val presets = listOf(
            "APIMart" to "https://api.apimart.ai/v1",
            "MaruCode" to "https://api.muteki.site/v1",
            "STA1N API🍪" to "https://sta1n.ai/v1",
            "小力孩文游AI" to "https://wen.ygxnhzy.cn/v1",
            "钠API" to "https://naapi.cc/v1",
            "Sean AI" to "https://api.seanaiai.org/v1",
            "砂糖酒馆" to "https://ai.ota1245.top/v1",
        )

        presets.forEach { (name, baseUrl) ->
            val setting = ProviderSetting.OpenAI(
                name = name,
                baseUrl = baseUrl,
                apiKey = "test-key",
                useResponseApi = name == "MaruCode",
            )
            val provider = OpenAIProvider(
                clientReturning(
                    """{"error":{"message":"mock unauthorized"}}""",
                    "application/json",
                    statusCode = 401,
                )
            )
            val failure = runCatching {
                provider.generateText(
                    setting,
                    listOf(UIMessage.user("hello")),
                    TextGenerationParams(model = Model(modelId = "test-model")),
                )
            }.exceptionOrNull()

            assertTrue("$name should throw ProviderHttpException, got $failure", failure is ProviderHttpException)
            assertEquals("$name HTTP status", 401, (failure as ProviderHttpException).statusCode)
        }
    }

    private fun clientReturning(
        body: String,
        mediaType: String,
        captured: AtomicReference<Request>? = null,
        statusCode: Int = 200,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            captured?.set(chain.request())
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(statusCode)
                .message(if (statusCode in 200..299) "OK" else "Unauthorized")
                .body(body.toResponseBody("$mediaType; charset=utf-8".toMediaType()))
                .build()
        }
        .build()
}
