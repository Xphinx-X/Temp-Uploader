package com.tempuploader.data.remote

import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult
import com.tempuploader.domain.model.UploadSource
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.headers
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject

class BuzzheavierUploader @Inject constructor(
    private val client: HttpClient
) : FileUploader {

    override val host = Host.BUZZHEAVIER

    override suspend fun upload(
        source: UploadSource,
        onProgress: (Float) -> Unit
    ): Result<UploadResult> {
        return try {
            val response = client.put("https://w.buzzheavier.com/${source.fileName}") {
                trackUploadProgress(onProgress)
                headers {
                    append(HttpHeaders.ContentType, source.mimeType)
                }
                setBody(MultiPartFormDataContent(
                    formData {
                        appendFilePart(source)
                    }
                ))
            }

            val bodyText = response.bodyAsText()
            val json = Json { ignoreUnknownKeys = true }

            try {
                val responseBody = json.decodeFromString<BuzzheavierResponse>(bodyText)
                if (responseBody.data?.id != null) {
                    onProgress(1f)
                    return Result.success(
                        UploadResult(
                            fileName = source.fileName,
                            host = host,
                            url = "https://buzzheavier.com/${responseBody.data.id}",
                            fileSize = source.size
                        )
                    )
                }
            } catch (_: Exception) {}

            if (bodyText.contains("id")) {
                val idMatch = Regex(""""id"\s*:\s*"([^"]+)"""").find(bodyText)
                if (idMatch != null) {
                    val id = idMatch.groupValues[1]
                    onProgress(1f)
                    return Result.success(
                        UploadResult(
                            fileName = source.fileName,
                            host = host,
                            url = "https://buzzheavier.com/$id",
                            fileSize = source.size
                        )
                    )
                }
            }

            Result.failure(Exception("Upload failed: $bodyText"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Serializable
data class BuzzheavierResponse(
    val code: Int? = null,
    val data: BuzzheavierData? = null
)

@Serializable
data class BuzzheavierData(
    val id: String? = null,
    val name: String? = null
)
