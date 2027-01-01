package com.izaya.lybraria.uicontroller.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.DataKategori
import com.izaya.lybraria.uicontroller.viewmodel.KategoriViewModel
import com.izaya.lybraria.uicontroller.viewmodel.PenyediaViewModel

@Composable
fun HalamanKategori(
    viewModel: KategoriViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val feedbackText = feedback?.asString()

    val snackbarHostState = remember { SnackbarHostState() }
    var showCreateDialog by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<DataKategori?>(null) }
    var categoryToDelete by remember { mutableStateOf<DataKategori?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadCategories()
    }

    LaunchedEffect(feedbackText) {
        feedbackText?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.add_category))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimensionResource(R.dimen.padding_medium))
        ) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            SearchBarField(
                value = searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = stringResource(R.string.search_categories_placeholder)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            LybrariaPullToRefreshBox(
                isLoading = uiState is UiState.Loading,
                onRefresh = viewModel::loadCategories,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (val state = uiState) {
                    is UiState.Loading -> LoadingStateView(stringResource(R.string.loading_categories))
                    is UiState.Empty -> EmptyStateView(message = state.pesan.asString())
                    is UiState.Error -> ErrorStateView(state.pesan.asString(), viewModel::loadCategories)
                    is UiState.Content -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                            items(state.data, key = { it.idKategori }) { cat ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = cat.namaKategori,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (!cat.deskripsi.isNullOrBlank()) {
                                                Text(
                                                    text = cat.deskripsi,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = stringResource(R.string.category_book_count, cat.jumlahBuku),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { categoryToEdit = cat }) {
                                            Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.edit))
                                        }
                                        IconButton(onClick = { categoryToDelete = cat }) {
                                            Icon(
                                                Icons.Outlined.Delete,
                                                contentDescription = stringResource(R.string.delete),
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
    }

    if (showCreateDialog || categoryToEdit != null) {
        val editing = categoryToEdit
        var nama by remember(editing) { mutableStateOf(editing?.namaKategori ?: "") }
        var deskripsi by remember(editing) { mutableStateOf(editing?.deskripsi ?: "") }
        var errorRes by remember { mutableStateOf<Int?>(null) }

        val hasChanges = editing == null ||
            InputFilter.normalizeSpaces(nama) != editing.namaKategori ||
            deskripsi.trim() != (editing.deskripsi ?: "")

        LybrariaFormDialog(
            title = stringResource(if (editing == null) R.string.add_category else R.string.edit_category),
            onDismiss = {
                showCreateDialog = false
                categoryToEdit = null
            },
            confirmButton = {
                Button(
                    enabled = !isSubmitting && nama.isNotBlank() && hasChanges,
                    onClick = {
                        val normalizedName = InputFilter.normalizeSpaces(nama)
                        val cleanDesc = deskripsi.trim().ifEmpty { null }
                        if (normalizedName.isEmpty()) {
                            errorRes = R.string.err_category_name_required
                        } else if (editing == null) {
                            viewModel.createCategory(normalizedName, cleanDesc) {
                                showCreateDialog = false
                            }
                        } else {
                            viewModel.updateCategory(editing.idKategori, normalizedName, cleanDesc) {
                                categoryToEdit = null
                            }
                        }
                    }
                ) {
                    Text(stringResource(if (isSubmitting) R.string.saving else R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreateDialog = false
                    categoryToEdit = null
                }) { Text(stringResource(R.string.cancel)) }
            }
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = {
                    nama = InputFilter.categoryNameOnly(it, 100)
                    errorRes = null
                },
                label = { Text(stringResource(R.string.label_category_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            LybrariaNoteTextField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                label = stringResource(R.string.label_description_optional),
                maxLength = 300
            )
            errorRes?.let { resId ->
                Text(stringResource(resId), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }

    categoryToDelete?.let { cat ->
        DialogKonfirmasi(
            title = stringResource(R.string.delete_category_title),
            message = stringResource(R.string.delete_category_msg, cat.namaKategori),
            confirmText = stringResource(R.string.delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteCategory(cat.idKategori)
                categoryToDelete = null
            },
            onDismiss = { categoryToDelete = null }
        )
    }
}
