package me.rerere.rikkahub.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class AIIconMatcherTest {
    @Test
    fun `target provider names resolve to their upstream icon assets`() {
        val expected = mapOf(
            "APIMart" to "apimart.svg",
            "OpenAI" to "openai.svg",
            "Gemini" to "gemini-color.svg",
            "硅基流动" to "siliconflow.svg",
            "DeepSeek" to "deepseek-color.svg",
            "月之暗面" to "moonshot.svg",
            "OpenRouter" to "openrouter.svg",
            "Vercel AI Gateway" to "vercel.svg",
            "阿里云百炼" to "alibabacloud-color.svg",
            "火山引擎" to "bytedance-color.svg",
            "智谱AI开放平台" to "zhipu-color.svg",
            "阶跃星辰" to "stepfun-color.svg",
            "302.AI" to "302ai.svg",
            "腾讯Hunyuan" to "hunyuan-color.svg",
            "xAI" to "xai.svg",
            "STA1N API🍪" to "sta1n.png",
            "小力孩文游AI" to "xiaolihai.png",
            "钠API" to "naapi-color.svg",
            "Sean AI" to "seanai-color.svg",
            "砂糖酒馆" to "shatang.png",
            "MaruCode" to "marucode.svg",
            "MiniMax" to "minimax-color.svg",
            "MIMO" to "xiaomimimo.svg",
            "DeepInfra" to "deepinfra-color.svg",
            "Novita AI" to "novita-color.svg",
            "Scaleway AI" to "scaleway.svg",
            "Kluster AI" to "kluster-color.svg",
            "Chutes AI" to "chutes.svg",
            "Hyperbolic" to "hyperbolic-color.svg",
            "Fireworks AI" to "fireworks-color.svg",
            "Hugging Face" to "huggingface-color.svg",
            "Cohere" to "cohere-color.svg",
            "Together AI" to "together-color.svg",
            "SambaNova" to "sambanova.svg",
            "Mistral AI" to "mistral-color.svg",
            "NVIDIA NIM" to "nvidia-color.svg",
            "Cerebras" to "cerebras-color.svg",
            "Groq" to "groq.svg",
        )
        expected.forEach { (provider, icon) ->
            assertEquals(provider, icon, computeAIIconByName(provider))
        }
    }

    @Test
    fun `Sean AI preset models resolve to Sean AI icon`() {
        listOf("Sean AI", "SeanAI", "入梦 Flash").forEach { name ->
            assertEquals(name, "seanai-color.svg", computeAIIconByName(name))
        }
    }

    @Test
    fun `Sugar Tavern is distinct from generic Tavern icon`() {
        assertEquals("shatang.png", computeAIIconByName("砂糖酒馆"))
    }
}
