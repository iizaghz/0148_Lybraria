package com.izaya.lybraria.uicontroller.view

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.izaya.lybraria.R
import kotlinx.coroutines.launch

data class ItemDendaUi(
    val idDenda: Int,
    val idPeminjaman: Int,
    val kodePeminjaman: String,
    val anggotaNim: String? = null,
    val anggotaNama: String,
    val bukuJudul: String,
    val hariTerlambat: Int,
    val tarifPerHari: Double,
    val totalDenda: Double,
    val statusDenda: String,
    val tanggalBayar: String? = null,
    val keterangan: String? = null
)

fun sampleDendaUi(): List<ItemDendaUi> = listOf(
    ItemDendaUi(
        idDenda = 1,
        idPeminjaman = 3,
        kodePeminjaman = "PJM-202612-003",
        anggotaNim = "2300018148",
        anggotaNama = "Sukma Hawa Iza Ghazali",
        bukuJudul = "Arsitektur Jaringan & Keamanan",
        hariTerlambat = 3,
        tarifPerHari = 1000.0,
        totalDenda = 3000.0,
        statusDenda = "BELUM_LUNAS",
        keterangan = "Keterlambatan pengembalian 3 hari"
    ),
    ItemDendaUi(
        idDenda = 2,
        idPeminjaman = 5,
        kodePeminjaman = "PJM-202611-004",
        anggotaNim = "2300018152",
        anggotaNama = "Nadia Kusuma",
        bukuJudul = "Sistem Basis Data PostgreSQL",
        hariTerlambat = 2,
        tarifPerHari = 1000.0,
        totalDenda = 2000.0,
        statusDenda = "LUNAS",
        tanggalBayar = "2026-11-28",
        keterangan = "Dibayar tunai di perpustakaan"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDenda(isAdmin: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val dash = stringResource(R.string.dash)

    val fines = remember {
        mutableStateListOf<ItemDendaUi>().apply {
            val base = sampleDendaUi()
            addAll(if (isAdmin) base else base.filter { it.anggotaNim == "2300018148" })
        }
    }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var showExportMenu by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var fineToEdit by remember { mutableStateOf<ItemDendaUi?>(null) }
    var fineToPay by remember { mutableStateOf<ItemDendaUi?>(null) }
    var fineToDelete by remember { mutableStateOf<ItemDendaUi?>(null) }

    val filteredFines = remember(fines.toList(), searchQuery, statusFilter) {
        val q = searchQuery.trim()
        fines.filter { fine ->
            val matchStatus = statusFilter == null || fine.statusDenda == statusFilter
            val matchQuery = q.isEmpty() ||
                fine.kodePeminjaman.contains(q, ignoreCase = true) ||
                fine.bukuJudul.contains(q, ignoreCase = true) ||
                fine.anggotaNama.contains(q, ignoreCase = true) ||
                (fine.anggotaNim?.contains(q, ignoreCase = true) == true)
            matchStatus && matchQuery
        }
    }

    Scaffold(
        topBar = {
            LybrariaTopAppBar(
                title = stringResource(if (isAdmin) R.string.title_fines_admin else R.string.title_fines_member),
                actions = {
                    Box {
                        IconButton(onClick = { showExportMenu = true }) {
                            Icon(Icons.Outlined.Download, contentDescription = stringResource(R.string.export_archive_desc))
                        }
                        DropdownMenu(expanded = showExportMenu, onDismissRequest = { showExportMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.export_txt)) },
                                onClick = {
                                    showExportMenu = false
                                    scope.launch {
                                        val msg = if (filteredFines.isEmpty()) {
                                            context.getString(R.string.err_no_fines_to_export)
                                        } else {
                                            context.getString(R.string.msg_fines_report_saved, "laporan_denda.txt")
                                        }
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.export_json)) },
                                onClick = {
                                    showExportMenu = false
                                    scope.launch {
                                        val msg = if (filteredFines.isEmpty()) {
                                            context.getString(R.string.err_no_fines_to_export)
                                        } else {
                                            context.getString(R.string.msg_fines_report_saved, "laporan_denda.json")
                                        }
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                ExtendedFloatingActionButton(
                    onClick = { showCreateDialog = true },
                    icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.btn_corrective_fine)) }
                )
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
            if (!isAdmin) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.fine_cash_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            SearchBarField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = stringResource(if (isAdmin) R.string.search_fines_admin else R.string.search_fines_member)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                item {
                    FilterChip(
                        selected = statusFilter == null,
                        onClick = { statusFilter = null },
                        label = { Text(stringResource(R.string.all)) }
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == "BELUM_LUNAS",
                        onClick = { statusFilter = "BELUM_LUNAS" },
                        label = { Text(stringResource(R.string.status_belum_lunas)) }
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == "LUNAS",
                        onClick = { statusFilter = "LUNAS" },
                        label = { Text(stringResource(R.string.status_lunas)) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            if (filteredFines.isEmpty()) {
                EmptyStateView(
                    message = stringResource(R.string.empty_fines),
                    actionLabel = stringResource(R.string.clear),
                    onAction = {
                        searchQuery = ""
                        statusFilter = null
                    }
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(filteredFines, key = { it.idDenda }) { fine ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = fine.kodePeminjaman,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StatusBadge(fine.statusDenda)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = fine.bukuJudul,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isAdmin) {
                                    Text(
                                        text = stringResource(R.string.fine_member_line, fine.anggotaNama, fine.anggotaNim ?: dash),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.fine_calc_line, fine.hariTerlambat, formatRupiah(fine.tarifPerHari)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = stringResource(R.string.fine_total_line, formatRupiah(fine.totalDenda)),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (fine.statusDenda == "BELUM_LUNAS") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                                if (!fine.tanggalBayar.isNullOrBlank()) {
                                    Text(
                                        text = stringResource(R.string.fine_paid_date_line, fine.tanggalBayar),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (!fine.keterangan.isNullOrBlank()) {
                                    Text(
                                        text = stringResource(R.string.fine_remarks_line, fine.keterangan),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (isAdmin && fine.statusDenda == "BELUM_LUNAS") {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = { fineToPay = fine },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(stringResource(R.string.btn_mark_paid))
                                        }
                                        IconButton(onClick = { fineToEdit = fine }) {
                                            Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.edit))
                                        }
                                        IconButton(onClick = { fineToDelete = fine }) {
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

    if (showCreateDialog) {
        var idPinjamStr by remember { mutableStateOf("") }
        var hariStr by remember { mutableStateOf("1") }
        var tarifStr by remember { mutableStateOf("1000") }
        var keterangan by remember { mutableStateOf("") }
        var errorRes by remember { mutableStateOf<Int?>(null) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(stringResource(R.string.dialog_create_fine), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    OutlinedTextField(
                        value = idPinjamStr,
                        onValueChange = { idPinjamStr = it.filter { c -> c.isDigit() }; errorRes = null },
                        label = { Text(stringResource(R.string.label_loan_id)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = hariStr,
                        onValueChange = { hariStr = it.filter { c -> c.isDigit() }; errorRes = null },
                        label = { Text(stringResource(R.string.label_days_late)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tarifStr,
                        onValueChange = { tarifStr = it.filter { c -> c.isDigit() }; errorRes = null },
                        label = { Text(stringResource(R.string.label_rate_per_day)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = keterangan,
                        onValueChange = { keterangan = it },
                        label = { Text(stringResource(R.string.label_remarks_optional)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    errorRes?.let { resId ->
                        Text(stringResource(resId), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val idPinjam = idPinjamStr.toIntOrNull()
                        val hari = hariStr.toIntOrNull()
                        val tarif = tarifStr.toDoubleOrNull()
                        when {
                            idPinjam == null || idPinjam <= 0 -> errorRes = R.string.err_loan_id_invalid
                            hari == null || hari < 0 -> errorRes = R.string.err_days_late_invalid
                            tarif == null || tarif < 0 -> errorRes = R.string.err_rate_invalid
                            else -> {
                                val nextId = (fines.maxOfOrNull { it.idDenda } ?: 0) + 1
                                fines.add(
                                    0,
                                    ItemDendaUi(
                                        idDenda = nextId,
                                        idPeminjaman = idPinjam,
                                        kodePeminjaman = "PJM-202612-00$idPinjam",
                                        anggotaNim = "2300018148",
                                        anggotaNama = "Sukma Hawa Iza Ghazali",
                                        bukuJudul = "Kotlin & Jetpack Compose Modern",
                                        hariTerlambat = hari,
                                        tarifPerHari = tarif,
                                        totalDenda = hari * tarif,
                                        statusDenda = "BELUM_LUNAS",
                                        keterangan = keterangan.trim().ifEmpty { null }
                                    )
                                )
                                showCreateDialog = false
                                scope.launch {
                                    snackbarHostState.showSnackbar(context.getString(R.string.msg_fine_created))
                                }
                            }
                        }
                    }
                ) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    fineToEdit?.let { fine ->
        var hariStr by remember { mutableStateOf(fine.hariTerlambat.toString()) }
        var tarifStr by remember { mutableStateOf(fine.tarifPerHari.toInt().toString()) }
        var keterangan by remember { mutableStateOf(fine.keterangan ?: "") }
        var errorRes by remember { mutableStateOf<Int?>(null) }

        AlertDialog(
            onDismissRequest = { fineToEdit = null },
            title = { Text(stringResource(R.string.dialog_edit_fine), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    OutlinedTextField(
                        value = hariStr,
                        onValueChange = { hariStr = it.filter { c -> c.isDigit() }; errorRes = null },
                        label = { Text(stringResource(R.string.label_days_late)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tarifStr,
                        onValueChange = { tarifStr = it.filter { c -> c.isDigit() }; errorRes = null },
                        label = { Text(stringResource(R.string.label_rate_per_day)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = keterangan,
                        onValueChange = { keterangan = it },
                        label = { Text(stringResource(R.string.label_remarks)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    errorRes?.let { resId ->
                        Text(stringResource(resId), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hari = hariStr.toIntOrNull()
                        val tarif = tarifStr.toDoubleOrNull()
                        if (hari == null || hari < 0 || tarif == null || tarif < 0) {
                            errorRes = R.string.err_fine_non_negative
                        } else {
                            val idx = fines.indexOfFirst { it.idDenda == fine.idDenda }
                            if (idx >= 0) {
                                fines[idx] = fine.copy(
                                    hariTerlambat = hari,
                                    tarifPerHari = tarif,
                                    totalDenda = hari * tarif,
                                    keterangan = keterangan.trim().ifEmpty { null }
                                )
                            }
                            fineToEdit = null
                            scope.launch {
                                snackbarHostState.showSnackbar(context.getString(R.string.msg_fine_updated))
                            }
                        }
                    }
                ) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { fineToEdit = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    fineToPay?.let { fine ->
        val paidNote = stringResource(R.string.note_paid_cash)
        DialogKonfirmasi(
            title = stringResource(R.string.pay_fine_title),
            message = stringResource(R.string.pay_fine_msg, fine.kodePeminjaman, formatRupiah(fine.totalDenda)),
            confirmText = stringResource(R.string.btn_mark_paid),
            onConfirm = {
                val idx = fines.indexOfFirst { it.idDenda == fine.idDenda }
                if (idx >= 0) {
                    fines[idx] = fine.copy(
                        statusDenda = "LUNAS",
                        tanggalBayar = "2026-12-16",
                        keterangan = paidNote
                    )
                }
                fineToPay = null
                scope.launch {
                    snackbarHostState.showSnackbar(context.getString(R.string.msg_fine_paid))
                }
            },
            onDismiss = { fineToPay = null }
        )
    }

    fineToDelete?.let { fine ->
        DialogKonfirmasi(
            title = stringResource(R.string.delete_fine_title),
            message = stringResource(R.string.delete_fine_msg, fine.kodePeminjaman, formatRupiah(fine.totalDenda)),
            confirmText = stringResource(R.string.delete),
            isDestructive = true,
            onConfirm = {
                fines.removeAll { it.idDenda == fine.idDenda }
                fineToDelete = null
                scope.launch {
                    snackbarHostState.showSnackbar(context.getString(R.string.msg_fine_deleted))
                }
            },
            onDismiss = { fineToDelete = null }
        )
    }
}
