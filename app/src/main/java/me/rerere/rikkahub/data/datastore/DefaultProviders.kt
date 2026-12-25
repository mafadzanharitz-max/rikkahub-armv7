package me.rerere.rikkahub.data.datastore

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import me.rerere.ai.provider.ProviderSetting
import me.rerere.ai.provider.Model
import me.rerere.ai.provider.ModelAbility
import me.rerere.ai.provider.Modality
import me.rerere.ai.provider.QuotaQuery
import me.rerere.rikkahub.R
import me.rerere.rikkahub.ui.components.richtext.MarkdownBlock
import me.rerere.rikkahub.utils.base64Decode
import kotlin.uuid.Uuid

val DEFAULT_AUTO_MODEL_ID = Uuid.parse("b7055fb4-39f9-4042-a88a-0d80ed76cf08")

/** Built-in Sean AI provider; the recommended list reuses the same ID */
val SEAN_AI_PROVIDER_ID = Uuid.parse("d8a0f36a-4b57-4d6d-9952-cf63bd2fc4e7")

/** Public Sean AI trial key; usage is limited by the gateway and balance queries are unavailable */
internal val SEAN_AI_TRIAL_API_KEY = "c2stTmpNTnk1RUtLZFNTWWxNR05hSFhKN1NjczJmZDRLUEREYURmaHpjcmVDa0RhYW5J".base64Decode()

/** Sean AI preset models in the order provided by the service */
internal val SEAN_AI_MODELS = listOf(
    Model(
        id = Uuid.parse("cf44fe16-8dd3-4eef-9f8a-f5d1dd6dfa85"),
        modelId = "gemini-3.1-pro",
        displayName = "Gemini 3.1 Pro",
        inputModalities = listOf(Modality.TEXT, Modality.IMAGE),
        outputModalities = listOf(Modality.TEXT),
        abilities = listOf(ModelAbility.TOOL, ModelAbility.REASONING),
    ),
    Model(
        id = Uuid.parse("198ce89f-3ced-46e5-be84-0ad011081a9c"),
        modelId = "deepseek-v4.1-flash",
        displayName = "DeepSeek V4.1 Flash",
        inputModalities = listOf(Modality.TEXT),
        outputModalities = listOf(Modality.TEXT),
        abilities = listOf(ModelAbility.TOOL),
    ),
    Model(
        id = Uuid.parse("76744412-36ac-48a8-9f8c-1c4998ecfe58"),
        modelId = "deepseek-v4-pro",
        displayName = "DeepSeek V4 Pro",
        inputModalities = listOf(Modality.TEXT),
        outputModalities = listOf(Modality.TEXT),
        abilities = listOf(ModelAbility.TOOL, ModelAbility.REASONING),
    ),
    Model(
        id = Uuid.parse("3599ef7a-3e13-4950-aee3-974c1940cf63"),
        modelId = "\u5165\u68a6 Flash",
        displayName = "Dream Flash",
        inputModalities = listOf(Modality.TEXT, Modality.IMAGE),
        outputModalities = listOf(Modality.TEXT),
        abilities = listOf(ModelAbility.TOOL, ModelAbility.REASONING),
    ),
)

val DEFAULT_PROVIDERS = listOf(
    ProviderSetting.OpenAI(
        id = Uuid.parse("1eeea727-9ee5-4cae-93e6-6fb01a4d051e"),
        name = "OpenAI",
        baseUrl = "https://api.openai.com/v1",
        apiKey = "",
        builtIn = true
    ),
    ProviderSetting.Claude(
        id = Uuid.parse("a0000020-0000-4000-8000-000000000020"),
        name = "Claude (Anthropic API)",
        baseUrl = "https://api.anthropic.com/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.Google(
        id = Uuid.parse("6ab18148-c138-4394-a46f-1cd8c8ceaa6d"),
        name = "Gemini",
        apiKey = "",
        enabled = true,
        builtIn = true
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("1b1395ed-b702-4aeb-8bc1-b681c4456953"),
        name = "AiHubMix",
        baseUrl = "https://aihubmix.com/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        description = {
            Text(
                text = buildAnnotatedString {
                    append("Reliable, high-concurrency access to popular models including OpenAI, Claude, and Google Gemini")
                    appendLine()
                    append("Website: ")
                    withLink(LinkAnnotation.Url("https://aihubmix.com?aff=pG7r")) {
                        withStyle(SpanStyle(MaterialTheme.colorScheme.primary)) {
                            append("https://aihubmix.com")
                        }
                    }
                    appendLine()
                    append("Top up: ")
                    withLink(LinkAnnotation.Url("https://console.aihubmix.com/topup")) {
                        withStyle(SpanStyle(MaterialTheme.colorScheme.primary)) {
                            append("https://console.aihubmix.com/topup")
                        }
                    }
                }
            )
        },
        shortDescription = {
            Text(
                text = "Supports 200+ models including GPT, Claude, and Gemini"
            )
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("2a05506f-3a59-450a-a493-33a82bc85a81"),
        name = "APIMart",
        baseUrl = "https://api.apimart.ai/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        description = {
            MarkdownBlock(content = stringResource(R.string.apimart_description))
        },
        shortDescription = {
            Text(stringResource(R.string.apimart_short_description))
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("56a94d29-c88b-41c5-8e09-38a7612d6cf8"),
        name = "SiliconFlow",
        baseUrl = "https://api.siliconflow.cn/v1",
        apiKey = "",
        builtIn = true,
        description = {
            MarkdownBlock(
                content = """
                    ${stringResource(R.string.silicon_flow_description)}
                    ${stringResource(R.string.silicon_flow_website)}
                """.trimIndent()
            )
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("f099ad5b-ef03-446d-8e78-7e36787f780b"),
        name = "DeepSeek",
        baseUrl = "https://api.deepseek.com/v1",
        apiKey = "",
        builtIn = true,
        quotaQuery = QuotaQuery(
            enabled = true,
            url = "{{baseUrl}}/user/balance",
            resultPath = "balance_infos[0].total_balance"
        )
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("d6c4d8c6-3f62-4ca9-a6f3-7ade6b15ecc3"),
        name = "Moonshot AI (Kimi)",
        baseUrl = "https://api.moonshot.cn/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        quotaQuery = QuotaQuery(
            enabled = true,
            url = "{{baseUrl}}/users/me/balance",
            resultPath = "data.available_balance"
        )
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("d5734028-d39b-4d41-9841-fd648d65440e"),
        name = "OpenRouter",
        baseUrl = "https://openrouter.ai/api/v1",
        apiKey = "",
        builtIn = true,
        quotaQuery = QuotaQuery(
            enabled = true,
            url = "{{baseUrl}}/credits",
            resultPath = "data.total_credits - data.total_usage",
        )
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("386e0f29-8228-4512-affe-8fd8add82d88"),
        name = "Vercel AI Gateway",
        baseUrl = "https://ai-gateway.vercel.sh/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        quotaQuery = QuotaQuery(
            enabled = true,
            url = "{{baseUrl}}/credits",
            resultPath = "balance",
        )
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("f76cae46-069a-4334-ab8e-224e4979e58c"),
        name = "Alibaba Cloud Bailian",
        baseUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1",
        apiKey = "",
        enabled = true,
        builtIn = true
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("3dfd6f9b-f9d9-417f-80c1-ff8d77184191"),
        name = "Volcano Engine (Ark)",
        baseUrl = "https://ark.cn-beijing.volces.com/api/v3",
        apiKey = "",
        enabled = true,
        builtIn = true
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("3bc40dc1-b11a-46fa-863b-6306971223be"),
        name = "Zhipu AI (GLM)",
        baseUrl = "https://open.bigmodel.cn/api/paas/v4",
        apiKey = "",
        enabled = true,
        builtIn = true
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("f4f8870e-82d3-495b-9b64-d58e508b3b2c"),
        name = "StepFun",
        baseUrl = "https://api.stepfun.com/v1",
        apiKey = "",
        enabled = true,
        builtIn = true
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("da93779f-3956-48cc-82ef-67bb482eaaf7"),
        name = "302.AI",
        baseUrl = "https://api.302.ai/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        description = {
            Text(
                text = buildAnnotatedString {
                    append("Enterprise AI services, Website: ")
                    withLink(LinkAnnotation.Url("https://302.ai/")) {
                        withStyle(SpanStyle(MaterialTheme.colorScheme.primary)) {
                            append("https://302.ai/")
                        }
                    }
                }
            )
        }
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("ef5d149b-8e34-404b-818c-6ec242e5c3c5"),
        name = "Tencent Hunyuan",
        baseUrl = "https://tokenhub.tencentmaas.com/v1",
        apiKey = "",
        enabled = true,
        builtIn = true
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("ff3cde7e-0f65-43d7-8fb2-6475c99f5990"),
        name = "xAI",
        baseUrl = "https://api.x.ai/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        useResponseApi = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("aecf04fd-cb5c-4582-aed2-e8bf393923fd"),
        name = "SuiXiang AI Gateway",
        baseUrl = "https://sui-xiang.com/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        description = {
            Text(
                text = buildAnnotatedString {
                    append("Reliable API relay for Claude, Codex, and Gemini. Privacy-focused with no data resale or model degradation, 1:1 top-up credit, pay-as-you-go pricing, redundant routes, cross-region failover, and uninterrupted long-lived SSE.\n")
                    append("Website: ")
                    withLink(LinkAnnotation.Url("https://sui-xiang.com")) {
                        withStyle(SpanStyle(MaterialTheme.colorScheme.primary)) {
                            append("https://sui-xiang.com")
                        }
                    }
                }
            )
        },
        shortDescription = {
            Text(
                text = "Claude, Codex, and Gemini relay with 1:1 top-up credit"
            )
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("afbc54ad-807e-4455-9594-7d7a546356ad"),
        name = "MaruCode",
        baseUrl = "https://api.muteki.site/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        description = {
            MarkdownBlock(content = stringResource(R.string.marucode_description))
        },
        useResponseApi = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("3de58b04-7ac6-4f25-8880-2e2638aeb1d6"),
        name = "STA1N API🍪",
        baseUrl = "https://sta1n.ai/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        description = {
            Text(
                text = buildAnnotatedString {
                    append("A service primarily for role-playing communities.")
                    appendLine()
                    append("Website: ")
                    withLink(LinkAnnotation.Url("https://sta1n.ai")) {
                        withStyle(SpanStyle(MaterialTheme.colorScheme.primary)) {
                            append("https://sta1n.ai")
                        }
                    }
                }
            )
        },
        shortDescription = {
            Text("A service primarily for role-playing communities.")
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("66b91691-6ea3-43d5-9cbf-256adf719206"),
        name = "XiaoLiHai RP AI",
        baseUrl = "https://wen.ygxnhzy.cn/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        description = {
            MarkdownBlock(content = stringResource(R.string.xiaolihai_description))
        },
        shortDescription = {
            Text(stringResource(R.string.xiaolihai_short_description))
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("228e2443-f3bb-4222-970c-2c800aff514d"),
        name = "NaAPI",
        baseUrl = "https://naapi.cc/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        description = {
            MarkdownBlock(content = stringResource(R.string.naapi_description))
        },
        shortDescription = {
            Text(stringResource(R.string.naapi_short_description))
        },
    ),
    ProviderSetting.OpenAI(
        id = SEAN_AI_PROVIDER_ID,
        name = "Sean AI",
        baseUrl = "https://api.seanaiai.org/v1",
        apiKey = SEAN_AI_TRIAL_API_KEY,
        enabled = true,
        builtIn = true,
        models = SEAN_AI_MODELS,
        description = {
            MarkdownBlock(content = stringResource(R.string.sean_ai_description))
        },
        shortDescription = {
            Text(stringResource(R.string.sean_ai_short_description))
        },
    ),
    ProviderSetting.Claude(
        id = Uuid.parse("b4deabea-20fb-4101-a74c-65679c7e4754"),
        name = "MiniMax",
        baseUrl = "https://api.minimaxi.com/anthropic/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a2bafe83-eaf8-47bf-a8c7-3dd82d89f637"),
        name = "MIMO",
        baseUrl = "https://api.xiaomimimo.com/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("12570f38-c170-4ef6-b92c-d02f5646902a"),
        name = "Shatang Tavern",
        baseUrl = "https://ai.ota1245.top/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        description = {
            MarkdownBlock(content = stringResource(R.string.shatang_description))
        },
        shortDescription = {
            Text(stringResource(R.string.shatang_short_description))
        },
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000001-0000-4000-8000-000000000001"),
        name = "Groq",
        baseUrl = "https://api.groq.com/openai/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000002-0000-4000-8000-000000000002"),
        name = "Cerebras",
        baseUrl = "https://api.cerebras.ai/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000003-0000-4000-8000-000000000003"),
        name = "NVIDIA NIM",
        baseUrl = "https://integrate.api.nvidia.com/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000004-0000-4000-8000-000000000004"),
        name = "Mistral AI",
        baseUrl = "https://api.mistral.ai/openai/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000005-0000-4000-8000-000000000005"),
        name = "SambaNova",
        baseUrl = "https://api.sambanova.ai/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000006-0000-4000-8000-000000000006"),
        name = "Together AI",
        baseUrl = "https://api.together.ai/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000007-0000-4000-8000-000000000007"),
        name = "Cohere",
        baseUrl = "https://api.cohere.ai/compatibility/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000008-0000-4000-8000-000000000008"),
        name = "Hugging Face",
        baseUrl = "https://router.huggingface.co/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000009-0000-4000-8000-000000000009"),
        name = "Fireworks AI",
        baseUrl = "https://api.fireworks.ai/inference/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000010-0000-4000-8000-000000000010"),
        name = "Hyperbolic",
        baseUrl = "https://api.hyperbolic.ai/inference/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000011-0000-4000-8000-000000000011"),
        name = "Chutes AI",
        baseUrl = "https://llm.chutes.ai/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000013-0000-4000-8000-000000000013"),
        name = "Scaleway AI",
        baseUrl = "https://api.scaleway.ai/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000014-0000-4000-8000-000000000014"),
        name = "Novita AI",
        baseUrl = "https://api.novita.ai/openai/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000016-0000-4000-8000-000000000016"),
        name = "AI21 Studio",
        baseUrl = "https://api.ai21.com/studio/v1",
        apiKey = "",
        enabled = true,
        builtIn = true,
        models = listOf(
            Model(
                id = Uuid.parse("a0000021-0000-4000-8000-000000000021"),
                modelId = "jamba-large",
                displayName = "Jamba Large",
            ),
            Model(
                id = Uuid.parse("a0000022-0000-4000-8000-000000000022"),
                modelId = "jamba-mini",
                displayName = "Jamba Mini",
            ),
        ),
    ),
    ProviderSetting.OpenAI(
        id = Uuid.parse("a0000015-0000-4000-8000-000000000015"),
        name = "DeepInfra",
        baseUrl = "https://api.deepinfra.com/v1/openai",
        apiKey = "",
        enabled = true,
        builtIn = true,
    ),
)
