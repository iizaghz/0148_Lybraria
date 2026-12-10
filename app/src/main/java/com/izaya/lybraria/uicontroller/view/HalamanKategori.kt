package com.izaya.lybraria.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.izaya.lybraria.R
import kotlinx.coroutines.launch

data class ItemKategoriUi(
    val idKategori: Int,
    val namaKategori: String,
    val deskripsi: String? = null,
    val jumlahBuku: Int = 0
)

fun sampleKategoriUi(): List<ItemKategoriUi> = listOf(
    ItemKategoriUi(1, "Pemrograman", "Buku algoritma, struktur data, dan pengembangan perangkat lunak", 2),
    ItemKategoriUi(2, "Basis Data", "Perancangan basis data relasional, SQL, dan administrasi DBMS", 1),
    ItemKategoriUi(3, "Jaringan Komputer", "Arsitektur jaringan, protokol TCP/IP, dan keamanan jaringan", 1),
    ItemKategoriUi(4, "Kecerdasan Buatan", "Machine learning, deep learning, dan sistem cerdas", 0)
)

@Composable
fun HalamanKategori() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val categories = remember { mutableStateListOf<ItemKategoriUi>().apply { addAll(sampleKategoriUi()) } }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<ItemKategoriUi?>(null) }
    var categoryToDelete by remember { mutableStateOf<ItemKategoriUi?>(null) }

    val filteredCategories = remember(categories.toList(), searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            categories.toList()
        } else {
            categories.filter {
                it.namaKategori.contains(q, ignoreCase = true) ||
                    (it.deskripsi?.contains(q, ignoreCase = true) == true)
            }
        }
    }

    Scaffold(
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
                onValueChange = { searchQuery = it },
                placeholder = stringResource(R.string.search_categories_placeholder)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            if (filteredCategories.isEmpty()) {
                EmptyStateView(
                    message = stringResource(R.string.empty_categories),
                    actionLabel = stringResource(R.string.clear),
                    onAction = { searchQuery = "" }
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(filteredCategories, key = { it.idKategori }) { cat ->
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

    if (showCreateDialog || categoryToEdit != null) {
        val editing = categoryToEdit
        var nama by remember(editing) { mutableStateOf(editing?.namaKategori ?: "") }
        var deskripsi by remember(editing) { mutableStateOf(editing?.deskripsi ?: "") }
        var errorRes by remember { mutableStateOf<Int?>(null) }

        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                categoryToEdit = null
            },
            title = {
                Text(
                    stringResource(if (editing == null) R.string.add_category else R.string.edit_category),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = {
                            nama = it
                            errorRes = null
                        },
                        label = { Text(stringResource(R.string.label_category_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = { Text(stringResource(R.string.label_description_optional)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    errorRes?.let { resId ->
                        Text(
                            text = stringResource(resId),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmedName = nama.trim()
                        val trimmedDesc = deskripsi.trim().ifEmpty { null }
                        if (trimmedName.isEmpty()) {
                            errorRes = R.string.err_category_name_required
                        } else if (editing == null) {
                            val nextId = (categories.maxOfOrNull { it.idKategori } ?: 0) + 1
                            categories.add(ItemKategoriUi(nextId, trimmedName, trimmedDesc, 0))
                            showCreateDialog = false
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.msg_category_created, trimmedName)
                                )
                            }
                        } else {
                            val idx = categories.indexOfFirst { it.idKategori == editing.idKategori }
                            if (idx >= 0) {
                                categories[idx] = editing.copy(
                                    namaKategori = trimmedName,
                                    deskripsi = trimmedDesc
                                )
                            }
                            categoryToEdit = null
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.msg_category_updated, trimmedName)
                                )
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreateDialog = false
                    categoryToEdit = null
                }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    categoryToDelete?.let { cat ->
        DialogKonfirmasi(
            title = stringResource(R.string.delete_category_title),
            message = stringResource(R.string.delete_category_msg, cat.namaKategori),
            confirmText = stringResource(R.string.delete),
            isDestructive = true,
            onConfirm = {
                categories.removeAll { it.idKategori == cat.idKategori }
                categoryToDelete = null
                scope.launch {
                    snackbarHostState.showSnackbar(context.getString(R.string.msg_category_deleted))
                }
            },
            onDismiss = { categoryToDelete = null }
        )
    }
}
