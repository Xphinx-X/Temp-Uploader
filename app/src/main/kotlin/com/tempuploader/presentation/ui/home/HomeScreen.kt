package com.tempuploader.presentation.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tempuploader.domain.model.Host
import com.tempuploader.util.FileUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onShowBroadcast: (String) -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { viewModel.onFilePicked(it) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(
                top = 88.dp,
                bottom = 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }
            item {
                FilePickCard(
                    fileName = state.fileName,
                    fileSize = state.fileSize,
                    onPickFile = { filePickerLauncher.launch(arrayOf("*/*")) }
                )
            }

            item {
                HostSelectionSection(
                    selectedHosts = state.selectedHosts,
                    isUploading = state.isUploading,
                    onToggleHost = { viewModel.onEvent(HomeEvent.ToggleHost(it)) },
                    onSelectAll = { viewModel.onEvent(HomeEvent.SelectAllHosts) },
                    onDeselectAll = { viewModel.onEvent(HomeEvent.DeselectAllHosts) }
                )
            }

            item {
                UploadButton(
                    isUploading = state.isUploading,
                    selectedCount = state.selectedHosts.size,
                    hasFile = state.fileName.isNotEmpty(),
                    progress = overallProgress(state),
                    onClick = { viewModel.onEvent(HomeEvent.Upload) }
                )
            }

            if (state.completedUploads.isNotEmpty()) {
                item {
                    ResultsSection(
                        uploads = state.completedUploads,
                        onCopyUrl = { url ->
                            clipboardManager.setText(AnnotatedString(url))
                            onShowBroadcast("Copied")
                        },
                        onCopyAll = { urls ->
                            clipboardManager.setText(AnnotatedString(urls.joinToString("\n")))
                            onShowBroadcast("Copied All")
                        }
                    )
                }
            }

            state.error?.let { error ->
                item {
                    Card {
                        Text(
                            text = error,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun FilePickCard(
    fileName: String,
    fileSize: Long,
    onPickFile: () -> Unit
) {
    val hasFile = fileName.isNotEmpty()

    ElevatedCard(
        onClick = onPickFile,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        AnimatedContent(
            targetState = hasFile,
            label = "file_content"
        ) { fileSelected ->
            if (fileSelected) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = getFileIcon(fileName),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = fileName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = FileUtils.formatFileSize(fileSize),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                        )
                    }
                    FilledTonalButton(onClick = onPickFile) {
                        Text("Change")
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudUpload,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Tap to select a file",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Any file type supported",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HostSelectionSection(
    selectedHosts: Set<Host>,
    isUploading: Boolean,
    onToggleHost: (Host) -> Unit,
    onSelectAll: () -> Unit,
    onDeselectAll: () -> Unit
) {
    var showDetailsFor by remember { mutableStateOf<Host?>(null) }
    val sheetState = rememberModalBottomSheetState()

    showDetailsFor?.let { host ->
        ModalBottomSheet(
            onDismissRequest = { showDetailsFor = null },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            HostDetailsContent(host = host)
        }
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Select Hosts",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "${selectedHosts.size} selected",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val allSelected = selectedHosts.size == Host.entries.size
                FilterChip(
                    selected = allSelected,
                    onClick = {
                        if (allSelected) onDeselectAll()
                        else onSelectAll()
                    },
                    enabled = !isUploading,
                    label = {
                        Text(
                            text = if (allSelected) "Deselect All" else "Select All",
                            maxLines = 1
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.SelectAll,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
            items(Host.entries.size) { index ->
                val host = Host.entries[index]
                val isSelected = host in selectedHosts

                FilterChip(
                    selected = isSelected,
                    onClick = { onToggleHost(host) },
                    enabled = !isUploading,
                    label = {
                        Text(
                            text = host.displayName,
                            maxLines = 1
                        )
                    },
                    trailingIcon = {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(18.dp)
                                    .animateContentSize()
                            )
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                        selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }
    }
}

@Composable
private fun HostDetailsContent(host: Host) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CloudUpload,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = host.displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = host.baseUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        DetailRow(label = "Description", value = host.description)
        Spacer(modifier = Modifier.height(12.dp))
        DetailRow(
            label = "Max File Size",
            value = if (host.maxFileSizeMB == Int.MAX_VALUE) "Unlimited" else "${host.maxFileSizeMB} MB"
        )
        Spacer(modifier = Modifier.height(12.dp))
        DetailRow(label = "File Expiry", value = host.fileExpiry)
        Spacer(modifier = Modifier.height(12.dp))
        DetailRow(label = "Downloads", value = host.downloadLimit)
        Spacer(modifier = Modifier.height(12.dp))
        DetailRow(label = "Authentication", value = if (host.requiresAuth) "Required" else "Not required (anonymous)")
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Uploads run one host at a time, so each finished host counts as 1 and the
 * running one contributes its own fraction. That keeps the reported progress
 * moving through the whole job instead of restarting per host.
 */
private fun overallProgress(state: HomeUiState): Float {
    if (state.selectedHosts.isEmpty()) return 0f
    val done = state.uploadProgress.values.sum()
    return (done / state.selectedHosts.size).coerceIn(0f, 1f)
}

@Composable
private fun UploadButton(
    isUploading: Boolean,
    selectedCount: Int,
    hasFile: Boolean,
    progress: Float,
    onClick: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(),
        label = "progress"
    )

    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        enabled = hasFile && selectedCount > 0 && !isUploading
    ) {
        AnimatedContent(
            targetState = isUploading,
            label = "button_content"
        ) { uploading ->
            if (uploading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        progress = { animatedProgress }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Uploading... ${(animatedProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Text(
                    text = if (selectedCount > 0) "Upload to $selectedCount host(s)"
                    else "Select a file and hosts",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ResultsSection(
    uploads: List<CompletedUpload>,
    onCopyUrl: (String) -> Unit,
    onCopyAll: (List<String>) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Results",
                style = MaterialTheme.typography.titleMedium
            )
            val successfulUrls = uploads.filter { it.success }.map { it.url }
            if (successfulUrls.size > 1) {
                AnimatedCopyButton(
                    label = "Copy All",
                    onClick = { onCopyAll(successfulUrls) }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        uploads.forEach { upload ->
            ResultCard(
                upload = upload,
                onCopyUrl = { onCopyUrl(upload.url) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ResultCard(
    upload: CompletedUpload,
    onCopyUrl: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (upload.success) Icons.Default.CheckCircle else Icons.Default.Error,
                contentDescription = null,
                tint = if (upload.success) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = upload.host.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = upload.url,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (upload.success) {
                AnimatedCopyIconButton(onClick = onCopyUrl)
            }
        }
    }
}

@Composable
private fun AnimatedCopyButton(
    label: String,
    onClick: () -> Unit
) {
    var copied by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (copied) 0.85f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "copyBtnScale"
    )

    LaunchedEffect(copied) {
        if (copied) {
            delay(1000)
            copied = false
        }
    }

    TextButton(
        onClick = {
            if (!copied) {
                onClick()
                copied = true
            }
        },
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        AnimatedContent(
            targetState = copied,
            transitionSpec = {
                scaleIn(initialScale = 0.5f) + fadeIn() togetherWith scaleOut(targetScale = 0.5f) + fadeOut()
            },
            label = "copyBtnContent"
        ) { isCopied ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isCopied) Icons.Default.CheckCircle else Icons.Default.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isCopied) "Copied!" else label)
            }
        }
    }
}

@Composable
private fun AnimatedCopyIconButton(onClick: () -> Unit) {
    var copied by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (copied) 0.7f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "copyIconScale"
    )

    LaunchedEffect(copied) {
        if (copied) {
            delay(1000)
            copied = false
        }
    }

    IconButton(
        onClick = {
            if (!copied) {
                onClick()
                copied = true
            }
        },
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        AnimatedContent(
            targetState = copied,
            transitionSpec = {
                scaleIn(initialScale = 0.5f) + fadeIn() togetherWith scaleOut(targetScale = 0.5f) + fadeOut()
            },
            label = "copyIconContent"
        ) { isCopied ->
            Icon(
                imageVector = if (isCopied) Icons.Default.CheckCircle else Icons.Default.ContentCopy,
                contentDescription = if (isCopied) "Copied!" else "Copy URL",
                modifier = Modifier.size(20.dp),
                tint = if (isCopied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun getFileIcon(fileName: String): ImageVector {
    val lowerName = fileName.lowercase()
    return when {
        lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png") ||
                lowerName.endsWith(".gif") || lowerName.endsWith(".webp") -> Icons.Default.Image
        lowerName.endsWith(".mp4") || lowerName.endsWith(".mkv") || lowerName.endsWith(".avi") ||
                lowerName.endsWith(".mov") -> Icons.Default.OndemandVideo
        lowerName.endsWith(".mp3") || lowerName.endsWith(".wav") || lowerName.endsWith(".ogg") ||
                lowerName.endsWith(".flac") -> Icons.Default.MusicNote
        lowerName.endsWith(".pdf") || lowerName.endsWith(".txt") || lowerName.endsWith(".doc") ||
                lowerName.endsWith(".docx") -> Icons.Default.Description
        else -> Icons.Default.CloudUpload
    }
}

@Composable
private fun MorphChangeButton(onClick: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }

    val animatedWidth by animateDpAsState(
        targetValue = if (isPressed) 100.dp else 80.dp,
        animationSpec = tween(200),
        label = "widthAnim"
    )

    val animatedCornerRadius by animateDpAsState(
        targetValue = if (isPressed) 12.dp else 100.dp,
        animationSpec = tween(200),
        label = "cornerRadiusAnim"
    )

    val containerColor by animateColorAsState(
        targetValue = if (isPressed) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surface,
        animationSpec = tween(200),
        label = "containerColorAnim"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isPressed) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onPrimary,
        animationSpec = tween(200),
        label = "contentColorAnim"
    )

    Box(
        modifier = Modifier
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    down.consume()
                    waitForUpOrCancellation()
                    isPressed = false
                    onClick()
                }
            }
            .width(animatedWidth)
            .height(36.dp)
            .background(containerColor, RoundedCornerShape(animatedCornerRadius))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Change",
            color = contentColor,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
