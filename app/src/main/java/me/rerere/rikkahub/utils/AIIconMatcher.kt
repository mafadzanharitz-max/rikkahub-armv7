package me.rerere.rikkahub.utils

private val iconCache = mutableMapOf<String, String>()

// Upstream AI provider icon mappings
fun computeAIIconByName(name: String): String? {
    iconCache[name]?.let { return it }

    val lowerName = name.lowercase()
    val result = when {
        PATTERN_APIMART.containsMatchIn(lowerName) -> "apimart.svg"
        PATTERN_AI21.containsMatchIn(lowerName) -> "ai21.svg"
        PATTERN_OPENAI.containsMatchIn(lowerName) -> "openai.svg"
        PATTERN_GEMINI.containsMatchIn(lowerName) -> "gemini-color.svg"
        PATTERN_GOOGLE.containsMatchIn(lowerName) -> "google-color.svg"
        PATTERN_CLAUDE.containsMatchIn(lowerName) -> "claude-color.svg"
        PATTERN_ANTHROPIC.containsMatchIn(lowerName) -> "anthropic.svg"
        PATTERN_DEEPSEEK.containsMatchIn(lowerName) -> "deepseek-color.svg"
        PATTERN_GROK.containsMatchIn(lowerName) -> "xai.svg"
        PATTERN_VOLCANO.containsMatchIn(lowerName) -> "bytedance-color.svg"
        PATTERN_QWEN.containsMatchIn(lowerName) -> "qwen-color.svg"
        PATTERN_DOUBAO.containsMatchIn(lowerName) -> "doubao-color.svg"
        PATTERN_OPENROUTER.containsMatchIn(lowerName) -> "openrouter.svg"
        PATTERN_ZHIPU.containsMatchIn(lowerName) -> "zhipu-color.svg"
        PATTERN_MISTRAL.containsMatchIn(lowerName) -> "mistral-color.svg"
        PATTERN_META.containsMatchIn(lowerName) -> "meta-color.svg"
        PATTERN_HUNYUAN.containsMatchIn(lowerName) -> "hunyuan-color.svg"
        PATTERN_GEMMA.containsMatchIn(lowerName) -> "gemma-color.svg"
        PATTERN_PERPLEXITY.containsMatchIn(lowerName) -> "perplexity-color.svg"
        PATTERN_ALIYUN.containsMatchIn(lowerName) -> "alibabacloud-color.svg"
        PATTERN_BYTEDANCE.containsMatchIn(lowerName) -> "bytedance-color.svg"
        PATTERN_SILLICON_CLOUD.containsMatchIn(lowerName) -> "siliconflow.svg"
        PATTERN_AIHUBMIX.containsMatchIn(lowerName) -> "aihubmix-color.svg"
        PATTERN_NAAPI.containsMatchIn(lowerName) -> "naapi-color.svg"
        PATTERN_STA1N.containsMatchIn(lowerName) -> "sta1n.png"
        PATTERN_XIAOLIHAI.containsMatchIn(lowerName) -> "xiaolihai.png"
        PATTERN_SEAN_AI.containsMatchIn(lowerName) -> "seanai-color.svg"
        PATTERN_SHATANG.containsMatchIn(lowerName) -> "shatang.png"
        PATTERN_MARUCODE.containsMatchIn(lowerName) -> "marucode.svg"
        PATTERN_OLLAMA.containsMatchIn(lowerName) -> "ollama.svg"
        PATTERN_GITHUB.containsMatchIn(lowerName) -> "github.svg"
        PATTERN_CLOUDFLARE.containsMatchIn(lowerName) -> "cloudflare-color.svg"
        PATTERN_MINIMAX.containsMatchIn(lowerName) -> "minimax-color.svg"
        PATTERN_XAI.containsMatchIn(lowerName) -> "xai.svg"
        PATTERN_JUHENEXT.containsMatchIn(lowerName) -> "juhenext.png"
        PATTERN_MOONSHOT.containsMatchIn(lowerName) -> "moonshot.svg"
        PATTERN_KIMI.containsMatchIn(lowerName) -> "kimi-color.svg"
        PATTERN_302.containsMatchIn(lowerName) -> "302ai.svg"
        PATTERN_STEP.containsMatchIn(lowerName) -> "stepfun-color.svg"
        PATTERN_INTERN.containsMatchIn(lowerName) -> "internlm-color.svg"
        PATTERN_COHERE.containsMatchIn(lowerName) -> "cohere-color.svg"
        PATTERN_TAVERN.containsMatchIn(lowerName) -> "tavern.png"
        PATTERN_CEREBRAS.containsMatchIn(lowerName) -> "cerebras-color.svg"
        PATTERN_NVIDIA.containsMatchIn(lowerName) -> "nvidia-color.svg"
        PATTERN_SAMBANOVA.containsMatchIn(lowerName) -> "sambanova.svg"
        PATTERN_SENSENOVA.containsMatchIn(lowerName) -> "sensenova-color.svg"
        PATTERN_PPIO.containsMatchIn(lowerName) -> "ppio-color.svg"
        PATTERN_VERCEL.containsMatchIn(lowerName) -> "vercel.svg"
        PATTERN_GROQ.containsMatchIn(lowerName) -> "groq.svg"
        PATTERN_DEEPINFRA.containsMatchIn(lowerName) -> "deepinfra-color.svg"
        PATTERN_NOVITA.containsMatchIn(lowerName) -> "novita-color.svg"
        PATTERN_SCALEWAY.containsMatchIn(lowerName) -> "scaleway.svg"
        PATTERN_CHUTES.containsMatchIn(lowerName) -> "chutes.svg"
        PATTERN_HYPERBOLIC.containsMatchIn(lowerName) -> "hyperbolic-color.svg"
        PATTERN_FIREWORKS.containsMatchIn(lowerName) -> "fireworks-color.svg"
        PATTERN_HUGGINGFACE.containsMatchIn(lowerName) -> "huggingface-color.svg"
        PATTERN_TOGETHER.containsMatchIn(lowerName) -> "together-color.svg"
        PATTERN_TOKENPONY.containsMatchIn(lowerName) -> "tokenpony.svg"
        PATTERN_THINKING_MACHINES.containsMatchIn(lowerName) -> "thinkingmachines.svg"
        PATTERN_LING.containsMatchIn(lowerName) -> "ling.png"
        PATTERN_MIMO.containsMatchIn(lowerName) -> "xiaomimimo.svg"
        PATTERN_LONGCAT.containsMatchIn(lowerName) -> "longcat-color.svg"
        PATTERN_ELEVENLABS.containsMatchIn(lowerName) -> "elevenlabs.svg"
        PATTERN_FISH_AUDIO.containsMatchIn(lowerName) -> "fish-audio.svg"
        PATTERN_RIKKAHUB.containsMatchIn(lowerName) -> "rikkahub.svg"
        PATTERN_SEARCH_LINKUP.containsMatchIn(lowerName) -> "linkup.png"
        PATTERN_SEARCH_BING.containsMatchIn(lowerName) -> "bing.png"
        PATTERN_SEARCH_TAVILY.containsMatchIn(lowerName) -> "tavily.png"
        PATTERN_SEARCH_EXA.containsMatchIn(lowerName) -> "exa.png"
        PATTERN_SEARCH_BRAVE.containsMatchIn(lowerName) -> "brave.svg"
        PATTERN_SEARCH_METASO.containsMatchIn(lowerName) -> "metaso.svg"
        PATTERN_SEARCH_FIRECRAWL.containsMatchIn(lowerName) -> "firecrawl.svg"
        PATTERN_SEARCH_JINA.containsMatchIn(lowerName) -> "jina.svg"
        PATTERN_SEARCH_SEARXNG.containsMatchIn(lowerName) -> "searxng.svg"
        else -> null
    }

    result?.let { iconCache[name] = it }
    return result
}

private val PATTERN_RIKKAHUB = Regex("rikka|auto")
private val PATTERN_APIMART = Regex("apimart")
private val PATTERN_AI21 = Regex("\\bai\\s*21\\b|ai21")
private val PATTERN_OPENAI = Regex("(gpt|openai|o\\d)")
private val PATTERN_GEMINI = Regex("(gemini|nano-banana)")
private val PATTERN_GOOGLE = Regex("google")
private val PATTERN_ANTHROPIC = Regex("anthropic")
private val PATTERN_CLAUDE = Regex("claude")
private val PATTERN_DEEPSEEK = Regex("deepseek")
private val PATTERN_GROK = Regex("grok")
private val PATTERN_QWEN = Regex("qwen|qwq|qvq|happywan|\\bwanx?[\\d-]")
private val PATTERN_DOUBAO = Regex("doubao")
private val PATTERN_VOLCANO = Regex("volcano|ark")
private val PATTERN_OPENROUTER = Regex("openrouter")
private val PATTERN_ZHIPU = Regex("zhipu|glm")
private val PATTERN_MISTRAL = Regex("mistral")
private val PATTERN_META = Regex("meta\\b|(?<!o)llama|muse")
private val PATTERN_HUNYUAN = Regex("hunyuan|tencent|\\bhy(\\b|\\d)")
private val PATTERN_GEMMA = Regex("gemma")
private val PATTERN_PERPLEXITY = Regex("perplexity")
private val PATTERN_BYTEDANCE = Regex("bytedance")
private val PATTERN_ALIYUN = Regex("aliyun|alibaba")
private val PATTERN_SILLICON_CLOUD = Regex("silicon")
private val PATTERN_AIHUBMIX = Regex("aihubmix")
private val PATTERN_NAAPI = Regex("naapi")
private val PATTERN_STA1N = Regex("sta1n")
private val PATTERN_XIAOLIHAI = Regex("xiaolihai|ygxnhzy")
private val PATTERN_SEAN_AI = Regex("\\bsean\\s*ai|seanaiai|dream.?flash")
private val PATTERN_SHATANG = Regex("shatang|ota1245")
private val PATTERN_MARUCODE = Regex("marucode|muteki")
private val PATTERN_OLLAMA = Regex("ollama")
private val PATTERN_GITHUB = Regex("github")
private val PATTERN_CLOUDFLARE = Regex("cloudflare")
private val PATTERN_MINIMAX = Regex("minimax")
private val PATTERN_XAI = Regex("xai")
private val PATTERN_JUHENEXT = Regex("juhenext")
private val PATTERN_KIMI = Regex("kimi|k3")
private val PATTERN_MOONSHOT = Regex("moonshot")
private val PATTERN_302 = Regex("302")
private val PATTERN_STEP = Regex("step")
private val PATTERN_INTERN = Regex("intern")
private val PATTERN_COHERE = Regex("cohere|command-.+")
private val PATTERN_TAVERN = Regex("tavern")
private val PATTERN_CEREBRAS = Regex("cerebras")
private val PATTERN_NVIDIA = Regex("nvidia|nemotron")
private val PATTERN_SAMBANOVA = Regex("sambanova")
private val PATTERN_SENSENOVA = Regex("sensenova|sensetime|sensechat")
private val PATTERN_PPIO = Regex("ppio")
private val PATTERN_VERCEL = Regex("vercel")
private val PATTERN_GROQ = Regex("groq")
private val PATTERN_DEEPINFRA = Regex("deepinfra")
private val PATTERN_NOVITA = Regex("novita")
private val PATTERN_SCALEWAY = Regex("scaleway")
private val PATTERN_CHUTES = Regex("chutes")
private val PATTERN_HYPERBOLIC = Regex("hyperbolic")
private val PATTERN_FIREWORKS = Regex("fireworks")
private val PATTERN_HUGGINGFACE = Regex("hugging.?face")
private val PATTERN_TOGETHER = Regex("together")
private val PATTERN_TOKENPONY = Regex("tokenpony")
private val PATTERN_THINKING_MACHINES = Regex("thinking.?machines|inkling")
private val PATTERN_LING = Regex("\\b(ling|ring)(?![a-z])")
private val PATTERN_MIMO = Regex("mimo|xiaomi")
private val PATTERN_LONGCAT = Regex("longcat")
private val PATTERN_ELEVENLABS = Regex("elevenlabs")
private val PATTERN_FISH_AUDIO = Regex("fish.?audio|fishaudio")

private val PATTERN_SEARCH_LINKUP = Regex("linkup")
private val PATTERN_SEARCH_BING = Regex("bing")
private val PATTERN_SEARCH_TAVILY = Regex("tavily")
private val PATTERN_SEARCH_EXA = Regex("exa")
private val PATTERN_SEARCH_BRAVE = Regex("brave")
private val PATTERN_SEARCH_METASO = Regex("metaso")
private val PATTERN_SEARCH_FIRECRAWL = Regex("firecrawl")
private val PATTERN_SEARCH_JINA = Regex("jina")
private val PATTERN_SEARCH_SEARXNG = Regex("searxng")
