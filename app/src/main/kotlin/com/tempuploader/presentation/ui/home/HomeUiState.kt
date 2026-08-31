package com.tempuploader.presentation.ui.home

import com.tempuploader.domain.model.Host

sealed interface HomeEvent {
    data object PickFile : HomeEvent
    data class ToggleHost(val host: Host) : HomeEvent
    data object SelectAllHosts : HomeEvent
    data object DeselectAllHosts : HomeEvent
    data object Upload : HomeEvent
    data object NavigateToHistory : HomeEvent
}

data class HomeUiState(
    val fileName: String = "",
    val fileSize: Long = 0,
    val mimeType: String = "",
    val selectedHosts: Set<Host> = emptySet(),
    val isUploading: Boolean = false,
    val uploadProgress: Map<Host, Float> = emptyMap(),
    val completedUploads: List<CompletedUpload> = emptyList(),
    val error: String? = null
)

data class CompletedUpload(
    val host: Host,
    val url: String,
    val success: Boolean,
    val mimeType: String? = null
)
