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
        description = "No fixed limit published",
        fileExpiry = "Inactive files may expire",
        downloadLimit = "100 GB/month",
        anonymous = true
    ),
    BUZZHEAVIER(
        displayName = "Buzzheavier",
        baseUrl = "https://w.buzzheavier.com",
        maxFileSizeMB = Int.MAX_VALUE,
        requiresAuth = false,
        description = "No limit",
        fileExpiry = "8 days → up to 60 days with activity",
        downloadLimit = "No limit",
        anonymous = true
    ),
    CATBOX(
        displayName = "Catbox",
        baseUrl = "https://catbox.moe",
        maxFileSizeMB = 200,
        requiresAuth = false,
        description = "200 MB",
        fileExpiry = "No automatic expiry",
        downloadLimit = "No published limit",
        anonymous = true
    ),
    TMPFILES(
        displayName = "Tmpfiles",
        baseUrl = "https://tmpfiles.org",
        maxFileSizeMB = 100,
        requiresAuth = false,
        description = "100 MB",
        fileExpiry = "1 hour",
        downloadLimit = "No published limit",
        anonymous = true
    ),
    WAIFUVAULT(
        displayName = "WaifuVault",
        baseUrl = "https://waifuvault.moe",
        maxFileSizeMB = 500,
        requiresAuth = false,
        description = "500 MB",
        fileExpiry = "30 days",
        downloadLimit = "No published limit",
        anonymous = true
    ),
    TEMPSH(
        displayName = "Temp.sh",
        baseUrl = "https://temp.sh",
        maxFileSizeMB = 4096,
        requiresAuth = false,
        description = "4 GB",
        fileExpiry = "3 days",
        downloadLimit = "No published limit",
        anonymous = true
    ),
    VIKINGFILE(
        displayName = "VikingFile",
        baseUrl = "https://vikingfile.com",
        maxFileSizeMB = Int.MAX_VALUE,
        requiresAuth = false,
        description = "Unlimited",
        fileExpiry = "15 days after last download",
        downloadLimit = "Unlimited",
        anonymous = true
    );

    val maxFileSizeBytes: Long
        get() = maxFileSizeMB.toLong() * 1024 * 1024
}