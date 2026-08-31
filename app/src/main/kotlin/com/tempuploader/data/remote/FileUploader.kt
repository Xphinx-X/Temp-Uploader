package com.tempuploader.data.remote

import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult

interface FileUploader {
    val host: Host
    suspend fun upload(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        onProgress: (Float) -> Unit
    ): Result<UploadResult>
}
