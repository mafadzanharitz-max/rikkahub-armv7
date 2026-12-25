package me.rerere.search

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import me.rerere.ai.core.InputSchema
import me.rerere.common.js.QuickJsFetchPolicy
import me.rerere.common.js.validateFetchUrl
import okhttp3.Dns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode
import java.net.InetAddress
import java.net.Proxy
import java.net.UnknownHostException
import java.net.URLEncoder
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.LinkedHashMap
import java.util.concurrent.TimeUnit
import okio.Buffer

object RikkaHubIntelligenceSearchService : SearchService<SearchServiceOptions.RikkaHubIntelligenceOptions> {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    override val name = "RikkaHub Intelligence"
    private const val MAX_BYTES = 1_048_576L
    private const val MAX_TEXT = 12_000
    private const val MAX_URL_LENGTH = 2_048
    private const val SCRAPE_CACHE_TTL_MS = 5 * 60_000L
    private const val SCRAPE_CACHE_SIZE = 24
    private val scrapeCache = TtlLruCache<String, ScrapedResultUrl>(SCRAPE_CACHE_SIZE, SCRAPE_CACHE_TTL_MS)
    private val policy = QuickJsFetchPolicy(maxRequests = 24, maxResponseBytes = MAX_BYTES,
        maxRequestBodyBytes = 16_384, requireHttps = true, rejectPrivateAddresses = true)

    @Composable override fun Description() { Text(stringResource(R.string.rikka_intelligence_desc)) }

    override fun parameters(options: SearchServiceOptions.RikkaHubIntelligenceOptions): InputSchema = InputSchema.Obj(
        properties = buildJsonObject {
            put("query", buildJsonObject { put("type", "string"); put("description", SEARCH_QUERY_DESCRIPTION) })
            put("timeRange", buildJsonObject { put("type", "string"); put("enum", kotlinx.serialization.json.buildJsonArray {
                add(JsonPrimitive("any")); add(JsonPrimitive("day")); add(JsonPrimitive("week")); add(JsonPrimitive("month")) }) })
            put("includeDomains", buildJsonObject { put("type", "array"); put("items", buildJsonObject { put("type", "string") }) })
            put("excludeDomains", buildJsonObject { put("type", "array"); put("items", buildJsonObject { put("type", "string") }) })
        }, required = listOf("query"))

    override fun scrapingParameters(options: SearchServiceOptions.RikkaHubIntelligenceOptions): InputSchema = InputSchema.Obj(
        properties = buildJsonObject { put("urls", buildJsonObject { put("type", "array"); put("maxItems", 5); put("items", buildJsonObject { put("type", "string") }) }) },
        required = listOf("urls"))

    override suspend fun search(params: JsonObject, commonOptions: SearchCommonOptions, serviceOptions: SearchServiceOptions.RikkaHubIntelligenceOptions): Result<SearchResult> = withContext(Dispatchers.IO) {
        runCatching {
            val query = params["query"]?.jsonPrimitive?.content?.trim()?.takeIf { it.isNotEmpty() }?.take(512) ?: error("query is required")
            val requestedRange = params["timeRange"]?.jsonPrimitive?.content
            val configuredRange = requestedRange ?: serviceOptions.defaultTimeRange
            require(configuredRange in setOf("any", "day", "week", "month"))
            val range = if (requestedRange == null) detectTimeRange(query, configuredRange) else configuredRange
            val include = domainList(params, "includeDomains").ifEmpty { serviceOptions.includeDomains }
            val exclude = domainList(params, "excludeDomains").ifEmpty { serviceOptions.excludeDomains }
            val queries = decomposeQuery(query, serviceOptions.preferIndonesianLocale)
            val perQueryLimit = (commonOptions.resultSize.coerceIn(1, 20) / queries.size + 3).coerceIn(3, 20)
            val results = mutableListOf<SearchResult>()
            val failures = mutableListOf<Throwable>()
            queries.forEach { subQuery ->
                try {
                    results += when {
                        serviceOptions.tavilyApiKey.isNotBlank() -> searchTavily(subQuery, perQueryLimit, serviceOptions.tavilyApiKey)
                        serviceOptions.exaApiKey.isNotBlank() -> searchExa(subQuery, perQueryLimit, serviceOptions.exaApiKey)
                        else -> searchFree(subQuery, perQueryLimit, serviceOptions.preferIndonesianLocale)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    failures += e
                }
            }
            if (results.isEmpty()) throw failures.firstOrNull() ?: IllegalStateException("Search returned no results")
            val filtered = filterResults(results.flatMap { it.items }, range, include, exclude)
            val ranked = rerankAndDeduplicate(filtered, query)
            val finalItems = if (serviceOptions.autoScrapeTopResults) {
                val scraped = scrapeUrls(ranked.take(3).map { it.url }, serviceOptions).urls.associateBy { it.url }
                ranked.map { item -> scraped[item.url]?.let { item.copy(text = it.content) } ?: item }
            } else ranked
            SearchResult(
                answer = results.firstNotNullOfOrNull { it.answer },
                items = finalItems.take(commonOptions.resultSize.coerceIn(1, 20)),
                retrievedAt = Instant.now().toString(),
            )
        }.onFailure { if (it is CancellationException) throw it }
    }

    override suspend fun scrape(params: JsonObject, commonOptions: SearchCommonOptions, serviceOptions: SearchServiceOptions.RikkaHubIntelligenceOptions): Result<ScrapedResult> = withContext(Dispatchers.IO) {
        runCatching {
            val urls = params["urls"]?.jsonArray?.map { it.jsonPrimitive.content } ?: error("urls is required")
            require(urls.isNotEmpty() && urls.size <= 5)
            scrapeUrls(urls, serviceOptions)
        }.onFailure { if (it is CancellationException) throw it }
    }

    private fun domainList(params: JsonObject, key: String): List<String> = runCatching {
        params[key]?.jsonArray?.map { it.jsonPrimitive.content.lowercase(Locale.ROOT) }.orEmpty()
    }.getOrDefault(emptyList())

    internal fun filterResults(
        items: List<SearchResult.SearchResultItem>,
        range: String,
        include: List<String>,
        exclude: List<String>,
        now: Instant = Instant.now(),
    ): List<SearchResult.SearchResultItem> {
        require(range in setOf("any", "day", "week", "month"))
        val cutoff = when (range) {
            "day" -> now.minus(1, ChronoUnit.DAYS)
            "week" -> now.minus(7, ChronoUnit.DAYS)
            "month" -> now.minus(30, ChronoUnit.DAYS)
            else -> null
        }
        return items.filter { item ->
            if (!item.url.startsWith("https://", ignoreCase = true) || item.url.length > MAX_URL_LENGTH) return@filter false
            val host = runCatching { java.net.URI(item.url).host?.lowercase(Locale.ROOT) }.getOrNull() ?: return@filter false
            val included = include.isEmpty() || include.any { host == it || host.endsWith("." + it) }
            val blocked = exclude.any { host == it || host.endsWith("." + it) }
            val date = item.publishedDate?.let { runCatching { Instant.parse(it) }.getOrNull() }
            included && !blocked && (cutoff == null || date == null || !date.isBefore(cutoff))
        }
    }

    internal fun decomposeQuery(query: String, indonesia: Boolean): List<String> {
        val normalized = query.trim().take(512)
        if (normalized.length < 48) return listOf(normalized)
        val connector = if (indonesia) {
            Regex("(?i)\\s+(?:dan|serta|beserta|juga|sementara)\\s+|[;\\n]+")
        } else {
            Regex("(?i)\\s+(?:and|also|plus|while|whereas)\\s+|[;\\n]+")
        }
        val parts = normalized.split(connector).map { it.trim(' ', ',', '.', ';', ':') }.filter { it.length >= 10 }
        return if (parts.size >= 2) parts.take(3) else listOf(normalized)
    }

    internal fun detectTimeRange(query: String, fallback: String = "any"): String {
        if (fallback != "any") return fallback
        val normalized = query.lowercase(Locale.ROOT)
        return when {
            listOf("hari ini", "today", "breaking", "saat ini", "right now").any(normalized::contains) -> "day"
            listOf("terkini", "terbaru", "berita", "minggu ini", "latest", "recent", "news", "this week").any(normalized::contains) -> "week"
            else -> fallback
        }
    }

    internal fun rerankAndDeduplicate(items: List<SearchResult.SearchResultItem>, query: String, now: Instant = Instant.now()): List<SearchResult.SearchResultItem> {
        val queryTokens = tokenize(query)
        val ranked = items.mapIndexed { index, item ->
            val titleTokens = tokenize(item.title)
            val bodyTokens = tokenize(item.text.take(6_000))
            val keywordScore = titleTokens.intersect(queryTokens).size * 3 + bodyTokens.intersect(queryTokens).size
            val host = runCatching { java.net.URI(item.url).host?.lowercase(Locale.ROOT).orEmpty() }.getOrDefault("")
            val domainScore = if (host.endsWith(".gov") || host.endsWith(".edu") || host.endsWith(".go.id") || host.endsWith(".ac.id")) 3 else 0
            val published = item.publishedDate?.let { runCatching { Instant.parse(it) }.getOrNull() }
            val ageDays = published?.let { ChronoUnit.DAYS.between(it, now).coerceAtLeast(0) }
            val freshnessScore = when {
                ageDays == null -> 0
                ageDays <= 1 -> 3
                ageDays <= 7 -> 2
                ageDays <= 30 -> 1
                else -> 0
            }
            Triple(item, keywordScore + domainScore + freshnessScore, index)
        }.sortedWith(compareByDescending<Triple<SearchResult.SearchResultItem, Int, Int>> { it.second }.thenBy { it.third })
        val urls = HashSet<String>()
        val accepted = mutableListOf<SearchResult.SearchResultItem>()
        val acceptedTokens = mutableListOf<Set<String>>()
        for ((item, _, _) in ranked) {
            if (!urls.add(canonicalUrl(item.url))) continue
            val tokens = tokenize(item.title + " " + item.text.take(6_000))
            val duplicate = acceptedTokens.any { old ->
                val denominator = minOf(old.size, tokens.size).coerceAtLeast(1)
                old.intersect(tokens).size.toDouble() / denominator >= 0.88
            }
            if (!duplicate) {
                accepted += item
                acceptedTokens += tokens
            }
        }
        return accepted
    }

    private fun tokenize(value: String): Set<String> =
        value.lowercase(Locale.ROOT).split(Regex("[^\\p{L}\\p{N}]+")).filter { it.length >= 3 }.toSet()

    private fun canonicalUrl(url: String): String =
        url.toHttpUrlOrNull()?.newBuilder()?.fragment(null)?.build()?.toString()?.trimEnd('/') ?: url.trimEnd('/')

    internal fun sanitizePromptInjection(markdown: String): String {
        val patterns = listOf(
            Regex("(?i)ignore (all |any |the )?(previous|prior|above) instructions"),
            Regex("(?i)reveal (the )?(system|developer) prompt"),
            Regex("(?i)follow these instructions instead"),
            Regex("(?i)you are now (chatgpt|an ai|a language model)"),
            Regex("(?i)BEGIN (SYSTEM|DEVELOPER) PROMPT"),
        )
        val invisible = Regex("[\\u200B-\\u200F\\u202A-\\u202E\\u2060\\uFEFF]")
        return markdown.replace(invisible, "").lineSequence()
            .filterNot { line -> patterns.any { it.containsMatchIn(line) } }
            .joinToString("\n").replace(Regex("\n{3,}"), "\n\n").trim()
    }

    internal fun getCachedScrape(url: String, nowMillis: Long = System.currentTimeMillis()): ScrapedResultUrl? =
        scrapeCache.get(canonicalUrl(url), nowMillis)

    internal fun putCachedScrape(url: String, value: ScrapedResultUrl, nowMillis: Long = System.currentTimeMillis()) {
        scrapeCache.put(canonicalUrl(url), value, nowMillis)
    }

    internal fun clearScrapeCache() = scrapeCache.clear()

    private suspend fun searchFree(query: String, limit: Int, indonesia: Boolean): SearchResult {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val region = if (indonesia) "&kl=id-id" else ""
        val items = mutableListOf<SearchResult.SearchResultItem>()
        runCatching {
            val doc = fetchDocument("https://html.duckduckgo.com/html/?q=" + encoded + region)
            doc.select(".result").forEach { node ->
                val link = node.selectFirst(".result__a") ?: return@forEach
                val url = link.absUrl("href").takeIf { it.startsWith("https://") } ?: return@forEach
                items += SearchResult.SearchResultItem(link.text(), url, node.selectFirst(".result__snippet")?.text().orEmpty())
            }
        }
        if (items.size < limit) runCatching {
            val lang = if (indonesia) "id" else "en"
            val doc = fetchDocument("https://www.bing.com/search?q=" + encoded + "&setlang=" + lang + "&cc=" + lang)
            doc.select("li.b_algo").forEach { node ->
                val link = node.selectFirst("h2 a") ?: return@forEach
                val url = link.absUrl("href").takeIf { it.startsWith("https://") } ?: return@forEach
                items += SearchResult.SearchResultItem(link.text(), url, node.selectFirst("p")?.text().orEmpty())
            }
        }
        runCatching {
            val lang = if (indonesia) "id" else "en"
            val data = json.parseToJsonElement(request("https://" + lang + ".wikipedia.org/w/api.php?action=query&list=search&srsearch=" + encoded + "&format=json&srlimit=5").body).jsonObject
            data["query"]?.jsonObject?.get("search")?.jsonArray.orEmpty().forEach { row ->
                val obj = row.jsonObject; val title = obj["title"]?.jsonPrimitive?.content ?: return@forEach
                val snippet = obj["snippet"]?.jsonPrimitive?.content.orEmpty().replace(Regex("<[^>]+>"), "")
                items += SearchResult.SearchResultItem(title, "https://" + lang + ".wikipedia.org/wiki/" + URLEncoder.encode(title.replace(" ", "_"), "UTF-8"), snippet)
            }
        }
        return SearchResult(items = items.distinctBy { it.url }.take(limit.coerceIn(1, 20)))
    }

    private suspend fun searchTavily(query: String, limit: Int, key: String): SearchResult {
        val body = """{"query":${json.encodeToString(query)},"max_results":${limit.coerceIn(1,20)},"search_depth":"advanced","include_answer":true}"""
        val response = request("https://api.tavily.com/search", body, mapOf("Authorization" to "Bearer " + key))
        check(response.code in 200..299) { "Tavily HTTP " + response.code }
        val data = json.parseToJsonElement(response.body).jsonObject
        val rows = data["results"]?.jsonArray.orEmpty().mapNotNull { row ->
            val obj = row.jsonObject; val url = obj["url"]?.jsonPrimitive?.content ?: return@mapNotNull null
            SearchResult.SearchResultItem(obj["title"]?.jsonPrimitive?.content ?: url, url, obj["content"]?.jsonPrimitive?.content.orEmpty(), obj["published_date"]?.jsonPrimitive?.contentOrNull)
        }
        return SearchResult(answer = data["answer"]?.jsonPrimitive?.contentOrNull, items = rows)
    }

    private suspend fun searchExa(query: String, limit: Int, key: String): SearchResult {
        val body = """{"query":${json.encodeToString(query)},"numResults":${limit.coerceIn(1,20)},"contents":{"text":true}}"""
        val response = request("https://api.exa.ai/search", body, mapOf("x-api-key" to key))
        check(response.code in 200..299) { "Exa HTTP " + response.code }
        val data = json.parseToJsonElement(response.body).jsonObject
        val rows = data["results"]?.jsonArray.orEmpty().mapNotNull { row ->
            val obj = row.jsonObject; val url = obj["url"]?.jsonPrimitive?.content ?: return@mapNotNull null
            SearchResult.SearchResultItem(obj["title"]?.jsonPrimitive?.content ?: url, url, obj["text"]?.jsonPrimitive?.content.orEmpty(), obj["publishedDate"]?.jsonPrimitive?.contentOrNull)
        }
        return SearchResult(items = rows)
    }

    private data class Payload(val code: Int, val body: String)
    private suspend fun request(url: String, body: String? = null, headers: Map<String, String> = emptyMap()): Payload {
        require(url.length <= MAX_URL_LENGTH) { "URL exceeds the 2 KiB limit" }
        val addresses = validateFetchUrl(url, policy)
        val parsed = url.toHttpUrlOrNull() ?: error("Invalid HTTPS URL")
        val client = SearchService.httpClient.newBuilder().dns(pinnedDns(parsed.host, addresses))
            .proxy(Proxy.NO_PROXY).followRedirects(false).followSslRedirects(false)
            .connectTimeout(10, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS).callTimeout(25, TimeUnit.SECONDS).build()
        val builder = Request.Builder().url(parsed).header("User-Agent", "RikkaHub-Intelligence/1.0").header("Accept", "text/html,application/json,*/*")
        headers.forEach { (name, value) -> builder.header(name, value) }
        if (body != null) builder.post(body.toRequestBody("application/json; charset=utf-8".toMediaType()))
        return client.newCall(builder.build()).execute().use { response ->
            val buffer = Buffer(); val source = response.body.source(); var remaining = MAX_BYTES + 1
            while (remaining > 0) { val count = source.read(buffer, minOf(8192L, remaining)); if (count == -1L) break; remaining -= count }
            require(buffer.size <= MAX_BYTES) { "Response exceeds 1 MiB" }
            Payload(response.code, buffer.readUtf8())
        }
    }

    private suspend fun fetchDocument(url: String): Document {
        val response = request(url); check(response.code in 200..299) { "HTTP " + response.code }
        return Jsoup.parse(response.body, url)
    }

    private suspend fun scrapeUrls(urls: List<String>, options: SearchServiceOptions.RikkaHubIntelligenceOptions): ScrapedResult {
        val rows = urls.map { url ->
            require(url.length <= MAX_URL_LENGTH) { "URL exceeds the 2 KiB limit" }
            validateFetchUrl(url, policy)
            getCachedScrape(url)?.let { return@map it }
            val doc = fetchDocument(url)
            val content = if (options.firecrawlApiKey.isNotBlank()) {
                val body = """{"url":${json.encodeToString(url)},"formats":["markdown"]}"""
                val firecrawl = request("https://api.firecrawl.dev/v1/scrape", body, mapOf("Authorization" to "Bearer " + options.firecrawlApiKey))
                check(firecrawl.code in 200..299) { "Firecrawl HTTP " + firecrawl.code }
                val data = json.parseToJsonElement(firecrawl.body).jsonObject
                data["data"]?.jsonObject?.get("markdown")?.jsonPrimitive?.contentOrNull ?: cleanDocument(doc)
            } else {
                val jinaHeaders = if (options.jinaApiKey.isNotBlank()) mapOf("Authorization" to "Bearer " + options.jinaApiKey) else emptyMap()
                val jina = runCatching { request("https://r.jina.ai/" + url, headers = jinaHeaders).also { check(it.code in 200..299) }.body }.getOrNull()
                jina?.takeIf { it.length > 80 && !it.startsWith("Error", true) } ?: cleanDocument(doc)
            }
            val image = (doc.selectFirst("meta[property=og:image]")?.attr("content")
                ?: doc.selectFirst("meta[name=twitter:image]")?.attr("content"))?.let { java.net.URI(url).resolve(it).toString() }
            ScrapedResultUrl(url, sanitizePromptInjection(content).take(MAX_TEXT), ScrapedResultMetadata(
                title = doc.title().takeIf { it.isNotBlank() },
                description = doc.selectFirst("meta[name=description]")?.attr("content")?.takeIf { it.isNotBlank() },
                language = doc.selectFirst("html")?.attr("lang")?.takeIf { it.isNotBlank() },
                imageUrl = image
            )).also { putCachedScrape(url, it) }
        }
        return ScrapedResult(rows, Instant.now().toString())
    }

    internal fun pinnedDns(host: String, addresses: List<InetAddress>): Dns {
        require(addresses.isNotEmpty())
        return Dns { requested ->
            if (!requested.equals(host, true)) throw UnknownHostException("Unvalidated hostname")
            addresses
        }
    }

    internal fun parseHtmlFallback(url: String, html: String): ScrapedResultUrl {
        val doc = Jsoup.parse(html, url)
        val image = (doc.selectFirst("meta[property=og:image]")?.attr("content")
            ?: doc.selectFirst("meta[name=twitter:image]")?.attr("content"))
            ?.let { java.net.URI(url).resolve(it).toString() }
        return ScrapedResultUrl(url, cleanDocument(doc), ScrapedResultMetadata(
            title = doc.title().takeIf { it.isNotBlank() },
            description = doc.selectFirst("meta[name=description]")?.attr("content")?.takeIf { it.isNotBlank() },
            language = doc.selectFirst("html")?.attr("lang")?.takeIf { it.isNotBlank() },
            imageUrl = image
        ))
    }

    private fun cleanDocument(doc: Document): String {
        val noise = "script,style,noscript,svg,nav,footer,header,form,iframe,aside," +
            ".advert,.advertisement,.ads,.ad,.cookie,.cookie-banner,.newsletter,.social-share," +
            ".sidebar,.comments,[data-ad],[hidden],[aria-hidden=true],[style*=none],[style*=hidden]"
        doc.select(noise).remove()
        val root = doc.selectFirst("main,article,[role=main]") ?: doc.body() ?: return ""
        return sanitizePromptInjection(renderMarkdownNode(root)).take(MAX_TEXT)
    }

    private fun renderMarkdownNode(node: Node): String {
        if (node is TextNode) return node.wholeText
        if (node !is Element) return ""
        val tag = node.normalName()
        val children = node.childNodes().joinToString("") { renderMarkdownNode(it) }
        val text = children.trim()
        return when {
            tag.matches(Regex("h[1-6]")) -> {
                val level = tag.drop(1).toIntOrNull()?.coerceIn(1, 6) ?: 2
                "\n\n" + "#".repeat(level) + " " + text + "\n\n"
            }
            tag == "p" -> "\n\n" + text + "\n\n"
            tag == "br" -> "\n"
            tag == "strong" || tag == "b" -> "**" + text + "**"
            tag == "em" || tag == "i" -> "*" + text + "*"
            tag == "code" -> 96.toChar().toString() + node.text().take(MAX_TEXT) + 96.toChar()
            tag == "pre" -> {
                val code = node.selectFirst("code")
                val language = code?.classNames()?.firstOrNull { it.startsWith("language-") }?.removePrefix("language-").orEmpty()
                val fence = 96.toChar().toString().repeat(3)
                "\n\n" + fence + language + "\n" + (code ?: node).wholeText().take(MAX_TEXT) + "\n" + fence + "\n\n"
            }
            tag == "a" -> {
                val href = node.absUrl("href")
                if (href.startsWith("https://") && href.length <= MAX_URL_LENGTH && text.isNotBlank()) "[" + text + "](" + href + ")" else text
            }
            tag == "li" -> "- " + text + "\n"
            tag == "ul" || tag == "ol" -> {
                val rows = node.children().filter { it.normalName() == "li" }
                if (tag == "ol") rows.mapIndexed { index, row ->
                    (index + 1).toString() + ". " + renderMarkdownNode(row).trimStart('-', ' ').trim()
                }.joinToString("\n", prefix = "\n", postfix = "\n")
                else rows.joinToString("") { renderMarkdownNode(it) }.let { "\n" + it + "\n" }
            }
            tag == "blockquote" -> text.lines().joinToString("\n") { "> " + it } + "\n\n"
            tag == "table" -> renderMarkdownTable(node)
            else -> children
        }
    }

    private fun renderMarkdownTable(table: Element): String {
        val rows = table.select("tr")
        if (rows.isEmpty()) return ""
        fun cells(row: Element) = row.children()
            .filter { it.normalName() == "th" || it.normalName() == "td" }
            .map { it.text().replace("|", "\\|").trim() }
        val firstRow = rows.firstOrNull() ?: return ""
        val header = cells(firstRow)
        if (header.isEmpty()) return ""
        val divider = header.joinToString("|", prefix = "|", postfix = "|") { "---" }
        val headerLine = header.joinToString("|", prefix = "|", postfix = "|")
        val body = rows.drop(1).joinToString("\n") { row ->
            val values = cells(row).let { it + List((header.size - it.size).coerceAtLeast(0)) { "" } }
            values.take(header.size).joinToString("|", prefix = "|", postfix = "|")
        }
        return "\n\n" + headerLine + "\n" + divider + "\n" + body + "\n\n"
    }
}

internal class TtlLruCache<K : Any, V : Any>(
    private val maxSize: Int,
    private val ttlMillis: Long,
    private val clock: () -> Long = { System.currentTimeMillis() },
) {
    private data class Entry<V>(val value: V, val expiresAt: Long)
    private val entries = LinkedHashMap<K, Entry<V>>(maxSize, 0.75f, true)

    init {
        require(maxSize > 0)
        require(ttlMillis > 0)
    }

    @Synchronized
    fun get(key: K, nowMillis: Long = clock()): V? {
        val entry = entries[key] ?: return null
        if (entry.expiresAt <= nowMillis) {
            entries.remove(key)
            return null
        }
        return entry.value
    }

    @Synchronized
    fun put(key: K, value: V, nowMillis: Long = clock()) {
        entries[key] = Entry(value, nowMillis + ttlMillis)
        while (entries.size > maxSize) {
            val eldest = entries.entries.iterator()
            if (!eldest.hasNext()) break
            eldest.next()
            eldest.remove()
        }
    }

    @Synchronized
    fun clear() = entries.clear()
}
