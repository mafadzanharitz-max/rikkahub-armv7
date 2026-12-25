package me.rerere.rikkahub.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class AIIconMatcherTest {
    @Test
    fun `target provider names resolve to their upstream icon assets`() {
        val expected = mapOf(
            "APIMart" to "apimart.svg",
            "OpenAI" to "openai.svg",
            "AI21 Studio" to "ai21.svg",
            "Claude" to "claude-color.svg",
            "Anthropic" to "anthropic.svg",
            "Gemini" to "gemini-color.svg",
            "SiliconFlow" to "siliconflow.svg",
            "DeepSeek" to "deepseek-color.svg",
            "Moonshot AI (Kimi)" to "moonshot.svg",
            "OpenRouter" to "openrouter.svg",
            "Vercel AI Gateway" to "vercel.svg",
            "Alibaba Cloud Bailian" to "alibabacloud-color.svg",
            "Volcano Engine (Ark)" to "bytedance-color.svg",
            "Zhipu AI (GLM)" to "zhipu-color.svg",
            "StepFun" to "stepfun-color.svg",
            "302.AI" to "302ai.svg",
            "Tencent Hunyuan" to "hunyuan-color.svg",
            "xAI" to "xai.svg",
            "STA1N API🍪" to "sta1n.png",
            "XiaoLiHai RP AI" to "xiaolihai.png",
            "NaAPI" to "naapi-color.svg",
            "Sean AI" to "seanai-color.svg",
            "Shatang Tavern" to "shatang.png",
            "MaruCode" to "marucode.svg",
            "MiniMax" to "minimax-color.svg",
            "MIMO" to "xiaomimimo.svg",
            "DeepInfra" to "deepinfra-color.svg",
            "Novita AI" to "novita-color.svg",
            "Scaleway AI" to "scaleway.svg",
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
        listOf("Sean AI", "SeanAI", "Dream Flash").forEach { name ->
            assertEquals(name, "seanai-color.svg", computeAIIconByName(name))
        }
    }

    @Test
    fun `Sugar Tavern is distinct from generic Tavern icon`() {
        assertEquals("shatang.png", computeAIIconByName("Shatang Tavern"))
    }
}
