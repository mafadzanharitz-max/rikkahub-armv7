package me.rerere.rikkahub.data.datastore

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import me.rerere.ai.provider.ProviderSetting
import kotlin.uuid.Uuid

/**
 * 推荐的提供商列表，在提供商设置页右上角的推荐 Sheet 中展示。
 *
 * 推荐 Sheet 和提供商列表展示 [ProviderSetting.shortDescription]，
 * 添加后的提供商详情页展示带链接的完整 [ProviderSetting.description]。
 */
val RECOMMENDED_PROVIDERS: List<ProviderSetting> = listOf(
    ProviderSetting.QwenSubscription(
        id = Uuid.parse("a6c0e8f0-6d5f-4a0a-a0b0-0c2f6e77a201"),
        name = "Qwen",
        enabled = true,
        description = {
            Text("Sign in with an active Qwen Plus or Pro subscription using secure device authorization.")
        },
        shortDescription = {
            ShortDescription("Qwen Plus and Pro subscription via device-code OAuth")
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("c2c81d79-2d40-4d4c-8f11-7f3e0ac0a201"),
        name = "Qwen Coding Plan",
        baseUrl = "https://coding.dashscope.aliyuncs.com/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        description = {
            Text("Use an Alibaba Cloud Coding Plan API key (sk-sp-...) for interactive coding sessions only. The plan is not for application backends or automated, non-interactive requests.")
        },
        shortDescription = {
            ShortDescription("Qwen Coding Plan · interactive coding sessions only")
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("3de58b04-7ac6-4f25-8880-2e2638aeb1d6"),
        name = "STA1N API🍪",
        baseUrl = "https://sta1n.ai/v1",
        apiKey = "",
        enabled = true,
        description = {
            FullDescription(
                text = "A platform primarily serving role-playing users",
                DescriptionLink(prefix = "Website: ", text = "https://sta1n.ai", url = "https://sta1n.ai"),
            )
        },
        shortDescription = {
            ShortDescription("A platform primarily serving role-playing users")
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("228e2443-f3bb-4222-970c-2c800aff514d"),
        name = "NaAPI",
        baseUrl = "https://naapi.cc/v1",
        apiKey = "",
        enabled = true,
        description = {
            FullDescription(
                text = "NaAPI (naapi.cc) is an OpenAI-compatible LLM gateway offering affordable access to 300+ models from OpenAI, Anthropic, Google, and more",
                DescriptionLink(
                    prefix = "Website: ",
                    text = "https://naapi.cc",
                    url = "https://naapi.cc/register?aff=rikkahub"
                ),
                DescriptionLink(
                    prefix = "Top up: ",
                    text = "https://naapi.cc/console/topup",
                    url = "https://naapi.cc/console/topup"
                ),
            )
        },
        shortDescription = {
            ShortDescription("OpenAI-compatible gateway with affordable access to 300+ models")
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("2a05506f-3a59-450a-a493-33a82bc85a81"),
        name = "APIMart",
        baseUrl = "https://api.apimart.ai/v1",
        apiKey = "",
        enabled = true,
        description = {
            FullDescription(
                text = "APIMart is an affordable API platform for AI image and video generation. GPT-Image-2 starts at $0.006 per image, and $1 can generate 160+ images. One asynchronous API handles both images and video: submit a job, receive an ID, and retrieve results by callback. Batch thousands of jobs without timeouts or code changes when switching models. Pay as you go, with no monthly fee.",
                DescriptionLink(text = "Register using this referral link to get started", url = "https://go.apimart.ai/gh-rikkahub"),
            )
        },
        shortDescription = {
            ShortDescription("AI image and video generation; GPT-Image-2 from $0.006 per image")
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("aecf04fd-cb5c-4582-aed2-e8bf393923fd"),
        name = "Sean AI Gateway",
        baseUrl = "https://sui-xiang.com/v1",
        apiKey = "",
        enabled = true,
        description = {
            FullDescription(
                text = "A reliable, high-performance API relay for Claude, Codex, Gemini, and more. Privacy-focused, with no data resale or model substitution. Top-ups are credited 1:1 and billed by usage. Multiple redundant routes, cross-region disaster recovery, automatic failover, and uninterrupted long-lived SSE connections.",
                DescriptionLink(prefix = "Website: ", text = "https://sui-xiang.com", url = "https://sui-xiang.com"),
            )
        },
        shortDescription = {
            ShortDescription("Claude, Codex, and Gemini relay; 1:1 top-ups and pay-as-you-go")
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("afbc54ad-807e-4455-9594-7d7a546356ad"),
        name = "MaruCode",
        baseUrl = "https://api.muteki.site/v1",
        apiKey = "",
        enabled = true,
        description = {
            FullDescription(
                text = "MaruCode is a small API service with its own account pool, offering popular models such as Codex, Claude Code, and GPT Image. It supports WebSocket, transparent pricing (Codex 0.25x, Claude Code 1.5x), and a clear 1:1 exchange rate.",
                DescriptionLink(
                    text = "New users receive $2 after signing up",
                    url = "https://api.muteki.site/register?aff=Rikkahub&promo=Rikkahub"
                ),
                DescriptionLink(text = "Image generation workspace 🖼️", url = "https://images-2.muteki.site"),
            )
        },
        shortDescription = {
            ShortDescription("Proprietary account pool; Codex 0.25x, Claude Code 1.5x, 1:1 exchange rate")
        },
        useResponseApi = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("66b91691-6ea3-43d5-9cbf-256adf719206"),
        name = "Xiaolihai Roleplay AI",
        baseUrl = "https://wen.ygxnhzy.cn/v1",
        apiKey = "",
        enabled = true,
        description = {
            FullDescription(
                text = "Focused on the DeepSeek series (full v3.2, v4 Pro, 4.1, and 1017 at off-peak pricing all day), built for role-play and long-form stories",
                DescriptionLink(prefix = "Website: ", text = "https://wen.ygxnhzy.cn", url = "https://wen.ygxnhzy.cn"),
            )
        },
        shortDescription = {
            ShortDescription("DeepSeek-focused service built for role-play and long-form stories")
        },
    ),
    ProviderSetting.OpenAI(
        id = SEAN_AI_PROVIDER_ID,
        name = "Sean AI",
        baseUrl = "https://api.seanaiai.org/v1",
        apiKey = SEAN_AI_TRIAL_API_KEY,
        enabled = true,
        models = SEAN_AI_MODELS,
        description = {
            FullDescription(
                text = "Start chatting instantly without registration. Supports major models including Gemini, DeepSeek, Claude, and Rumeng. Enjoy unlimited monthly chat, plus free credits for registering and checking in.",
                DescriptionLink(text = "Get the unlimited monthly plan", url = "https://go.toter.me/buy?from=rikkahub"),
                DescriptionLink(text = "Website / Claim free credits", url = "https://go.toter.me/rikkahub?from=rikkahub"),
            )
        },
        shortDescription = {
            ShortDescription("Chat instantly without registration · Unlimited monthly access to Gemini / DeepSeek / Claude / Rumeng")
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("12570f38-c170-4ef6-b92c-d02f5646902a"),
        name = "Shatang Tavern",
        baseUrl = "https://ai.ota1245.top/v1",
        apiKey = "",
        enabled = true,
        description = {
            FullDescription(
                text = "A role-play chat service with transparent per-request pricing. Offers leading text models such as Gemini, Claude, and DeepSeek, plus NAI image and video models. Privacy-focused, with no data resale or model substitution and 1:1 top-up credits.",
                DescriptionLink(
                    prefix = "Register: ",
                    text = "https://ai.ota1245.top",
                    url = "https://ai.ota1245.top/sign-up?aff=ESIF"
                ),
            )
        },
        shortDescription = {
            ShortDescription("Role-play chat with transparent per-request pricing · Gemini / Claude / DeepSeek / NAI image generation")
        },
    ),
)

private data class DescriptionLink(
    val prefix: String = "",
    val text: String,
    val url: String,
)

@Composable
private fun FullDescription(text: String, vararg links: DescriptionLink) {
    val linkColor = MaterialTheme.colorScheme.primary
    Text(
        text = buildAnnotatedString {
            append(text)
            links.forEach { link ->
                appendLine()
                append(link.prefix)
                withLink(LinkAnnotation.Url(link.url)) {
                    withStyle(SpanStyle(linkColor)) {
                        append(link.text)
                    }
                }
            }
        }
    )
}

@Composable
private fun ShortDescription(text: String) {
    Text(
        text = text,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}
