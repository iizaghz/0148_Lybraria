package com.izaya.lybraria.uicontroller.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.izaya.lybraria.R
import com.izaya.lybraria.repositori.BerkasArsipLokal
import com.izaya.lybraria.uicontroller.viewmodel.ArsipViewModel
import com.izaya.lybraria.uicontroller.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanArsipLokal(
    viewModel: ArsipViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val filesState by viewModel.filesState.collectAsStateWithLifecycle()
    val openedFile by viewModel.openedFile.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val feedbackText = feedback?.asString()

    val snackbarHostState = remember { SnackbarHostState() }
    var fileToDelete by remember { mutableStateOf<BerkasArsipLokal?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadArchives()
    }

    LaunchedEffect(feedbackText) {
        feedbackText?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.title_archives), fontWeight = FontWeight.Bold)
                        Text(
                            stringResource(R.string.subtitle_archives_offline),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::loadArchives) {
                        Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimensionResource(R.dimen.padding_medium))
        ) {
            when (val state = filesState) {
                is UiState.Loading -> LoadingStateView(stringResource(R.string.loading_archives))
                is UiState.Empty -> EmptyStateView(
                    message = state.pesan.asString(),
                    actionLabel = stringResource(R.string.refresh),
                    onAction = viewModel::loadArchives
                )
                is UiState.Error -> ErrorStateView(state.pesan.asString(), viewModel::loadArchives)
                is UiState.Content -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                    ) {
                        items(state.data, key = { it.nama }) { file ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.openArchive(file.nama) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (file.format == "JSON") Icons.Outlined.Code else Icons.Outlined.Description,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = file.nama,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.archive_file_meta,
                                                file.format,
                                                formatFileSize(file.ukuranByte),
                                                formatDateTime(file.waktuDiubahMillis)
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { fileToDelete = file }) {
                                        Icon(
                                            Icons.Outlined.Delete,
                                            contentDescription = stringResource(R.string.delete_archive_desc),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    openedFile?.let { (fileName, content) ->
        AlertDialog(
            onDismissRequest = viewModel::closeReader,
            title = { Text(fileName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = content,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(onClick = viewModel::closeReader) {
                    Text(stringResource(R.string.close))
                }
            }
        )
    }

    fileToDelete?.let { file ->
        DialogKonfirmasi(
            title = stringResource(R.string.delete_archive_title),
            message = stringResource(R.string.delete_archive_msg, file.nama),
            confirmText = stringResource(R.string.delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteArchive(file.nama)
                fileToDelete = null
            },
            onDismiss = { fileToDelete = null }
        )
    }
}
