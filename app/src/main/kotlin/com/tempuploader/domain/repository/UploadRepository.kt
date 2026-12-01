package com.tempuploader.domain.repository

import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult
import com.tempuploader.domain.model.UploadSource
import kotlinx.coroutines.flow.Flow

interface UploadRepository {
    suspend fun upload(
        source: UploadSource,
        host: Host,
        onProgress: (Float) -> Unit
    ): Result<UploadResult>

    fun getUploadHistory(): Flow<List<UploadResult>>
    suspend fun deleteUpload(result: UploadResult)
    suspend fun clearHistory()
}
