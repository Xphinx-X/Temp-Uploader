package com.tempuploader.data.remote

import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

class VikingFileUploader @Inject constructor(
    private val client: HttpClient
) : FileUploader {

    override val host = Host.VIKINGFILE

    override suspend fun upload(
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        onProgress: (Float) -> Unit
    ): Result<UploadResult> {
        return try {
            onProgress(0.1f)

            val serverResponse = client.get("https://vikingfile.com/api/get-server").bodyAsText()
            val serverUrl = Json.parseToJsonElement(serverResponse)
                .jsonObject["server"]
                ?.jsonPrimitive
                ?.content
                ?: return Result.failure(Exception("Failed to get upload server"))

            onProgress(0.2f)

            val response = client.post(serverUrl) {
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
                        append("user", "")
                    }
                ))
            }

            val responseBody = response.bodyAsText()
            val json = Json.parseToJsonElement(responseBody).jsonObject

            val url = json["url"]?.jsonPrimitive?.content
            val size = json["size"]?.jsonPrimitive?.content?.toLongOrNull()

            if (url != null && size != null) {
                onProgress(1f)
                Result.success(
                    UploadResult(
                        fileName = fileName,
                        host = host,
                        url = url,
                        fileSize = size
                    )
                )
            } else {
                Result.failure(Exception("Upload failed: $responseBody"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}