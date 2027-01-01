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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
    val totalCount by viewModel.totalCount.collectAsStateWithLifecycle()
    val statusCounts by viewModel.statusCounts.collectAsStateWithLifecycle()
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

    LaunchedEffect(Unit) {
        viewModel.loadLoans()
    }

    LaunchedEffect(feedbackText) {
        feedbackText?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                    val count = if (statusKey == null) totalCount else (statusCounts[statusKey] ?: 0)
                    FilterChip(
                        selected = statusFilter == statusKey,
                        onClick = { viewModel.onStatusFilterChange(statusKey) },
                        label = {
                            Text(
                                stringResource(
                                    R.string.filter_with_count,
                                    stringResource(labelRes),
                                    count
                                )
                            )
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            LybrariaPullToRefreshBox(
                isLoading = uiState is UiState.Loading,
                onRefresh = viewModel::loadLoans,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (val state = uiState) {
                    is UiState.Loading -> LoadingStateView(stringResource(R.string.loading_loans))
                    is UiState.Empty -> EmptyStateView(message = state.pesan.asString())
                    is UiState.Error -> ErrorStateView(state.pesan.asString(), viewModel::loadLoans)
                    is UiState.Content -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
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
        LybrariaFormDialog(
            title = stringResource(R.string.reject_loan_title),
            onDismiss = { loanToReject = null },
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
        ) {
            Text(stringResource(R.string.reject_loan_msg, loan.kodePeminjaman, loan.bukuJudul))
            LybrariaNoteTextField(
                value = alasan,
                onValueChange = { alasan = it },
                label = stringResource(R.string.label_reject_reason),
                maxLength = 250
            )
        }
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
        val todayIso = remember { InputFilter.todayIsoDate() }
        var tglKembali by remember(loan.idPeminjaman) { mutableStateOf(todayIso) }
        var catatan by remember(loan.idPeminjaman) { mutableStateOf("") }
        var returnErrorRes by remember(loan.idPeminjaman) { mutableStateOf<Int?>(null) }
        LybrariaFormDialog(
            title = stringResource(R.string.return_loan_title),
            onDismiss = { loanToReturn = null },
            confirmButton = {
                Button(
                    enabled = !isSubmitting,
                    onClick = {
                        val today = LocalDate.now()
                        val selectedDate = runCatching { LocalDate.parse(tglKembali) }.getOrNull()
                        if (selectedDate != null && selectedDate.isBefore(today)) {
                            returnErrorRes = R.string.err_loan_date_past
                        } else {
                            viewModel.returnLoan(
                                loan.idPeminjaman,
                                tglKembali.trim().ifEmpty { null },
                                catatan.trim().ifEmpty { null }
                            ) { loanToReturn = null }
                        }
                    }
                ) { Text(stringResource(if (isSubmitting) R.string.processing else R.string.btn_confirm_return)) }
            },
            dismissButton = { TextButton(onClick = { loanToReturn = null }) { Text(stringResource(R.string.cancel)) } }
        ) {
            Text(stringResource(R.string.return_loan_header, loan.kodePeminjaman, loan.bukuJudul), fontWeight = FontWeight.SemiBold)
            Text(
                stringResource(R.string.return_loan_dates, loan.tanggalPinjam ?: dash, loan.tanggalJatuhTempo ?: dash),
                style = MaterialTheme.typography.bodySmall
            )
            LybrariaDatePickerField(
                label = stringResource(R.string.label_return_date),
                selectedIsoDate = tglKembali,
                onDateSelected = {
                    tglKembali = it
                    returnErrorRes = null
                },
                minIsoDate = todayIso,
                enabled = !isSubmitting
            )
            LybrariaNoteTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = stringResource(R.string.label_return_note),
                maxLength = 250
            )
            returnErrorRes?.let { resId ->
                Text(
                    text = stringResource(resId),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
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

@Composable
private fun DialogPinjamLangsung(
    members: List<DataAnggota>,
    books: List<DataBuku>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Int, Int, Int, String, String, String?) -> Unit
) {
    val context = LocalContext.current
    val dash = stringResource(R.string.dash)
    val todayIso = remember { InputFilter.todayIsoDate() }
    var selectedMember by remember(members) { mutableStateOf<DataAnggota?>(null) }
    var selectedBook by remember(books) { mutableStateOf<DataBuku?>(null) }
    var jumlah by remember { mutableIntStateOf(1) }
    var tanggalPinjam by remember { mutableStateOf(todayIso) }
    var tanggalJatuhTempo by remember { mutableStateOf(InputFilter.addDaysIsoDate(todayIso, 7)) }
    var catatan by remember { mutableStateOf("") }
    var errorRes by remember { mutableStateOf<Int?>(null) }

    val memberLabel = selectedMember?.let {
        stringResource(R.string.member_option_format, it.namaLengkap, it.nim ?: dash)
    } ?: ""

    val bookLabel = selectedBook?.let {
        stringResource(R.string.book_option_format, it.judul, it.stokTersedia)
    } ?: ""

    val isRequiredFilled = selectedMember != null &&
        selectedBook != null &&
        jumlah >= 1

    LybrariaFormDialog(
        title = stringResource(R.string.dialog_direct_loan),
        onDismiss = onDismiss,
        confirmButton = {
            Button(
                enabled = !isSubmitting && isRequiredFilled,
                onClick = {
                    val m = selectedMember
                    val b = selectedBook
                    val today = LocalDate.now()
                    val loanDate = runCatching { LocalDate.parse(tanggalPinjam) }.getOrNull()
                    val dueDate = runCatching { LocalDate.parse(tanggalJatuhTempo) }.getOrNull()
                    when {
                        m == null -> errorRes = R.string.err_choose_member
                        b == null -> errorRes = R.string.err_choose_book
                        jumlah < 1 -> errorRes = R.string.err_qty_min
                        jumlah > b.stokTersedia -> errorRes = R.string.err_qty_exceeds_stock
                        loanDate != null && loanDate.isBefore(today) ->
                            errorRes = R.string.err_loan_date_past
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
            ) {
                Text(stringResource(if (isSubmitting) R.string.saving else R.string.btn_record_loan))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    ) {
        SearchablePickerField(
            label = stringResource(R.string.label_member_required),
            selectedText = memberLabel,
            placeholder = stringResource(R.string.placeholder_choose_member),
            dialogTitle = stringResource(R.string.dialog_pick_member),
            searchPlaceholder = stringResource(R.string.search_pick_member_placeholder),
            items = members,
            selectedKey = selectedMember?.idAnggota,
            itemKey = { it.idAnggota },
            itemTitle = { it.namaLengkap },
            itemSubtitle = { m ->
                context.getString(
                    R.string.member_picker_subtitle,
                    m.nim ?: dash,
                    m.programStudi ?: dash
                )
            },
            matchesQuery = { m, q ->
                m.namaLengkap.contains(q, ignoreCase = true) ||
                    (m.nim?.contains(q, ignoreCase = true) == true) ||
                    m.email.contains(q, ignoreCase = true) ||
                    (m.programStudi?.contains(q, ignoreCase = true) == true)
            },
            onItemSelected = {
                selectedMember = it
                errorRes = null
            },
            enabled = !isSubmitting
        )

        SearchablePickerField(
            label = stringResource(R.string.label_book_required),
            selectedText = bookLabel,
            placeholder = stringResource(R.string.placeholder_choose_book),
            dialogTitle = stringResource(R.string.dialog_pick_book),
            searchPlaceholder = stringResource(R.string.search_pick_book_placeholder),
            items = books,
            selectedKey = selectedBook?.idBuku,
            itemKey = { it.idBuku },
            itemTitle = { it.judul },
            itemSubtitle = { b ->
                context.getString(
                    R.string.book_picker_subtitle,
                    b.kodeBuku,
                    b.penulis,
                    b.stokTersedia
                )
            },
            matchesQuery = { b, q ->
                b.judul.contains(q, ignoreCase = true) ||
                    b.kodeBuku.contains(q, ignoreCase = true) ||
                    b.penulis.contains(q, ignoreCase = true) ||
                    (b.isbn?.contains(q, ignoreCase = true) == true)
            },
            onItemSelected = { b ->
                selectedBook = b
                if (jumlah > b.stokTersedia) {
                    jumlah = b.stokTersedia.coerceAtLeast(1)
                }
                errorRes = null
            },
            enabled = !isSubmitting
        )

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
            minIsoDate = todayIso,
            enabled = !isSubmitting
        )

        LybrariaDatePickerField(
            label = stringResource(R.string.label_due_date),
            selectedIsoDate = tanggalJatuhTempo,
            onDateSelected = { picked ->
                tanggalJatuhTempo = picked
                errorRes = null
            },
            minIsoDate = tanggalPinjam,
            enabled = !isSubmitting
        )

        LybrariaNoteTextField(
            value = catatan,
            onValueChange = { catatan = it },
            label = stringResource(R.string.label_note_optional),
            maxLength = 250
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
}
