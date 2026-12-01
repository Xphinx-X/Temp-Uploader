package com.tempuploader.data.remote

import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult
import com.tempuploader.domain.model.UploadSource
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject

class TmpfilesUploader @Inject constructor(
    private val client: HttpClient
) : FileUploader {

    private val json = Json { ignoreUnknownKeys = true }

    override val host = Host.TMPFILES

    override suspend fun upload(
        source: UploadSource,
        onProgress: (Float) -> Unit
    ): Result<UploadResult> {
        return try {
            val response = client.post("https://tmpfiles.org/api/v1/upload") {
                trackUploadProgress(onProgress)
                setBody(MultiPartFormDataContent(
                    formData {
                        // Tmpfiles rejects non-ASCII names with a 422, so the
                        // filename is reduced to a conservative ASCII subset.
                        appendFilePart(source, asciiOnlyName = true)
                    }
                ))
            }

            val bodyText = response.bodyAsText()
            val responseBody = runCatching {
                json.decodeFromString<TmpfilesResponse>(bodyText)
            }.getOrNull()

            val downloadUrl = responseBody?.data?.url
            val success = response.status.value in 200..299 &&
                responseBody?.status == "success" &&
                !downloadUrl.isNullOrBlank()

            if (success) {
                onProgress(1f)
                Result.success(
                    UploadResult(
                        fileName = source.fileName,
                        host = host,
                        url = downloadUrl!!.replace("tmpfiles.org/", "tmpfiles.org/dl/"),
                        fileSize = source.size
                    )
                )
            } else {
                // Tmpfiles reports validation problems in the top-level `message`
                // (e.g. "Invalid file extension."), not in `data`.
                val reason = responseBody?.message
                    ?: responseBody?.data?.message
                    ?: responseBody?.status
                    ?: bodyText.take(200).ifBlank { "HTTP ${response.status.value}" }
                Result.failure(Exception(reason))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Serializable
data class TmpfilesResponse(
    val status: String? = null,
    val message: String? = null,
    val data: TmpfilesData? = null
)

@Serializable
data class TmpfilesData(
    val url: String? = null,
    val message: String? = null
)
