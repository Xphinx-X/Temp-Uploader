package com.tempuploader.data.remote

import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult
import com.tempuploader.domain.model.UploadSource

interface FileUploader {
    val host: Host
    suspend fun upload(
        source: UploadSource,
        onProgress: (Float) -> Unit
    ): Result<UploadResult>
}
