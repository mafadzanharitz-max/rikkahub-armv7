package me.rerere.rikkahub.data.datastore

import me.rerere.ai.provider.ProviderSetting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultProvidersTest {
    @Test
    fun `all requested providers are registered with non-empty API endpoints`() {
        val expected = setOf(
            "OpenAI", "Gemini", "APIMart", "硅基流动", "DeepSeek", "月之暗面",
            "OpenRouter", "Vercel AI Gateway", "阿里云百炼", "火山引擎",
            "智谱AI开放平台", "阶跃星辰", "302.AI", "腾讯Hunyuan", "xAI",
            "MaruCode", "STA1N API🍪", "小力孩文游AI", "钠API", "Sean AI",
            "砂糖酒馆", "MiniMax", "MIMO",
        )
        val actual = DEFAULT_PROVIDERS.filter { it.name in expected }
        assertEquals(expected, actual.map { it.name }.toSet())
        assertEquals(expected.size, actual.size)
        actual.forEach { provider ->
            assertTrue("${provider.name} must use an API-key provider", provider is ProviderSetting.ApiKey)
            val endpoint = (provider as ProviderSetting.ApiKey).baseUrl
            assertTrue("${provider.name} must have an absolute HTTPS endpoint", endpoint.startsWith("https://"))
        }
    }

    @Test
    fun `Sean AI ships the four upstream preset models`() {
        assertEquals(4, SEAN_AI_MODELS.size)
        assertEquals(
            listOf("gemini-3.1-pro", "deepseek-v4.1-flash", "deepseek-v4-pro", "入梦 Flash"),
            SEAN_AI_MODELS.map { it.modelId },
        )
        assertNotNull(DEFAULT_PROVIDERS.firstOrNull { it.name == "Sean AI" })
    }
}
