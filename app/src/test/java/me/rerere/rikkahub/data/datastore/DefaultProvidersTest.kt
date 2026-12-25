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
            "OpenAI", "Gemini", "AI21 Studio", "APIMart", "SiliconFlow", "DeepSeek", "Moonshot AI (Kimi)",
            "OpenRouter", "Vercel AI Gateway", "Alibaba Cloud Bailian", "Volcano Engine (Ark)",
            "Zhipu AI (GLM)", "StepFun", "302.AI", "Tencent Hunyuan", "xAI",
            "MaruCode", "STA1N API🍪", "XiaoLiHai RP AI", "NaAPI", "Sean AI",
            "Shatang Tavern", "MiniMax", "MIMO", "Groq", "Cerebras", "NVIDIA NIM", "Mistral AI", "SambaNova", "Together AI", "Cohere", "Hugging Face", "Fireworks AI", "Hyperbolic", "Chutes AI", "Scaleway AI", "Novita AI", "DeepInfra",
        )
        val actual = DEFAULT_PROVIDERS.filter { it.name in expected }
        assertEquals(expected, actual.map { it.name }.toSet())
        assertEquals(expected.size, actual.size)
        assertEquals("AI21 Studio", "https://api.ai21.com/studio/v1", (actual.first { it.name == "AI21 Studio" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals(
            listOf("jamba-large", "jamba-mini"),
            (actual.first { it.name == "AI21 Studio" } as ProviderSetting.OpenAI).models.map { it.modelId },
        )
        assertEquals("Groq", "https://api.groq.com/openai/v1", (actual.first { it.name == "Groq" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("Cerebras", "https://api.cerebras.ai/v1", (actual.first { it.name == "Cerebras" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("NVIDIA NIM", "https://integrate.api.nvidia.com/v1", (actual.first { it.name == "NVIDIA NIM" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("Mistral AI", "https://api.mistral.ai/openai/v1", (actual.first { it.name == "Mistral AI" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("SambaNova", "https://api.sambanova.ai/v1", (actual.first { it.name == "SambaNova" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("Together AI", "https://api.together.ai/v1", (actual.first { it.name == "Together AI" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("Cohere", "https://api.cohere.ai/compatibility/v1", (actual.first { it.name == "Cohere" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("Hugging Face", "https://router.huggingface.co/v1", (actual.first { it.name == "Hugging Face" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("Fireworks AI", "https://api.fireworks.ai/inference/v1", (actual.first { it.name == "Fireworks AI" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("Hyperbolic", "https://api.hyperbolic.ai/inference/v1", (actual.first { it.name == "Hyperbolic" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("Chutes AI", "https://llm.chutes.ai/v1", (actual.first { it.name == "Chutes AI" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("Scaleway AI", "https://api.scaleway.ai/v1", (actual.first { it.name == "Scaleway AI" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("Novita AI", "https://api.novita.ai/openai/v1", (actual.first { it.name == "Novita AI" } as ProviderSetting.OpenAI).baseUrl)
        assertEquals("DeepInfra", "https://api.deepinfra.com/v1/openai", (actual.first { it.name == "DeepInfra" } as ProviderSetting.OpenAI).baseUrl)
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
            listOf("gemini-3.1-pro", "deepseek-v4.1-flash", "deepseek-v4-pro", "\u5165\u68a6 Flash"),
            SEAN_AI_MODELS.map { it.modelId },
        )
        assertNotNull(DEFAULT_PROVIDERS.firstOrNull { it.name == "Sean AI" })
    }
}
