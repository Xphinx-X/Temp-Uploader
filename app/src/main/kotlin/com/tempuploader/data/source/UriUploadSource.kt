package com.tempuploader.data.source

import android.content.Context
import android.net.Uri
import com.tempuploader.domain.model.UploadSource
import java.io.FileNotFoundException
import java.io.InputStream

/**
 * Streams a Storage Access Framework document from its content URI.
 *
 * The URI is reopened on every [openStream] call, so no file bytes are ever
 * held in memory and the same document can be uploaded to multiple hosts.
 */
class UriUploadSource(
    private val context: Context,
    private val uri: Uri,
    override val fileName: String,
    override val mimeType: String,
    override val size: Long
) : UploadSource {

    override fun openStream(): InputStream {
        return context.contentResolver.openInputStream(uri)
            ?: throw FileNotFoundException("Cannot open $uri")
    }
}
