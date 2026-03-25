package ru.haraev.localllmchat.presentation.models

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.haraev.localllmchat.R
import ru.haraev.localllmchat.domain.model.DownloadState
import ru.haraev.localllmchat.domain.model.ModelWithStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelsScreen(
    viewModel: ModelsViewModel,
    onNavigateToChat: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.sideEffect.collect { effect ->
            when (effect) {
                is ModelsSideEffect.NavigateToChat -> onNavigateToChat(effect.modelId)
                is ModelsSideEffect.OpenUrl -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(effect.url))
                    context.startActivity(intent)
                }
                is ModelsSideEffect.ShowError -> { /* Toast or Snackbar */ }
            }
        }
    }

    if (state.showTokenDialog) {
        HfTokenDialog(
            onDismiss = { viewModel.onEvent(ModelsEvent.DismissTokenDialog) },
            onSave = { viewModel.onEvent(ModelsEvent.SaveToken(it)) }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.models_screen_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(onClick = { viewModel.onEvent(ModelsEvent.ShowTokenDialog) }) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = stringResource(R.string.hf_token_button),
                            tint = if (state.hasHfToken) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.models, key = { it.model.id }) { modelWithStatus ->
                    ModelCard(
                        modelWithStatus = modelWithStatus,
                        onDownload = { viewModel.onEvent(ModelsEvent.DownloadModel(it)) },
                        onCancel = { viewModel.onEvent(ModelsEvent.CancelDownload(it)) },
                        onSelect = { viewModel.onEvent(ModelsEvent.SelectModel(it)) },
                        onOpenUrl = { viewModel.onEvent(ModelsEvent.OpenHuggingFaceUrl(it)) },
                        onDelete = { viewModel.onEvent(ModelsEvent.DeleteModel(it)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModelCard(
    modelWithStatus: ModelWithStatus,
    onDownload: (String) -> Unit,
    onCancel: (String) -> Unit,
    onSelect: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val model = modelWithStatus.model
    val downloadState = modelWithStatus.downloadState
    val isDownloaded = downloadState is DownloadState.Downloaded

    Card(
        onClick = {
            if (isDownloaded) onSelect(model.id)
        },
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (modelWithStatus.isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else if (isDownloaded) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = model.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatFileSize(model.fileSizeBytes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row {
                    IconButton(onClick = { onOpenUrl(model.huggingFaceUrl) }) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = stringResource(R.string.open_huggingface),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    when (downloadState) {
                        is DownloadState.NotDownloaded -> {
                            IconButton(onClick = { onDownload(model.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = stringResource(R.string.download_model)
                                )
                            }
                        }
                        is DownloadState.Downloading -> {
                            IconButton(onClick = { onCancel(model.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.cancel_download)
                                )
                            }
                        }
                        is DownloadState.Downloaded -> {
                            if (modelWithStatus.isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = stringResource(R.string.model_selected),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .size(24.dp)
                                )
                            } else {
                                IconButton(onClick = { onDelete(model.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.delete_model),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        is DownloadState.Error -> {
                            IconButton(onClick = { onDownload(model.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = stringResource(R.string.retry_download)
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = downloadState is DownloadState.Downloading) {
                val downloading = downloadState as? DownloadState.Downloading
                if (downloading != null) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        val animatedProgress by animateFloatAsState(
                            targetValue = downloading.progress,
                            label = "download_progress"
                        )
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${(downloading.progress * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "${formatFileSize(downloading.downloadedBytes)} / ${formatFileSize(downloading.totalBytes)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = downloadState is DownloadState.Error) {
                val error = downloadState as? DownloadState.Error
                if (error != null) {
                    Text(
                        text = error.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HfTokenDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var tokenText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.hf_token_dialog_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.hf_token_dialog_message),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = tokenText,
                    onValueChange = { tokenText = it },
                    label = { Text(stringResource(R.string.hf_token_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(tokenText) },
                enabled = tokenText.isNotBlank()
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

private fun formatFileSize(bytes: Long): String {
    return when {
        bytes >= 1024L * 1024 * 1024 -> String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024))
        bytes >= 1024L * 1024 -> String.format("%.0f MB", bytes / (1024.0 * 1024))
        bytes >= 1024L -> String.format("%.0f KB", bytes / 1024.0)
        else -> "$bytes B"
    }
}
