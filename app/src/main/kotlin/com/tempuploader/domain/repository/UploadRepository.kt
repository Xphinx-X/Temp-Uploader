package com.tempuploader.domain.repository

import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult
import kotlinx.coroutines.flow.Flow

interface UploadRepository {
    suspend fun upload(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        host: Host,
        onProgress: (Float) -> Unit
    ): Result<UploadResult>

    fun getUploadHistory(): Flow<List<UploadResult>>
    suspend fun deleteUpload(result: UploadResult)
    suspend fun clearHistory()
}
