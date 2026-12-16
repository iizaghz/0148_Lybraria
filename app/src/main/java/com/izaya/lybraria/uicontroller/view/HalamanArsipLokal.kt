package com.izaya.lybraria.uicontroller.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.izaya.lybraria.R
import kotlinx.coroutines.launch

data class ItemArsipUi(
    val nama: String,
    val format: String,
    val ukuranByte: Long,
    val waktuDiubahMillis: Long,
    val isiPreview: String
)

private fun sampleArsipUi(): List<ItemArsipUi> {
    val now = System.currentTimeMillis()
    return listOf(
        ItemArsipUi(
            nama = "bukti_PJM-202612-001.txt",
            format = "TXT",
            ukuranByte = 412L,
            waktuDiubahMillis = now - 3_600_000L,
            isiPreview = "==========================================\n" +
                "         BUKTI TRANSAKSI LYBRARIA         \n" +
                "==========================================\n" +
                "Kode Peminjaman : PJM-202612-001\n" +
                "Status          : DIAJUKAN\n" +
                "Anggota         : Sukma Hawa Iza Ghazali (2300018148)\n" +
                "Judul Buku      : Kotlin & Jetpack Compose Modern\n" +
                "Kode Buku       : BK-001\n" +
                "Jumlah          : 1 eksemplar\n" +
                "=========================================="
        ),
        ItemArsipUi(
            nama = "laporan_dasbor_202612.json",
            format = "JSON",
            ukuranByte = 286L,
            waktuDiubahMillis = now - 86_400_000L,
            isiPreview = "{\n" +
                "  \"totalBukuAktif\": 3,\n" +
                "  \"totalEksemplarTersedia\": 14,\n" +
                "  \"totalKategori\": 4,\n" +
                "  \"totalAnggotaAktif\": 12,\n" +
                "  \"peminjamanDipinjam\": 5,\n" +
                "  \"dendaBelumLunasNominal\": 3000\n" +
                "}"
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanArsipLokal() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val archives = remember { mutableStateListOf<ItemArsipUi>().apply { addAll(sampleArsipUi()) } }
    var openedFile by remember { mutableStateOf<ItemArsipUi?>(null) }
    var fileToDelete by remember { mutableStateOf<ItemArsipUi?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.title_archives), fontWeight = FontWeight.Bold)
                        Text(
                            text = stringResource(R.string.subtitle_archives_offline),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
            if (archives.isEmpty()) {
                EmptyStateView(message = stringResource(R.string.empty_archives))
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                ) {
                    items(archives, key = { it.nama }) { file ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { openedFile = file },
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

    openedFile?.let { file ->
        AlertDialog(
            onDismissRequest = { openedFile = null },
            title = { Text(file.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = file.isiPreview,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(onClick = { openedFile = null }) {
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
                archives.removeAll { it.nama == file.nama }
                fileToDelete = null
                scope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.msg_archive_deleted, file.nama)
                    )
                }
            },
            onDismiss = { fileToDelete = null }
        )
    }
}
