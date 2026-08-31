package com.tempuploader.data.repository

import com.tempuploader.data.local.UploadHistoryDao
import com.tempuploader.data.local.UploadHistoryEntity
import com.tempuploader.data.remote.FileUploader
import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult
import com.tempuploader.domain.repository.UploadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UploadRepositoryImpl @Inject constructor(
    private val uploaders: Map<Host, @JvmSuppressWildcards FileUploader>,
    private val dao: UploadHistoryDao
) : UploadRepository {

    override suspend fun upload(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        host: Host,
        onProgress: (Float) -> Unit
    ): Result<UploadResult> {
        val uploader = uploaders[host]
            ?: return Result.failure(Exception("Unsupported host: ${host.name}"))

        val result = uploader.upload(fileBytes, fileName, mimeType, onProgress)
        result.getOrNull()?.let { uploadResult ->
            dao.insert(
                UploadHistoryEntity(
                    fileName = uploadResult.fileName,
                    host = uploadResult.host.name,
                    url = uploadResult.url,
                    fileSize = uploadResult.fileSize,
                    mimeType = uploadResult.mimeType,
                    timestamp = uploadResult.timestamp
                )
            )
        }
        return result
    }

    override fun getUploadHistory(): Flow<List<UploadResult>> {
        return dao.getAll().map { entities ->
            entities.map { entity ->
                UploadResult(
                    id = entity.id,
                    fileName = entity.fileName,
                    host = Host.valueOf(entity.host),
                    url = entity.url,
                    fileSize = entity.fileSize,
                    mimeType = entity.mimeType,
                    timestamp = entity.timestamp
                )
            }
        }
    }

    override suspend fun deleteUpload(result: UploadResult) {
        dao.delete(
            UploadHistoryEntity(
                id = result.id,
                fileName = result.fileName,
                host = result.host.name,
                url = result.url,
                fileSize = result.fileSize,
                mimeType = result.mimeType,
                timestamp = result.timestamp
            )
        )
    }

    override suspend fun clearHistory() {
        dao.deleteAll()
    }
}
