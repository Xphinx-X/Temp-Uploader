package com.tempuploader.data.remote

import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import kotlinx.serialization.json.Json
import javax.inject.Inject

class GofileUploader @Inject constructor(
    private val client: HttpClient
) : FileUploader {

    override val host = Host.GOFILE

    override suspend fun upload(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        onProgress: (Float) -> Unit
    ): Result<UploadResult> {
        return try {
            val response = client.post("https://upload.gofile.io/uploadfile") {
                headers {
                    append(HttpHeaders.Accept, "application/json")
                }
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
            val responseBody = json.decodeFromString<GofileResponse>(response.bodyAsText())

            if (responseBody.status == "ok") {
                onProgress(1f)
                Result.success(
                    UploadResult(
                        fileName = fileName,
                        host = host,
                        url = responseBody.data?.downloadPage ?: "",
                        fileSize = fileBytes.size.toLong()
                    )
                )
            } else {
                Result.failure(Exception(responseBody.data?.message ?: "Upload failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@kotlinx.serialization.Serializable
data class GofileResponse(
    val status: String,
    val data: GofileData? = null
)

@kotlinx.serialization.Serializable
data class GofileData(
    val downloadPage: String? = null,
    val code: String? = null,
    val parentFolder: String? = null,
    val fileId: String? = null,
    val fileName: String? = null,
    val md5: String? = null,
    val message: String? = null
)
