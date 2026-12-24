package me.rerere.ai.provider

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import me.rerere.ai.util.json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderSettingCompatibilityTest {
    @Test
    fun `legacy OpenAI provider JSON round trips without losing persisted fields`() {
        val legacyPayload = """
            {
              "type": "openai",
              "id": "1eeea727-9ee5-4cae-93e6-6fb01a4d051e",
              "enabled": true,
              "name": "Legacy Gateway",
              "apiKey": "legacy-secret",
              "baseUrl": "https://legacy.example/v1",
              "chatCompletionsPath": "/chat/completions",
              "useResponseApi": false,
              "includeHistoryReasoning": true,
              "responsesPath": "/responses"
            }
        """.trimIndent()

        val decoded = json.decodeFromString<ProviderSetting>(legacyPayload)
        assertTrue(decoded is ProviderSetting.OpenAI)
        decoded as ProviderSetting.OpenAI
        assertEquals("Legacy Gateway", decoded.name)
        assertEquals("legacy-secret", decoded.apiKey)
        assertEquals("https://legacy.example/v1", decoded.baseUrl)
        assertEquals("/chat/completions", decoded.chatCompletionsPath)

        val reencoded = json.encodeToString<ProviderSetting>(decoded)
        val restored = json.decodeFromString<ProviderSetting>(reencoded) as ProviderSetting.OpenAI

        assertEquals(decoded.id, restored.id)
        assertEquals(decoded.name, restored.name)
        assertEquals(decoded.apiKey, restored.apiKey)
        assertEquals(decoded.baseUrl, restored.baseUrl)
        assertEquals(decoded.chatCompletionsPath, restored.chatCompletionsPath)
        assertFalse(restored.useResponseApi)
        assertTrue(restored.includeHistoryReasoning)
    }
}
