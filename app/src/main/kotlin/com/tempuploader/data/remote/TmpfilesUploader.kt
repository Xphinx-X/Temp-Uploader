package com.tempuploader.data.remote

import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject

class TmpfilesUploader @Inject constructor(
    private val client: HttpClient
) : FileUploader {

    override val host = Host.TMPFILES

    override suspend fun upload(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        onProgress: (Float) -> Unit
    ): Result<UploadResult> {
        return try {
            val response = client.post("https://tmpfiles.org/api/v1/upload") {
                setBody(MultiPartFormDataContent(
                    formData {
                        append(
                            "file",
                            fileBytes,
                            Headers.build {
                                append(HttpHeaders.ContentType, mimeType)
                                append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                            }
                        )
                    }
                ))
            }

            val json = Json { ignoreUnknownKeys = true }
            val responseBody = json.decodeFromString<TmpfilesResponse>(response.bodyAsText())

            if (responseBody.status == "success") {
                val url = responseBody.data?.url
                    ?.replace("tmpfiles.org/", "tmpfiles.org/dl/")
                    ?: ""
                onProgress(1f)
                Result.success(
                    UploadResult(
                        fileName = fileName,
                        host = host,
                        url = url,
                        fileSize = fileBytes.size.toLong()
                    )
                )
            } else {
                Result.failure(Exception(responseBody.status ?: "Upload failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Serializable
data class TmpfilesResponse(
    val status: String? = null,
    val data: TmpfilesData? = null
)

@Serializable
data class TmpfilesData(
    val url: String? = null
)
