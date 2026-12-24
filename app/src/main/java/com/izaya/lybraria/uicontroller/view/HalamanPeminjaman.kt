package com.izaya.lybraria.uicontroller.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.DataAnggota
import com.izaya.lybraria.modeldata.DataBuku
import com.izaya.lybraria.modeldata.DataPeminjaman
import com.izaya.lybraria.uicontroller.viewmodel.PeminjamanViewModel
import com.izaya.lybraria.uicontroller.viewmodel.PenyediaViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPeminjaman(
    isAdmin: Boolean,
    viewModel: PeminjamanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val activeMembers by viewModel.activeMembers.collectAsStateWithLifecycle()
    val availableBooks by viewModel.availableBooks.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val feedbackText = feedback?.asString()

    val snackbarHostState = remember { SnackbarHostState() }
    var showDirectLoanDialog by remember { mutableStateOf(false) }
    var loanToApprove by remember { mutableStateOf<DataPeminjaman?>(null) }
    var loanToReject by remember { mutableStateOf<DataPeminjaman?>(null) }
    var loanToCancel by remember { mutableStateOf<DataPeminjaman?>(null) }
    var loanToReturn by remember { mutableStateOf<DataPeminjaman?>(null) }
    var loanToDelete by remember { mutableStateOf<DataPeminjaman?>(null) }
    var showExportMenu by remember { mutableStateOf(false) }

    val statusOptions = listOf(
        null to R.string.all,
        "DIAJUKAN" to R.string.status_diajukan,
        "DIPINJAM" to R.string.status_dipinjam,
        "TERLAMBAT" to R.string.status_terlambat,
        "DIKEMBALIKAN" to R.string.status_dikembalikan,
        "DITOLAK" to R.string.status_ditolak,
        "DIBATALKAN" to R.string.status_dibatalkan
    )

    LaunchedEffect(feedbackText) {
        feedbackText?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        topBar = {
            LybrariaTopAppBar(
                title = stringResource(if (isAdmin) R.string.title_loans_admin else R.string.title_loans_member),
                actions = {
                    Box {
                        IconButton(onClick = { showExportMenu = true }) {
                            Icon(Icons.Outlined.SaveAlt, contentDescription = stringResource(R.string.export_archive_desc))
                        }
                        DropdownMenu(expanded = showExportMenu, onDismissRequest = { showExportMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.export_txt)) },
                                onClick = {
                                    showExportMenu = false
                                    viewModel.saveAllLoansReport("txt")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.export_json)) },
                                onClick = {
                                    showExportMenu = false
                                    viewModel.saveAllLoansReport("json")
                                }
                            )
                        }
                    }
                    IconButton(onClick = viewModel::loadLoans) {
                        Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                }
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                ExtendedFloatingActionButton(
                    onClick = {
                        viewModel.loadDirectLoanOptions()
                        showDirectLoanDialog = true
                    },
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
            Spacer(modifier = Modifier.height(6.dp))
            SearchBarField(
                value = searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = stringResource(if (isAdmin) R.string.search_loans_admin else R.string.search_loans_member)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                items(statusOptions) { (statusKey, labelRes) ->
                    FilterChip(
                        selected = statusFilter == statusKey,
                        onClick = { viewModel.onStatusFilterChange(statusKey) },
                        label = { Text(stringResource(labelRes)) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            when (val state = uiState) {
                is UiState.Loading -> LoadingStateView(stringResource(R.string.loading_loans))
                is UiState.Empty -> EmptyStateView(
                    message = state.pesan.asString(),
                    actionLabel = stringResource(R.string.refresh),
                    onAction = viewModel::loadLoans
                )
                is UiState.Error -> ErrorStateView(state.pesan.asString(), viewModel::loadLoans)
                is UiState.Content -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(state.data, key = { it.idPeminjaman }) { loan ->
                            KartuPeminjaman(
                                loan = loan,
                                isAdmin = isAdmin,
                                isSubmitting = isSubmitting,
                                onApprove = { loanToApprove = loan },
                                onReject = { loanToReject = loan },
                                onCancel = { loanToCancel = loan },
                                onReturn = { loanToReturn = loan },
                                onDelete = { loanToDelete = loan },
                                onSaveReceipt = { viewModel.saveLoanReceipt(loan, "txt") }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDirectLoanDialog) {
        DialogPinjamLangsung(
            members = activeMembers,
            books = availableBooks,
            isSubmitting = isSubmitting,
            onDismiss = { showDirectLoanDialog = false },
            onSubmit = { idAnggota, idBuku, jumlah, tglPinjam, tglJatuhTempo, catatan ->
                viewModel.createDirectLoan(idAnggota, idBuku, jumlah, tglPinjam, tglJatuhTempo, catatan) {
                    showDirectLoanDialog = false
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
                viewModel.approveLoan(loan.idPeminjaman)
                loanToApprove = null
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
                        onValueChange = { alasan = InputFilter.multiLineText(it, 250) },
                        label = { Text(stringResource(R.string.label_reject_reason)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        viewModel.rejectLoan(loan.idPeminjaman, alasan.trim().ifEmpty { null })
                        loanToReject = null
                    }
                ) { Text(stringResource(R.string.btn_reject)) }
            },
            dismissButton = { TextButton(onClick = { loanToReject = null }) { Text(stringResource(R.string.cancel)) } }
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
                viewModel.cancelLoan(loan.idPeminjaman, cancelNote)
                loanToCancel = null
            },
            onDismiss = { loanToCancel = null }
        )
    }

    loanToReturn?.let { loan ->
        val dash = stringResource(R.string.dash)
        var tglKembali by remember(loan.idPeminjaman) { mutableStateOf(InputFilter.todayIsoDate()) }
        var catatan by remember(loan.idPeminjaman) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { loanToReturn = null },
            title = { Text(stringResource(R.string.return_loan_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    Text(stringResource(R.string.return_loan_header, loan.kodePeminjaman, loan.bukuJudul), fontWeight = FontWeight.SemiBold)
                    Text(
                        stringResource(R.string.return_loan_dates, loan.tanggalPinjam ?: dash, loan.tanggalJatuhTempo ?: dash),
                        style = MaterialTheme.typography.bodySmall
                    )
                    LybrariaDatePickerField(
                        label = stringResource(R.string.label_return_date),
                        selectedIsoDate = tglKembali,
                        onDateSelected = { tglKembali = it },
                        enabled = !isSubmitting
                    )
                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = InputFilter.multiLineText(it, 250) },
                        label = { Text(stringResource(R.string.label_return_note)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSubmitting,
                    onClick = {
                        viewModel.returnLoan(
                            loan.idPeminjaman,
                            tglKembali.trim().ifEmpty { null },
                            catatan.trim().ifEmpty { null }
                        ) { loanToReturn = null }
                    }
                ) { Text(stringResource(if (isSubmitting) R.string.processing else R.string.btn_confirm_return)) }
            },
            dismissButton = { TextButton(onClick = { loanToReturn = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    loanToDelete?.let { loan ->
        DialogKonfirmasi(
            title = stringResource(R.string.delete_loan_title),
            message = stringResource(R.string.delete_loan_msg, loan.kodePeminjaman, loan.statusPeminjaman),
            confirmText = stringResource(R.string.delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteLoan(loan.idPeminjaman)
                loanToDelete = null
            },
            onDismiss = { loanToDelete = null }
        )
    }
}

@Composable
private fun KartuPeminjaman(
    loan: DataPeminjaman,
    isAdmin: Boolean,
    isSubmitting: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onCancel: () -> Unit,
    onReturn: () -> Unit,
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
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(loan.statusPeminjaman)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(loan.bukuJudul, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (isAdmin) {
                Text(
                    text = stringResource(R.string.loan_borrower_line, loan.anggotaNama, loan.anggotaNim ?: dash),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.loan_qty_date_line, loan.jumlah, loan.tanggalPengajuan),
                style = MaterialTheme.typography.bodySmall
            )
            if (!loan.tanggalPinjam.isNullOrBlank()) {
                Text(
                    text = stringResource(R.string.loan_period_line, loan.tanggalPinjam, loan.tanggalJatuhTempo ?: dash),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (!loan.tanggalKembali.isNullOrBlank()) {
                Text(
                    text = stringResource(R.string.loan_returned_line, loan.tanggalKembali),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
            if (loan.idDenda != null) {
                Text(
                    text = stringResource(
                        R.string.loan_fine_line,
                        formatRupiah(loan.totalDenda ?: 0.0),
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
                            Button(onClick = onApprove, enabled = !isSubmitting, modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.btn_approve))
                            }
                            OutlinedButton(onClick = onReject, enabled = !isSubmitting, modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.btn_reject))
                            }
                        }
                        "DIPINJAM", "TERLAMBAT" -> {
                            Button(onClick = onReturn, enabled = !isSubmitting, modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.btn_process_return))
                            }
                        }
                        "DITOLAK", "DIBATALKAN" -> {
                            OutlinedButton(
                                onClick = onDelete,
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.delete))
                            }
                        }
                    }
                } else if (loan.statusPeminjaman == "DIAJUKAN") {
                    OutlinedButton(
                        onClick = onCancel,
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.btn_cancel_loan))
                    }
                }

                IconButton(onClick = onSaveReceipt) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkAdd,
                        contentDescription = stringResource(R.string.save_receipt_desc),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogPinjamLangsung(
    members: List<DataAnggota>,
    books: List<DataBuku>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Int, Int, Int, String, String, String?) -> Unit
) {
    val dash = stringResource(R.string.dash)
    var selectedMember by remember(members) { mutableStateOf(members.firstOrNull()) }
    var selectedBook by remember(books) { mutableStateOf(books.firstOrNull()) }
    var memberMenu by remember { mutableStateOf(false) }
    var bookMenu by remember { mutableStateOf(false) }
    var jumlah by remember { mutableIntStateOf(1) }
    var tanggalPinjam by remember { mutableStateOf(InputFilter.todayIsoDate()) }
    var tanggalJatuhTempo by remember { mutableStateOf(InputFilter.addDaysIsoDate(InputFilter.todayIsoDate(), 7)) }
    var catatan by remember { mutableStateOf("") }
    var errorRes by remember { mutableStateOf<Int?>(null) }

    val memberLabel = selectedMember?.let {
        stringResource(R.string.member_option_format, it.namaLengkap, it.nim ?: dash)
    } ?: stringResource(R.string.placeholder_choose_member)

    val bookLabel = selectedBook?.let {
        stringResource(R.string.book_option_format, it.judul, it.stokTersedia)
    } ?: stringResource(R.string.placeholder_choose_book)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_direct_loan), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExposedDropdownMenuBox(expanded = memberMenu, onExpandedChange = { memberMenu = !memberMenu }) {
                    OutlinedTextField(
                        value = memberLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.label_member_required)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = memberMenu) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = memberMenu, onDismissRequest = { memberMenu = false }) {
                        members.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.member_option_format, m.namaLengkap, m.nim ?: dash)) },
                                onClick = { selectedMember = m; memberMenu = false; errorRes = null }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = bookMenu, onExpandedChange = { bookMenu = !bookMenu }) {
                    OutlinedTextField(
                        value = bookLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.label_book_required)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bookMenu) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = bookMenu, onDismissRequest = { bookMenu = false }) {
                        books.forEach { b ->
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.book_option_format, b.judul, b.stokTersedia)) },
                                onClick = {
                                    selectedBook = b
                                    if (jumlah > b.stokTersedia) {
                                        jumlah = b.stokTersedia.coerceAtLeast(1)
                                    }
                                    bookMenu = false
                                    errorRes = null
                                }
                            )
                        }
                    }
                }

                QuantityStepperField(
                    value = jumlah,
                    minValue = 1,
                    maxValue = (selectedBook?.stokTersedia ?: 1).coerceAtLeast(1),
                    label = stringResource(R.string.label_loan_qty),
                    enabled = selectedBook != null && !isSubmitting,
                    onValueChange = {
                        jumlah = it
                        errorRes = null
                    }
                )

                LybrariaDatePickerField(
                    label = stringResource(R.string.label_loan_date),
                    selectedIsoDate = tanggalPinjam,
                    onDateSelected = { picked ->
                        tanggalPinjam = picked
                        tanggalJatuhTempo = InputFilter.addDaysIsoDate(picked, 7)
                        errorRes = null
                    },
                    enabled = !isSubmitting
                )

                LybrariaDatePickerField(
                    label = stringResource(R.string.label_due_date),
                    selectedIsoDate = tanggalJatuhTempo,
                    onDateSelected = { picked ->
                        tanggalJatuhTempo = picked
                        errorRes = null
                    },
                    enabled = !isSubmitting
                )

                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = InputFilter.multiLineText(it, 250) },
                    label = { Text(stringResource(R.string.label_note_optional)) },
                    modifier = Modifier.fillMaxWidth()
                )
                errorRes?.let { resId ->
                    val text = if (resId == R.string.err_qty_exceeds_stock) {
                        stringResource(resId, selectedBook?.stokTersedia ?: 0)
                    } else {
                        stringResource(resId)
                    }
                    Text(text, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val m = selectedMember
                    val b = selectedBook
                    val loanDate = runCatching { LocalDate.parse(tanggalPinjam) }.getOrNull()
                    val dueDate = runCatching { LocalDate.parse(tanggalJatuhTempo) }.getOrNull()
                    when {
                        m == null -> errorRes = R.string.err_choose_member
                        b == null -> errorRes = R.string.err_choose_book
                        jumlah < 1 -> errorRes = R.string.err_qty_min
                        jumlah > b.stokTersedia -> errorRes = R.string.err_qty_exceeds_stock
                        loanDate != null && dueDate != null && dueDate.isBefore(loanDate) ->
                            errorRes = R.string.err_due_before_loan
                        else -> onSubmit(
                            m.idAnggota,
                            b.idBuku,
                            jumlah,
                            tanggalPinjam,
                            tanggalJatuhTempo,
                            catatan.trim().ifEmpty { null }
                        )
                    }
                }
            ) { Text(stringResource(if (isSubmitting) R.string.saving else R.string.btn_record_loan)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
