package com.tempuploader.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "upload_history")
data class UploadHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val host: String,
    val url: String,
    val fileSize: Long,
    val mimeType: String? = null,
    val timestamp: Long
)
