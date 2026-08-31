package com.tempuploader.domain.model

data class UploadRequest(
    val fileUri: String,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String,
    val hosts: List<Host>
)
