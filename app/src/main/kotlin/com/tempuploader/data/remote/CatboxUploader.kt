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
import javax.inject.Inject

class CatboxUploader @Inject constructor(
    private val client: HttpClient
) : FileUploader {

    override val host = Host.CATBOX

    override suspend fun upload(
        source: UploadSource,
        onProgress: (Float) -> Unit
    ): Result<UploadResult> {
        return try {
            val response = client.post("https://catbox.moe/user/api.php") {
                trackUploadProgress(onProgress)
                setBody(MultiPartFormDataContent(
                    formData {
                        append(key = "reqtype", value = "fileupload")
                        appendFilePart(source, name = "fileToUpload")
                    }
                ))
            }

            val url = response.bodyAsText().trim()
            if (url.startsWith("https://files.catbox.moe/")) {
                onProgress(1f)
                Result.success(
                    UploadResult(
                        fileName = source.fileName,
                        host = host,
                        url = url,
                        fileSize = source.size
                    )
                )
            } else {
                Result.failure(Exception("Upload failed: $url"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
