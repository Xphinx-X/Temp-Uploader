package com.tempuploader.domain.model

data class UploadResult(
    val id: Long = 0,
    val fileName: String,
    val host: Host,
    val url: String,
    val fileSize: Long,
    val mimeType: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
