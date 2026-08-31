package com.tempuploader.domain.model

enum class Host(
    val displayName: String,
    val baseUrl: String,
    val maxFileSizeMB: Int,
    val requiresAuth: Boolean,
    val description: String,
    val fileExpiry: String,
    val downloadLimit: String,
    val anonymous: Boolean = true
) {
    GOFILE(
        displayName = "Gofile",
        baseUrl = "https://upload.gofile.io",
        maxFileSizeMB = Int.MAX_VALUE,
        requiresAuth = false,
        description = "Unlimited storage, fast downloads. No account needed.",
        fileExpiry = "Files kept until server cleanup",
        downloadLimit = "Unlimited downloads",
        anonymous = true
    ),
    BUZZHEAVIER(
        displayName = "Buzzheavier",
        baseUrl = "https://w.buzzheavier.com",
        maxFileSizeMB = Int.MAX_VALUE,
        requiresAuth = false,
        description = "Large file hosting with no size limits.",
        fileExpiry = "Files kept for 30+ days",
        downloadLimit = "Unlimited downloads",
        anonymous = true
    ),
    CATBOX(
        displayName = "Catbox",
        baseUrl = "https://catbox.moe",
        maxFileSizeMB = 200,
        requiresAuth = false,
        description = "Simple, reliable file hosting. No registration required.",
        fileExpiry = "Files expire after 1 hour",
        downloadLimit = "Unlimited downloads",
        anonymous = true
    ),
    TMPFILES(
        displayName = "Tmpfiles",
        baseUrl = "https://tmpfiles.org",
        maxFileSizeMB = 100,
        requiresAuth = false,
        description = "Temporary file sharing. Quick and anonymous.",
        fileExpiry = "Files expire after 1 hour",
        downloadLimit = "Unlimited downloads",
        anonymous = true
    ),
    WAIFUVAULT(
        displayName = "WaifuVault",
        baseUrl = "https://waifuvault.moe",
        maxFileSizeMB = Int.MAX_VALUE,
        requiresAuth = false,
        description = "Anime-focused hosting with generous limits.",
        fileExpiry = "Files kept indefinitely",
        downloadLimit = "Unlimited downloads",
        anonymous = true
    ),
    TEMPSH(
        displayName = "Temp.sh",
        baseUrl = "https://temp.sh",
        maxFileSizeMB = 4096,
        requiresAuth = false,
        description = "CLI-friendly temp hosting. Up to 4GB.",
        fileExpiry = "Files expire after 14 days",
        downloadLimit = "Unlimited downloads",
        anonymous = true
    );

    val maxFileSizeBytes: Long
        get() = maxFileSizeMB.toLong() * 1024 * 1024
}
