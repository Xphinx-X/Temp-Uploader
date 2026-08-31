package com.tempuploader.domain.model

sealed interface UploadStatus {
    data object Idle : UploadStatus
    data class Uploading(
        val host: Host,
        val fileName: String,
        val progress: Float = 0f
    ) : UploadStatus
    data class Success(
        val results: List<UploadResult>
    ) : UploadStatus
    data class Error(
        val message: String,
        val host: Host? = null
    ) : UploadStatus
}
