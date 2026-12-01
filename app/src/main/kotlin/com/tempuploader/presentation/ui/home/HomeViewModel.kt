package com.tempuploader.presentation.ui.home

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tempuploader.data.source.UriUploadSource
import com.tempuploader.domain.model.Host
import com.tempuploader.domain.model.UploadResult
import com.tempuploader.domain.repository.UploadRepository
import com.tempuploader.util.FileUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val application: Application,
    private val uploadRepository: UploadRepository
) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private var fileUri: Uri? = null

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.PickFile -> { /* Handled by UI */ }
            is HomeEvent.ToggleHost -> toggleHost(event.host)
            HomeEvent.SelectAllHosts -> _state.update {
                it.copy(selectedHosts = Host.entries.toSet())
            }
            HomeEvent.DeselectAllHosts -> _state.update {
                it.copy(selectedHosts = emptySet())
            }
            HomeEvent.Upload -> uploadFiles()
            HomeEvent.NavigateToHistory -> { /* Handled by nav */ }
        }
    }

    fun onFilePicked(uri: Uri) {
        fileUri = uri
        val context = application
        _state.update {
            it.copy(
                fileName = FileUtils.getFileName(context, uri),
                fileSize = FileUtils.getFileSize(context, uri),
                mimeType = FileUtils.getMimeType(context, uri),
                error = null,
                completedUploads = emptyList()
            )
        }
    }

    private fun toggleHost(host: Host) {
        _state.update { current ->
            val newHosts = if (host in current.selectedHosts) {
                current.selectedHosts - host
            } else {
                current.selectedHosts + host
            }
            current.copy(selectedHosts = newHosts)
        }
    }

    private fun uploadFiles() {
        val uri = fileUri ?: return
        val currentState = _state.value
        if (currentState.selectedHosts.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            _state.update {
                it.copy(isUploading = true, completedUploads = emptyList(), error = null)
            }

            val context = application
            val source = UriUploadSource(
                context = context,
                uri = uri,
                fileName = currentState.fileName,
                mimeType = currentState.mimeType,
                size = currentState.fileSize
            )
            val results = mutableListOf<CompletedUpload>()

            for (host in currentState.selectedHosts) {
                if (source.size > 0L && source.size > host.maxFileSizeBytes) {
                    results.add(
                        CompletedUpload(
                            host = host,
                            url = "File exceeds ${host.maxFileSizeMB} MB limit",
                            success = false
                        )
                    )
                    continue
                }

                _state.update {
                    it.copy(uploadProgress = it.uploadProgress + (host to 0f))
                }

                val result = uploadRepository.upload(
                    source = source,
                    host = host,
                    onProgress = { progress ->
                        _state.update {
                            it.copy(uploadProgress = it.uploadProgress + (host to progress))
                        }
                    }
                )

                result.fold(
                    onSuccess = { uploadResult ->
                        results.add(CompletedUpload(host, uploadResult.url, true, currentState.mimeType))
                    },
                    onFailure = { error ->
                        results.add(CompletedUpload(host, error.message ?: "Failed", false))
                    }
                )

                _state.update {
                    it.copy(uploadProgress = it.uploadProgress + (host to 1f))
                }
            }

            _state.update {
                it.copy(
                    isUploading = false,
                    completedUploads = results,
                    uploadProgress = emptyMap()
                )
            }
        }
    }
}
