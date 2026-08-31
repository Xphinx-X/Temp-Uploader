package com.tempuploader.data.remote

import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject

class WaifuvaultUploader @Inject constructor(
    private val client: HttpClient
) : FileUploader {

    override val host = Host.WAIFUVAULT

    override suspend fun upload(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        onProgress: (Float) -> Unit
    ): Result<UploadResult> {
        return try {
            val response = client.put("https://waifuvault.moe/rest") {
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
            val responseBody = json.decodeFromString<WaifuvaultResponse>(response.bodyAsText())

            if (responseBody.url != null) {
                onProgress(1f)
                Result.success(
                    UploadResult(
                        fileName = fileName,
                        host = host,
                        url = responseBody.url,
                        fileSize = fileBytes.size.toLong()
                    )
                )
            } else {
                Result.failure(Exception(responseBody.error ?: "Upload failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Serializable
data class WaifuvaultResponse(
    val url: String? = null,
    val token: String? = null,
    val error: String? = null
)
