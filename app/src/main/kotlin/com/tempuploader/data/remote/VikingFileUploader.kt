package com.tempuploader.data.remote

import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult
import com.tempuploader.domain.model.UploadSource
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

class VikingFileUploader @Inject constructor(
    private val client: HttpClient
) : FileUploader {

    override val host = Host.VIKINGFILE

    override suspend fun upload(
        source: UploadSource,
        onProgress: (Float) -> Unit
    ): Result<UploadResult> {
        return try {
            onProgress(0.05f)

            val serverResponse = client.get("https://vikingfile.com/api/get-server").bodyAsText()
            val serverUrl = Json.parseToJsonElement(serverResponse)
                .jsonObject["server"]
                ?.jsonPrimitive
                ?.content
                ?: return Result.failure(Exception("Failed to get upload server"))

            val response = client.post(serverUrl) {
                trackUploadProgress { progress ->
                    // Reserve the last 5% for the server's response processing.
                    onProgress(0.05f + progress * 0.95f)
                }
                setBody(MultiPartFormDataContent(
                    formData {
                        appendFilePart(source)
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
                        fileName = source.fileName,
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
