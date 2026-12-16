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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.izaya.lybraria.R
import kotlinx.coroutines.launch

data class ItemPeminjamanUi(
    val idPeminjaman: Int,
    val kodePeminjaman: String,
    val idAnggota: Int,
    val anggotaNim: String? = null,
    val anggotaNama: String,
    val idBuku: Int,
    val bukuKode: String,
    val bukuJudul: String,
    val jumlah: Int = 1,
    val tanggalPengajuan: String,
    val tanggalPinjam: String? = null,
    val tanggalJatuhTempo: String? = null,
    val tanggalKembali: String? = null,
    val statusPeminjaman: String,
    val catatan: String? = null,
    val hariTerlambat: Int? = null,
    val totalDenda: Double? = null,
    val statusDenda: String? = null
)

fun samplePeminjamanUi(): List<ItemPeminjamanUi> = listOf(
    ItemPeminjamanUi(
        idPeminjaman = 1,
        kodePeminjaman = "PJM-202612-001",
        idAnggota = 2,
        anggotaNim = "2300018148",
        anggotaNama = "Sukma Hawa Iza Ghazali",
        idBuku = 1,
        bukuKode = "BK-001",
        bukuJudul = "Kotlin & Jetpack Compose Modern",
        jumlah = 1,
        tanggalPengajuan = "2026-12-14",
        statusPeminjaman = "DIAJUKAN",
        catatan = "Untuk referensi tugas akhir PAM"
    ),
    ItemPeminjamanUi(
        idPeminjaman = 2,
        kodePeminjaman = "PJM-202612-002",
        idAnggota = 3,
        anggotaNim = "2300018152",
        anggotaNama = "Nadia Kusuma",
        idBuku = 2,
        bukuKode = "BK-002",
        bukuJudul = "Sistem Basis Data PostgreSQL",
        jumlah = 1,
        tanggalPengajuan = "2026-12-10",
        tanggalPinjam = "2026-12-10",
        tanggalJatuhTempo = "2026-12-17",
        statusPeminjaman = "DIPINJAM"
    ),
    ItemPeminjamanUi(
        idPeminjaman = 3,
        kodePeminjaman = "PJM-202612-003",
        idAnggota = 2,
        anggotaNim = "2300018148",
        anggotaNama = "Sukma Hawa Iza Ghazali",
        idBuku = 3,
        bukuKode = "BK-003",
        bukuJudul = "Arsitektur Jaringan & Keamanan",
        jumlah = 1,
        tanggalPengajuan = "2026-12-01",
        tanggalPinjam = "2026-12-01",
        tanggalJatuhTempo = "2026-12-08",
        statusPeminjaman = "TERLAMBAT",
        hariTerlambat = 3,
        totalDenda = 3000.0,
        statusDenda = "BELUM_LUNAS"
    ),
    ItemPeminjamanUi(
        idPeminjaman = 4,
        kodePeminjaman = "PJM-202611-009",
        idAnggota = 2,
        anggotaNim = "2300018148",
        anggotaNama = "Sukma Hawa Iza Ghazali",
        idBuku = 1,
        bukuKode = "BK-001",
        bukuJudul = "Kotlin & Jetpack Compose Modern",
        jumlah = 1,
        tanggalPengajuan = "2026-11-20",
        tanggalPinjam = "2026-11-20",
        tanggalJatuhTempo = "2026-11-27",
        tanggalKembali = "2026-11-26",
        statusPeminjaman = "DIKEMBALIKAN"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPeminjaman(isAdmin: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val dash = stringResource(R.string.dash)

    val loans = remember {
        mutableStateListOf<ItemPeminjamanUi>().apply {
            val base = samplePeminjamanUi()
            addAll(if (isAdmin) base else base.filter { it.idAnggota == 2 })
        }
    }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var showExportMenu by remember { mutableStateOf(false) }
    var showDirectLoanDialog by remember { mutableStateOf(false) }
    var loanToApprove by remember { mutableStateOf<ItemPeminjamanUi?>(null) }
    var loanToReject by remember { mutableStateOf<ItemPeminjamanUi?>(null) }
    var loanToCancel by remember { mutableStateOf<ItemPeminjamanUi?>(null) }
    var loanToReturn by remember { mutableStateOf<ItemPeminjamanUi?>(null) }
    var loanToDelete by remember { mutableStateOf<ItemPeminjamanUi?>(null) }

    val statusOptions = listOf(
        null to R.string.all,
        "DIAJUKAN" to R.string.status_diajukan,
        "DIPINJAM" to R.string.status_dipinjam,
        "TERLAMBAT" to R.string.status_terlambat,
        "DIKEMBALIKAN" to R.string.status_dikembalikan,
        "DITOLAK" to R.string.status_ditolak,
        "DIBATALKAN" to R.string.status_dibatalkan
    )

    val filteredLoans = remember(loans.toList(), searchQuery, statusFilter) {
        val q = searchQuery.trim()
        loans.filter { loan ->
            val matchStatus = statusFilter == null || loan.statusPeminjaman == statusFilter
            val matchQuery = q.isEmpty() ||
                loan.kodePeminjaman.contains(q, ignoreCase = true) ||
                loan.bukuJudul.contains(q, ignoreCase = true) ||
                loan.anggotaNama.contains(q, ignoreCase = true) ||
                (loan.anggotaNim?.contains(q, ignoreCase = true) == true)
            matchStatus && matchQuery
        }
    }

    Scaffold(
        topBar = {
            LybrariaTopAppBar(
                title = stringResource(if (isAdmin) R.string.title_loans_admin else R.string.title_loans_member),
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
                                        val msg = if (filteredLoans.isEmpty()) {
                                            context.getString(R.string.err_no_loans_to_export)
                                        } else {
                                            context.getString(R.string.msg_loans_report_saved, "laporan_peminjaman.txt")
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
                                        val msg = if (filteredLoans.isEmpty()) {
                                            context.getString(R.string.err_no_loans_to_export)
                                        } else {
                                            context.getString(R.string.msg_loans_report_saved, "laporan_peminjaman.json")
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
                    onClick = { showDirectLoanDialog = true },
                    icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.btn_direct_loan)) }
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
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            SearchBarField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = stringResource(if (isAdmin) R.string.search_loans_admin else R.string.search_loans_member)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                items(statusOptions) { (code, labelRes) ->
                    FilterChip(
                        selected = statusFilter == code,
                        onClick = { statusFilter = code },
                        label = { Text(stringResource(labelRes)) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            if (filteredLoans.isEmpty()) {
                EmptyStateView(
                    message = stringResource(R.string.empty_loans),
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
                    items(filteredLoans, key = { it.idPeminjaman }) { loan ->
                        KartuPeminjaman(
                            loan = loan,
                            isAdmin = isAdmin,
                            onApprove = { loanToApprove = loan },
                            onReject = { loanToReject = loan },
                            onReturn = { loanToReturn = loan },
                            onCancel = { loanToCancel = loan },
                            onDelete = { loanToDelete = loan },
                            onSaveReceipt = {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        context.getString(R.string.msg_receipt_saved, "bukti_${loan.kodePeminjaman}.txt")
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDirectLoanDialog) {
        DialogPinjamLangsung(
            members = sampleAnggotaUi().filter { it.statusAkun == "AKTIF" },
            books = sampleBukuUi().filter { it.stokTersedia > 0 },
            onDismiss = { showDirectLoanDialog = false },
            onSubmit = { member, book, qty, note ->
                val nextId = (loans.maxOfOrNull { it.idPeminjaman } ?: 0) + 1
                val code = "PJM-202612-0${nextId + 10}"
                loans.add(
                    0,
                    ItemPeminjamanUi(
                        idPeminjaman = nextId,
                        kodePeminjaman = code,
                        idAnggota = member.idAnggota,
                        anggotaNim = member.nim,
                        anggotaNama = member.namaLengkap,
                        idBuku = book.idBuku,
                        bukuKode = book.kodeBuku,
                        bukuJudul = book.judul,
                        jumlah = qty,
                        tanggalPengajuan = "2026-12-16",
                        tanggalPinjam = "2026-12-16",
                        tanggalJatuhTempo = "2026-12-23",
                        statusPeminjaman = "DIPINJAM",
                        catatan = note
                    )
                )
                showDirectLoanDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar(context.getString(R.string.msg_direct_loan_created, code))
                }
            }
        )
    }

    loanToApprove?.let { loan ->
        DialogKonfirmasi(
            title = stringResource(R.string.approve_loan_title),
            message = stringResource(R.string.approve_loan_msg, loan.kodePeminjaman, loan.bukuJudul, loan.jumlah),
            confirmText = stringResource(R.string.btn_approve),
            onConfirm = {
                val idx = loans.indexOfFirst { it.idPeminjaman == loan.idPeminjaman }
                if (idx >= 0) {
                    loans[idx] = loan.copy(
                        statusPeminjaman = "DIPINJAM",
                        tanggalPinjam = "2026-12-16",
                        tanggalJatuhTempo = "2026-12-23"
                    )
                }
                loanToApprove = null
                scope.launch {
                    snackbarHostState.showSnackbar(context.getString(R.string.msg_loan_approved, loan.kodePeminjaman))
                }
            },
            onDismiss = { loanToApprove = null }
        )
    }

    loanToReject?.let { loan ->
        var alasan by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { loanToReject = null },
            title = { Text(stringResource(R.string.reject_loan_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    Text(stringResource(R.string.reject_loan_msg, loan.kodePeminjaman, loan.bukuJudul))
                    OutlinedTextField(
                        value = alasan,
                        onValueChange = { alasan = it },
                        label = { Text(stringResource(R.string.label_reject_reason)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        val idx = loans.indexOfFirst { it.idPeminjaman == loan.idPeminjaman }
                        if (idx >= 0) {
                            loans[idx] = loan.copy(
                                statusPeminjaman = "DITOLAK",
                                catatan = alasan.trim().ifEmpty { loan.catatan }
                            )
                        }
                        loanToReject = null
                        scope.launch {
                            snackbarHostState.showSnackbar(context.getString(R.string.msg_loan_rejected, loan.kodePeminjaman))
                        }
                    }
                ) { Text(stringResource(R.string.btn_reject)) }
            },
            dismissButton = {
                TextButton(onClick = { loanToReject = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    loanToCancel?.let { loan ->
        val cancelNote = stringResource(R.string.note_cancelled_by_member)
        DialogKonfirmasi(
            title = stringResource(R.string.cancel_loan_title),
            message = stringResource(R.string.cancel_loan_msg, loan.kodePeminjaman, loan.bukuJudul),
            confirmText = stringResource(R.string.btn_confirm_cancel),
            isDestructive = true,
            onConfirm = {
                val idx = loans.indexOfFirst { it.idPeminjaman == loan.idPeminjaman }
                if (idx >= 0) {
                    loans[idx] = loan.copy(statusPeminjaman = "DIBATALKAN", catatan = cancelNote)
                }
                loanToCancel = null
                scope.launch {
                    snackbarHostState.showSnackbar(context.getString(R.string.msg_loan_cancelled, loan.kodePeminjaman))
                }
            },
            onDismiss = { loanToCancel = null }
        )
    }

    loanToReturn?.let { loan ->
        var tanggalKembali by remember { mutableStateOf("2026-12-16") }
        var catatan by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { loanToReturn = null },
            title = { Text(stringResource(R.string.return_loan_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    Text(stringResource(R.string.return_loan_header, loan.kodePeminjaman, loan.bukuJudul), fontWeight = FontWeight.Medium)
                    Text(
                        stringResource(R.string.return_loan_dates, loan.tanggalPinjam ?: dash, loan.tanggalJatuhTempo ?: dash),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = tanggalKembali,
                        onValueChange = { tanggalKembali = it },
                        label = { Text(stringResource(R.string.label_return_date)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it },
                        label = { Text(stringResource(R.string.label_return_note)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val idx = loans.indexOfFirst { it.idPeminjaman == loan.idPeminjaman }
                        val wasOverdue = loan.statusPeminjaman == "TERLAMBAT"
                        if (idx >= 0) {
                            loans[idx] = loan.copy(
                                statusPeminjaman = "DIKEMBALIKAN",
                                tanggalKembali = tanggalKembali.trim().ifEmpty { "2026-12-16" },
                                catatan = catatan.trim().ifEmpty { loan.catatan }
                            )
                        }
                        loanToReturn = null
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                context.getString(
                                    if (wasOverdue) R.string.msg_loan_returned_with_fine else R.string.msg_loan_returned
                                )
                            )
                        }
                    }
                ) { Text(stringResource(R.string.btn_confirm_return)) }
            },
            dismissButton = {
                TextButton(onClick = { loanToReturn = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    loanToDelete?.let { loan ->
        DialogKonfirmasi(
            title = stringResource(R.string.delete_loan_title),
            message = stringResource(R.string.delete_loan_msg, loan.kodePeminjaman, loan.statusPeminjaman),
            confirmText = stringResource(R.string.delete),
            isDestructive = true,
            onConfirm = {
                loans.removeAll { it.idPeminjaman == loan.idPeminjaman }
                loanToDelete = null
                scope.launch {
                    snackbarHostState.showSnackbar(context.getString(R.string.msg_loan_deleted))
                }
            },
            onDismiss = { loanToDelete = null }
        )
    }
}

@Composable
private fun KartuPeminjaman(
    loan: ItemPeminjamanUi,
    isAdmin: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onReturn: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onSaveReceipt: () -> Unit
) {
    val dash = stringResource(R.string.dash)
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
                    text = loan.kodePeminjaman,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(loan.statusPeminjaman)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = loan.bukuJudul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (isAdmin) {
                Text(
                    text = stringResource(R.string.loan_borrower_line, loan.anggotaNama, loan.anggotaNim ?: dash),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = stringResource(R.string.loan_qty_date_line, loan.jumlah, loan.tanggalPengajuan),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (loan.tanggalPinjam != null || loan.tanggalJatuhTempo != null) {
                Text(
                    text = stringResource(R.string.loan_period_line, loan.tanggalPinjam ?: dash, loan.tanggalJatuhTempo ?: dash),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
            if (loan.tanggalKembali != null) {
                Text(
                    text = stringResource(R.string.loan_returned_line, loan.tanggalKembali),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (loan.totalDenda != null) {
                Text(
                    text = stringResource(
                        R.string.loan_fine_line,
                        formatRupiah(loan.totalDenda),
                        loan.hariTerlambat ?: 0,
                        loan.statusDenda ?: dash
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (!loan.catatan.isNullOrBlank()) {
                Text(
                    text = stringResource(R.string.loan_note_line, loan.catatan),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isAdmin) {
                    when (loan.statusPeminjaman) {
                        "DIAJUKAN" -> {
                            Button(onClick = onApprove, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.btn_approve))
                            }
                            OutlinedButton(onClick = onReject, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.btn_reject))
                            }
                        }
                        "DIPINJAM", "TERLAMBAT" -> {
                            Button(onClick = onReturn, modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.btn_process_return))
                            }
                        }
                        "DITOLAK", "DIBATALKAN" -> {
                            IconButton(onClick = onDelete) {
                                Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                } else if (loan.statusPeminjaman == "DIAJUKAN") {
                    OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.btn_cancel_loan))
                    }
                }

                IconButton(onClick = onSaveReceipt) {
                    Icon(Icons.Outlined.Save, contentDescription = stringResource(R.string.save_receipt_desc))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogPinjamLangsung(
    members: List<ItemAnggotaUi>,
    books: List<ItemBukuUi>,
    onDismiss: () -> Unit,
    onSubmit: (ItemAnggotaUi, ItemBukuUi, Int, String?) -> Unit
) {
    val dash = stringResource(R.string.dash)
    var selectedMemberId by remember { mutableStateOf(members.firstOrNull()?.idAnggota ?: 0) }
    var selectedBookId by remember { mutableStateOf(books.firstOrNull()?.idBuku ?: 0) }
    var jumlahStr by remember { mutableStateOf("1") }
    var catatan by remember { mutableStateOf("") }
    var memberExpanded by remember { mutableStateOf(false) }
    var bookExpanded by remember { mutableStateOf(false) }
    var errorRes by remember { mutableStateOf<Int?>(null) }

    val selectedMember = members.firstOrNull { it.idAnggota == selectedMemberId }
    val selectedBook = books.firstOrNull { it.idBuku == selectedBookId }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_direct_loan), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                ExposedDropdownMenuBox(expanded = memberExpanded, onExpandedChange = { memberExpanded = !memberExpanded }) {
                    OutlinedTextField(
                        value = selectedMember?.let {
                            stringResource(R.string.member_option_format, it.namaLengkap, it.nim ?: dash)
                        } ?: stringResource(R.string.placeholder_choose_member),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.label_member_required)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = memberExpanded) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = memberExpanded, onDismissRequest = { memberExpanded = false }) {
                        members.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.member_option_format, m.namaLengkap, m.nim ?: dash)) },
                                onClick = { selectedMemberId = m.idAnggota; memberExpanded = false }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = bookExpanded, onExpandedChange = { bookExpanded = !bookExpanded }) {
                    OutlinedTextField(
                        value = selectedBook?.let {
                            stringResource(R.string.book_option_format, it.judul, it.stokTersedia)
                        } ?: stringResource(R.string.placeholder_choose_book),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.label_book_required)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bookExpanded) },
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = bookExpanded, onDismissRequest = { bookExpanded = false }) {
                        books.forEach { b ->
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.book_option_format, b.judul, b.stokTersedia)) },
                                onClick = { selectedBookId = b.idBuku; bookExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = jumlahStr,
                    onValueChange = { jumlahStr = it.filter { c -> c.isDigit() }; errorRes = null },
                    label = { Text(stringResource(R.string.label_loan_qty)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text(stringResource(R.string.label_note_optional)) },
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
                    val qty = jumlahStr.toIntOrNull()
                    when {
                        selectedMember == null -> errorRes = R.string.err_choose_member
                        selectedBook == null -> errorRes = R.string.err_choose_book
                        qty == null || qty < 1 -> errorRes = R.string.err_qty_min
                        else -> onSubmit(selectedMember, selectedBook, qty, catatan.trim().ifEmpty { null })
                    }
                }
            ) {
                Text(stringResource(R.string.btn_record_loan))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
