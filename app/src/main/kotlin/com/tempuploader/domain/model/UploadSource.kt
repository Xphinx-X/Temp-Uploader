package com.tempuploader.domain.model

import java.io.InputStream

/**
 * A file payload that can be streamed into an HTTP request.
 *
 * Implementations must be able to open a fresh [InputStream] for every upload,
 * because the same source is uploaded sequentially to each selected host.
 * The stream is consumed lazily so the file never has to fit in memory.
 */
interface UploadSource {
    val fileName: String
    val mimeType: String

    /** File size in bytes, or 0 when the size cannot be determined. */
    val size: Long

    fun openStream(): InputStream
}
