package me.rerere.rikkahub.data.sync.s3

import kotlinx.serialization.Serializable

@Serializable
data class S3Config(
    val endpoint: String = "",
    val accessKeyId: String = "",
    val secretAccessKey: String = "",
    val bucket: String = "",
    val region: String = "auto",
    val pathStyle: Boolean = true,
    val path: String = "rikkahub_backups",
    val items: List<BackupItem> = listOf(
        BackupItem.DATABASE,
        BackupItem.FILES
    ),
) {
    val host: String
        get() = endpoint
            .removePrefix("https://")
            .removePrefix("http://")
            .trimEnd('/')

    val isHttps: Boolean
        get() = endpoint.startsWith("https://")

    /** endpoint 没写协议时补上 https://，给不需要兼容旧行为的配置用。 */
    fun withHttpsByDefault(): S3Config =
        if (endpoint.isBlank() || "://" in endpoint) this else copy(endpoint = "https://$endpoint")

    /**
     * Validated object-key prefix for backups. A blank path stores backups at the bucket root.
     * Separators are normalized; traversal segments, backslashes and control characters are rejected.
     */
    fun backupPrefix(): String {
        val normalized = path.trim().trim('/')
        require(normalized.length <= 512) { "S3 backup path is too long" }
        require('\\' !in normalized && normalized.none { it.code < 0x20 || it.code == 0x7f }) {
            "S3 backup path contains an invalid character"
        }
        val segments = normalized.split('/').filter { it.isNotEmpty() }
        require(segments.all { it != "." && it != ".." && it.length <= 255 }) {
            "S3 backup path contains an invalid segment"
        }
        return if (segments.isEmpty()) "" else segments.joinToString("/") + "/"
    }

    fun bucketUrl(): String {
        return if (pathStyle) {
            "${endpoint.trimEnd('/')}/$bucket"
        } else {
            val scheme = if (isHttps) "https://" else "http://"
            "$scheme$bucket.$host"
        }
    }

    @Serializable
    enum class BackupItem {
        DATABASE,
        FILES,
    }
}
