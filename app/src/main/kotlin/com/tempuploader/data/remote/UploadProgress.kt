package com.tempuploader.data.remote

import android.webkit.MimeTypeMap
import com.tempuploader.domain.model.UploadSource
import io.ktor.client.plugins.onUpload
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.forms.ChannelProvider
import io.ktor.client.request.forms.FormBuilder
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.utils.io.jvm.javaio.toByteReadChannel
import io.ktor.utils.io.pool.ByteArrayPool

/**
 * Converts Ktor's per-chunk upload callbacks into 0f..1f progress.
 *
 * Ktor reports progress for every chunk (often several KB), so updates are
 * throttled to whole percentages to avoid flooding the UI with state changes.
 */
internal class UploadProgressTracker(
    private val onProgress: (Float) -> Unit
) {
    private var lastPercent = -1

    fun onBytesSent(bytesSentTotal: Long, contentLength: Long?) {
        if (contentLength == null || contentLength <= 0L) return
        val percent = ((bytesSentTotal * 100) / contentLength).toInt().coerceIn(0, 100)
        if (percent == lastPercent) return
        lastPercent = percent
        onProgress(percent / 100f)
    }
}

/**
 * Wires [onProgress] into Ktor's upload progress pipeline for this request.
 * Progress is only reported when the request body has a known content length.
 */
internal fun HttpRequestBuilder.trackUploadProgress(
    onProgress: (Float) -> Unit
): UploadProgressTracker {
    val tracker = UploadProgressTracker(onProgress)
    onUpload { bytesSentTotal, contentLength ->
        tracker.onBytesSent(bytesSentTotal, contentLength)
    }
    return tracker
}

/**
 * Appends [source] as a streamed multipart file part.
 *
 * [ChannelProvider] must be used instead of [io.ktor.client.request.forms.InputProvider]:
 * in Ktor 3.0.3 the `InputProvider` multipart path calls `writePacket`, which
 * `transferFrom`s the whole source into the channel buffer at once. That buffers
 * the entire file in memory and OOMs large uploads. `ChannelProvider` is copied
 * in bounded chunks (~1 MB) via `ByteReadChannel.copyTo`.
 *
 * Passing the known size lets Ktor emit a Content-Length header, which both
 * enables upload progress reporting and avoids chunked transfer encoding.
 */
internal fun FormBuilder.appendFilePart(
    source: UploadSource,
    name: String = "file",
    asciiOnlyName: Boolean = false
) {
    append(
        name,
        ChannelProvider(source.size.takeIf { it > 0L }) {
            source.openStream().toByteReadChannel(pool = ByteArrayPool)
        },
        Headers.build {
            append(HttpHeaders.ContentType, source.mimeType)
            append(
                HttpHeaders.ContentDisposition,
                "filename=\"${safeUploadFileName(source.fileName, source.mimeType, asciiOnlyName)}\""
            )
        }
    )
}

/**
 * Longest extension Tmpfiles accepts: `len.aaaaa` uploads, `len.aaaaaa` is
 * rejected with `Invalid file extension.`
 */
private const val MAX_EXTENSION_LENGTH = 5

/**
 * Builds a filename that is safe to put in a multipart header.
 *
 * Straight quotes would terminate the quoted `filename` value, so they are
 * replaced. When [asciiOnly] is set, anything outside a conservative ASCII set
 * is folded away too: Tmpfiles answers `422 Invalid file extension.` for names
 * containing invisible format characters, full-width punctuation or a
 * non-ASCII extension, even though the extension "looks" fine.
 *
 * Names without a usable extension get one derived from [mimeType], because
 * Tmpfiles rejects extensionless names. The original name is still kept in the
 * UI and upload history.
 */
internal fun safeUploadFileName(
    fileName: String,
    mimeType: String,
    asciiOnly: Boolean = false
): String {
    val base = sanitizeUploadName(fileName.substringBeforeLast('.', fileName), asciiOnly)
        .ifBlank { "file" }
        .let { if (asciiOnly && it.none(Char::isAsciiLetterOrDigit)) "file" else it }
    val extension = sanitizeUploadName(fileName.substringAfterLast('.', ""), asciiOnly)

    if (isUsableExtension(extension)) return "$base.$extension"
    // A trailing dot or junk extension leaves the real one behind in the base.
    if (isUsableExtension(base.substringAfterLast('.', ""))) return base
    return "$base.${extensionForMimeType(mimeType)}"
}

private fun sanitizeUploadName(fileName: String, asciiOnly: Boolean): String {
    val builder = StringBuilder(fileName.length)
    for (char in fileName) {
        val keep = if (asciiOnly) {
            char.isAsciiLetterOrDigit() || char in " .-_()[]"
        } else {
            char.code >= 32 && char !in "\"\\/:*?<>|"
        }
        if (keep) {
            // Never start with punctuation; a leading dot hides the name.
            if (builder.isEmpty() && !char.isLetterOrDigit()) continue
            builder.append(char)
        } else if (builder.isNotEmpty() && builder.last() != '_') {
            builder.append('_')
        }
    }
    return builder.toString().trim().trimStart('.').trimEnd('.', ' ', '_')
}

private fun isUsableExtension(extension: String): Boolean =
    extension.length in 1..MAX_EXTENSION_LENGTH && extension.all(Char::isAsciiLetterOrDigit)

private fun Char.isAsciiLetterOrDigit(): Boolean =
    this in 'a'..'z' || this in 'A'..'Z' || this in '0'..'9'

private fun extensionForMimeType(mimeType: String): String {
    val fromMime = MimeTypeMap.getSingleton()
        .getExtensionFromMimeType(mimeType)
        ?.lowercase()
        ?.takeIf(::isUsableExtension)
    return fromMime ?: "bin"
}
