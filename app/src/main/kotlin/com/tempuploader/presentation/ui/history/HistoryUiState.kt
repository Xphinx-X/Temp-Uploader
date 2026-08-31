package com.tempuploader.presentation.ui.history

import com.tempuploader.domain.model.UploadResult

sealed interface HistoryEvent {
    data object LoadHistory : HistoryEvent
    data class DeleteItem(val result: UploadResult) : HistoryEvent
    data object ClearAll : HistoryEvent
}

data class HistoryUiState(
    val uploads: List<UploadResult> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
