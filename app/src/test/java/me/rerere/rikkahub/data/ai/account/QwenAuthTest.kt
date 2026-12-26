package me.rerere.rikkahub.data.ai.account

import kotlinx.coroutines.runBlocking
import me.rerere.oauth.OAuthHttpClient
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CopyOnWriteArrayList

class QwenAuthTest {
    @Test
    fun `subscription OAuth uses the official device and token endpoints`() {
        val device = QwenAuth.deviceAuthorizationRequest()
        assertEquals("https://auth.qwen.ai/api/oauth/device/code", device.deviceAuthorizationEndpoint)
        assertEquals("qwen-code-cli", device.clientId)
        assertEquals("model:invoke profile:read", device.scope)

        val token = QwenAuth.deviceTokenRequest("device-code")
        assertEquals("https://auth.qwen.ai/api/oauth/token", token.tokenEndpoint)
        assertEquals("qwen-code-cli", token.clientId)
        assertEquals("device-code", token.deviceCode)

        val refresh = QwenAuth.refreshRequest("refresh-secret")
        assertEquals("https://auth.qwen.ai/api/oauth/token", refresh.tokenEndpoint)
        assertEquals("qwen-code-cli", refresh.clientId)
        assertEquals("refresh-secret", refresh.refreshToken)
    }

    @Test
    fun `verification URL uses the official subscription authorization route`() {
        val authorization = OAuthHttpClient.DeviceAuthorization(
            deviceCode = "device-secret",
            userCode = "ABCD-1234",
            verificationUri = "https://chat.qwen.ai/",
            verificationUriComplete = "https://chat.qwen.ai/?entry=qwen_code",
            expiresIn = 900,
            interval = 5,
        )

        val url = QwenAuth.verificationUrl(authorization)
        val parsed = url.toHttpUrl()

        assertEquals("/authorize", parsed.encodedPath)
        assertEquals("ABCD-1234", parsed.queryParameter("user_code"))
        assertEquals("desktop", parsed.queryParameter("client"))
        assertEquals("qwen_code", parsed.queryParameter("entry"))
        assertEquals("desktop", parsed.queryParameter("paywallScene"))
        assertTrue(QwenAuth.isVerificationUrl(url))
    }

    @Test
    fun `verification URL rejects untrusted origins and incomplete routes`() {
        assertFalse(QwenAuth.isVerificationUrl("http://chat.qwen.ai/authorize?user_code=ABCD"))
        assertFalse(QwenAuth.isVerificationUrl("https://chat.qwen.ai.example.org/authorize?user_code=ABCD"))
        assertFalse(QwenAuth.isVerificationUrl("https://example.org/authorize?user_code=ABCD"))
        assertFalse(QwenAuth.isVerificationUrl("https://chat.qwen.ai/?user_code=ABCD"))
        assertFalse(QwenAuth.isVerificationUrl("https://chat.qwen.ai/authorize"))
    }

    @Test
    fun deviceAuthorizationAndAccountRequestsUseFixedEndpoints(): Unit = runBlocking {
        val requests = CopyOnWriteArrayList<Request>()
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                requests += request
                val path = request.url.encodedPath
                val body = when (path) {
                    "/api/oauth/device/code" -> """
                        {
                          "device_code": "device",
                          "user_code": "ABCD",
                          "verification_uri": "https://chat.qwen.ai/authorize",
                          "verification_uri_complete": "https://chat.qwen.ai/authorize?user_code=ABCD",
                          "expires_in": 900,
                          "interval": 5
                        }
                    """.trimIndent()
                    "/api/oauth/userinfo" -> """
                        {
                          "sub": "qwen-user",
                          "name": "Qwen User",
                          "email": "qwen@example.com",
                          "member_type": "Plus"
                        }
                    """.trimIndent()
                    "/api/oauth/revoke" -> "{}"
                    else -> error("Unexpected Qwen endpoint: $path")
                }
                Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val device = QwenAuth.requestDeviceAuthorization(client)
        assertEquals("device", device.deviceCode)
        assertTrue(requests[0].header("X-Request-Id").orEmpty().isNotBlank())
        val deviceBody = Buffer().also { requests[0].body?.writeTo(it) }.readUtf8()
        assertTrue(deviceBody.contains("client_id=qwen-code-cli"))
        assertTrue(deviceBody.contains("scope=model%3Ainvoke+profile%3Aread"))

        val userInfo = QwenAuth.fetchUserInfo(client, "access-secret")
        assertEquals("qwen-user", userInfo.subject)
        assertEquals("Plus", userInfo.memberType)
        assertEquals("Bearer access-secret", requests[1].header("Authorization"))

        assertTrue(QwenAuth.revokeRefreshToken(client, "refresh-secret"))
        val revokeBody = Buffer().also { requests[2].body?.writeTo(it) }.readUtf8()
        assertTrue(revokeBody.contains("client_id=qwen-code-cli"))
        assertTrue(revokeBody.contains("token=refresh-secret"))
        assertTrue(revokeBody.contains("token_type_hint=refresh_token"))
    }

    @Test
    fun `token pair and membership are mapped to account credentials`() {
        val token = OAuthHttpClient.TokenResponse(
            accessToken = "access-token",
            tokenType = "Bearer",
            expiresIn = 900,
            refreshToken = "rotated-refresh-token",
            scope = "model:invoke profile:read",
        )
        val credential = QwenAuth.toCredential(
            token = token,
            userInfo = QwenAuth.UserInfo(
                subject = "qwen-account",
                email = "qwen@example.com",
                memberType = "Plus",
            ),
            now = 1_000L,
        )

        assertEquals("access-token", credential.accessToken)
        assertEquals("rotated-refresh-token", credential.refreshToken)
        assertEquals(901_000L, credential.expiresAt)
        assertEquals("qwen-account", credential.accountId)
        assertEquals("qwen-account", credential.subject)
        assertEquals("qwen@example.com", credential.email)
        assertEquals("Plus", credential.plan)
        assertEquals(listOf("model:invoke", "profile:read"), credential.grantedScopes)
    }
}
