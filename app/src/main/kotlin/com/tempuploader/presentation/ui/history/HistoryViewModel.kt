package com.tempuploader.presentation.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tempuploader.domain.model.UploadResult
import com.tempuploader.domain.repository.UploadRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val uploadRepository: UploadRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HistoryUiState())
    val state: StateFlow<HistoryUiState> = _state.asStateFlow()

    init {
        loadHistory()
    }

    fun onEvent(event: HistoryEvent) {
        when (event) {
            HistoryEvent.LoadHistory -> loadHistory()
            is HistoryEvent.DeleteItem -> deleteItem(event.result)
            HistoryEvent.ClearAll -> clearAll()
        }
    }

    private fun loadHistory() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            uploadRepository.getUploadHistory().collect { uploads ->
                _state.update {
                    it.copy(uploads = uploads, isLoading = false)
                }
            }
        }
    }

    private fun deleteItem(result: UploadResult) {
        viewModelScope.launch {
            uploadRepository.deleteUpload(result)
        }
    }

    private fun clearAll() {
        viewModelScope.launch {
            uploadRepository.clearHistory()
        }
    }
}
