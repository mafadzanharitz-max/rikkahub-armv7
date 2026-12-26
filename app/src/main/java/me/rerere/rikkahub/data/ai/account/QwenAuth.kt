package me.rerere.rikkahub.data.ai.account

import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import me.rerere.ai.provider.OAuthCredential
import me.rerere.common.http.await
import me.rerere.oauth.OAuthHttpClient
import me.rerere.rikkahub.utils.BoundedResponseReader
import me.rerere.rikkahub.utils.JsonInstant
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.UUID

/** Qwen Account with Subscription (device-code OAuth). */
internal object QwenAuth {
    const val ISSUER = "https://auth.qwen.ai"
    const val CLIENT_ID = "qwen-code-cli"
    const val DEVICE_CODE_ENDPOINT = "$ISSUER/api/oauth/device/code"
    const val TOKEN_ENDPOINT = "$ISSUER/api/oauth/token"
    const val USERINFO_ENDPOINT = "$ISSUER/api/oauth/userinfo"
    const val REVOKE_ENDPOINT = "$ISSUER/api/oauth/revoke"
    const val INFERENCE_BASE_URL = "https://api.qwen.ai/compatible-mode/v1"
    const val SCOPE = "model:invoke profile:read"

    data class UserInfo(
        val subject: String,
        val email: String?,
        val memberType: String,
    )

    fun deviceAuthorizationRequest() = OAuthHttpClient.DeviceAuthorizationRequest(
        deviceAuthorizationEndpoint = DEVICE_CODE_ENDPOINT,
        clientId = CLIENT_ID,
        scope = SCOPE,
    )

    suspend fun requestDeviceAuthorization(http: OkHttpClient): OAuthHttpClient.DeviceAuthorization {
        val secureClient = http.newBuilder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
        val body = FormBody.Builder()
            .add("client_id", CLIENT_ID)
            .add("scope", SCOPE)
            .build()
        val request = Request.Builder()
            .url(DEVICE_CODE_ENDPOINT)
            .header("Accept", "application/json")
            .header("X-Request-Id", UUID.randomUUID().toString())
            .post(body)
            .build()
        return secureClient.newCall(request).await().use { response ->
            if (!response.isSuccessful) {
                error("Qwen device authorization failed (HTTP ${response.code})")
            }
            JsonInstant.decodeFromString(
                OAuthHttpClient.DeviceAuthorization.serializer(),
                BoundedResponseReader.read(response.body.byteStream()),
            )
        }
    }

    fun deviceTokenRequest(deviceCode: String) = OAuthHttpClient.DeviceTokenRequest(
        tokenEndpoint = TOKEN_ENDPOINT,
        clientId = CLIENT_ID,
        deviceCode = deviceCode,
    )

    fun refreshRequest(refreshToken: String) = OAuthHttpClient.RefreshTokenRequest(
        tokenEndpoint = TOKEN_ENDPOINT,
        clientId = CLIENT_ID,
        refreshToken = refreshToken,
    )

    /**
     * Build the native Qwen Code subscription authorization page from the server-issued
     * verification URI and user code. Android uses the desktop attribution in Qwen's web flow.
     */
    fun verificationUrl(authorization: OAuthHttpClient.DeviceAuthorization): String {
        val suppliedUrl = (
            authorization.verificationUriComplete ?: authorization.verificationUri
            ).toHttpUrlOrNull() ?: error("Qwen returned an invalid authorization URL")
        require(suppliedUrl.isHttps && suppliedUrl.host == "chat.qwen.ai" && suppliedUrl.port == 443) {
            "Qwen returned an untrusted authorization URL"
        }
        require(authorization.userCode.isNotBlank()) { "Qwen returned an empty device user code" }
        return suppliedUrl.newBuilder()
            .encodedPath("/authorize")
            .query(null)
            .addQueryParameter("user_code", authorization.userCode)
            .addQueryParameter("client", "desktop")
            .addQueryParameter("entry", "qwen_code")
            .addQueryParameter("paywallScene", "desktop")
            .build()
            .toString()
    }

    fun isVerificationUrl(value: String): Boolean {
        val url = value.toHttpUrlOrNull() ?: return false
        return url.isHttps &&
            url.host == "chat.qwen.ai" &&
            url.port == 443 &&
            url.encodedPath == "/authorize" &&
            !url.queryParameter("user_code").isNullOrBlank() &&
            url.queryParameter("client") == "desktop" &&
            url.queryParameter("entry") == "qwen_code" &&
            url.queryParameter("paywallScene") == "desktop"
    }

    suspend fun fetchUserInfo(http: OkHttpClient, accessToken: String): UserInfo {
        val secureClient = http.newBuilder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
        val request = Request.Builder()
            .url(USERINFO_ENDPOINT)
            .header("Accept", "application/json")
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()
        return secureClient.newCall(request).await().use { response ->
            if (!response.isSuccessful) {
                error("Qwen account verification failed (HTTP ${response.code})")
            }
            val body = BoundedResponseReader.read(response.body.byteStream())
            val claims = JsonInstant.parseToJsonElement(body).jsonObject
            val subject = claims["sub"]?.jsonPrimitive?.contentOrNull
                ?.takeIf(String::isNotBlank) ?: error("Qwen account response has no subject")
            val memberType = claims["member_type"]?.jsonPrimitive?.contentOrNull
                ?.takeIf(String::isNotBlank) ?: error("Qwen account response has no membership type")
            UserInfo(
                subject = subject,
                email = claims["email"]?.jsonPrimitive?.contentOrNull,
                memberType = memberType,
            )
        }
    }

    fun planDisplayName(memberType: String): String = when {
        memberType.contains("pro", ignoreCase = true) -> "Pro"
        memberType.contains("plus", ignoreCase = true) -> "Plus"
        else -> memberType.replaceFirstChar { it.uppercase() }
    }

    fun toCredential(
        token: OAuthHttpClient.TokenResponse,
        userInfo: UserInfo,
        previous: OAuthCredential? = null,
        now: Long = System.currentTimeMillis(),
    ): OAuthCredential {
        require(token.tokenType.equals("Bearer", ignoreCase = true)) {
            "Qwen returned an unsupported token type"
        }
        val refreshToken = token.refreshToken?.takeIf(String::isNotBlank)
            ?: previous?.refreshToken?.takeIf(String::isNotBlank)
            ?: error("Qwen token response did not include a refresh token")
        val expiresAt = token.expiresIn?.takeIf { it > 0 }?.let { now + it * 1000L }
            ?: previous?.expiresAt?.takeIf { it > now }
            ?: error("Qwen token response did not include a valid expiry")
        val scopes = token.scope?.split(Regex("\\s+"))?.filter(String::isNotBlank)?.distinct()
            ?: previous?.grantedScopes.orEmpty()
        return OAuthCredential(
            accessToken = token.accessToken,
            refreshToken = refreshToken,
            expiresAt = expiresAt,
            accountId = userInfo.subject,
            email = userInfo.email ?: previous?.email,
            plan = userInfo.memberType,
            oauthClientId = CLIENT_ID,
            issuer = ISSUER,
            subject = userInfo.subject,
            grantedScopes = scopes,
        )
    }

    suspend fun revokeRefreshToken(http: OkHttpClient, refreshToken: String): Boolean {
        val secureClient = http.newBuilder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
        val body = FormBody.Builder()
            .add("client_id", CLIENT_ID)
            .add("token", refreshToken)
            .add("token_type_hint", "refresh_token")
            .build()
        val request = Request.Builder()
            .url(REVOKE_ENDPOINT)
            .header("Accept", "application/json")
            .post(body)
            .build()
        return secureClient.newCall(request).await().use { it.code == 200 || it.code == 204 }
    }
}
