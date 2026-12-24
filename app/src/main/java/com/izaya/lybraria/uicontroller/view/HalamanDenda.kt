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
import com.izaya.lybraria.modeldata.DataDenda
import com.izaya.lybraria.modeldata.DendaCreateRequest
import com.izaya.lybraria.modeldata.DendaUpdateRequest
import com.izaya.lybraria.uicontroller.viewmodel.DendaViewModel
import com.izaya.lybraria.uicontroller.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDenda(
    isAdmin: Boolean,
    viewModel: DendaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val eligibleLoans by viewModel.eligibleLoans.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val feedbackText = feedback?.asString()

    val snackbarHostState = remember { SnackbarHostState() }
    var showCreateDialog by remember { mutableStateOf(false) }
    var fineToPay by remember { mutableStateOf<DataDenda?>(null) }
    var fineToEdit by remember { mutableStateOf<DataDenda?>(null) }
    var fineToDelete by remember { mutableStateOf<DataDenda?>(null) }
    var showExportMenu by remember { mutableStateOf(false) }

    LaunchedEffect(feedbackText) {
        feedbackText?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        topBar = {
            LybrariaTopAppBar(
                title = stringResource(if (isAdmin) R.string.title_fines_admin else R.string.title_fines_member),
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
                                    viewModel.saveFinesReport("txt")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.export_json)) },
                                onClick = {
                                    showExportMenu = false
                                    viewModel.saveFinesReport("json")
                                }
                            )
                        }
                    }
                    IconButton(onClick = viewModel::loadFines) {
                        Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                }
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                ExtendedFloatingActionButton(
                    onClick = {
                        viewModel.loadEligibleLoans()
                        showCreateDialog = true
                    },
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
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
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

            Spacer(modifier = Modifier.height(6.dp))
            SearchBarField(
                value = searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = stringResource(if (isAdmin) R.string.search_fines_admin else R.string.search_fines_member)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                item {
                    FilterChip(
                        selected = statusFilter == null,
                        onClick = { viewModel.onStatusFilterChange(null) },
                        label = { Text(stringResource(R.string.all)) }
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == "BELUM_LUNAS",
                        onClick = { viewModel.onStatusFilterChange("BELUM_LUNAS") },
                        label = { Text(stringResource(R.string.status_belum_lunas)) }
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == "LUNAS",
                        onClick = { viewModel.onStatusFilterChange("LUNAS") },
                        label = { Text(stringResource(R.string.status_lunas)) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            when (val state = uiState) {
                is UiState.Loading -> LoadingStateView(stringResource(R.string.loading_fines))
                is UiState.Empty -> EmptyStateView(
                    message = state.pesan.asString(),
                    actionLabel = stringResource(R.string.refresh),
                    onAction = viewModel::loadFines
                )
                is UiState.Error -> ErrorStateView(state.pesan.asString(), viewModel::loadFines)
                is UiState.Content -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(state.data, key = { it.idDenda }) { fine ->
                            KartuDenda(
                                fine = fine,
                                isAdmin = isAdmin,
                                isSubmitting = isSubmitting,
                                onPay = { fineToPay = fine },
                                onEdit = { fineToEdit = fine },
                                onDelete = { fineToDelete = fine }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var selectedLoan by remember(eligibleLoans) { mutableStateOf(eligibleLoans.firstOrNull()) }
        var loanMenuExpanded by remember { mutableStateOf(false) }
        var hariStr by remember { mutableStateOf("1") }
        var tarifStr by remember { mutableStateOf("1000") }
        var ket by remember { mutableStateOf("") }
        var errorRes by remember { mutableStateOf<Int?>(null) }

        val previewTotal = (hariStr.toIntOrNull() ?: 0) * (tarifStr.toDoubleOrNull() ?: 0.0)
        val selectedLoanLabel = selectedLoan?.let {
            stringResource(R.string.loan_option_format, it.kodePeminjaman, it.bukuJudul, it.anggotaNama)
        } ?: stringResource(R.string.placeholder_choose_loan)

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(stringResource(R.string.dialog_create_fine), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    if (eligibleLoans.isEmpty()) {
                        Text(
                            text = stringResource(R.string.empty_eligible_loans),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = loanMenuExpanded,
                            onExpandedChange = { loanMenuExpanded = !loanMenuExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedLoanLabel,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.label_select_loan_required)) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = loanMenuExpanded) },
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = loanMenuExpanded,
                                onDismissRequest = { loanMenuExpanded = false }
                            ) {
                                eligibleLoans.forEach { loan ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(
                                                    R.string.loan_option_format,
                                                    loan.kodePeminjaman,
                                                    loan.bukuJudul,
                                                    loan.anggotaNama
                                                )
                                            )
                                        },
                                        onClick = {
                                            selectedLoan = loan
                                            loanMenuExpanded = false
                                            errorRes = null
                                        }
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = hariStr,
                        onValueChange = { hariStr = InputFilter.digitsOnly(it, 4); errorRes = null },
                        label = { Text(stringResource(R.string.label_days_late)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tarifStr,
                        onValueChange = { tarifStr = InputFilter.digitsOnly(it, 7); errorRes = null },
                        label = { Text(stringResource(R.string.label_rate_per_day)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = stringResource(R.string.fine_preview_total, formatRupiah(previewTotal)),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = ket,
                        onValueChange = { ket = InputFilter.multiLineText(it, 250) },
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
                    enabled = !isSubmitting && eligibleLoans.isNotEmpty(),
                    onClick = {
                        val loan = selectedLoan
                        val hari = hariStr.toIntOrNull()
                        val tarif = tarifStr.toDoubleOrNull()
                        val total = if (hari != null && tarif != null) hari * tarif else null
                        when {
                            loan == null -> errorRes = R.string.err_choose_loan
                            hari == null || hari < 0 -> errorRes = R.string.err_days_late_invalid
                            tarif == null || tarif < 0 -> errorRes = R.string.err_rate_invalid
                            total == null || total > InputFilter.MAX_FINE_AMOUNT -> errorRes = R.string.err_fine_total_max
                            else -> viewModel.createFine(
                                DendaCreateRequest(loan.idPeminjaman, hari, tarif, null, ket.trim().ifEmpty { null })
                            ) { showCreateDialog = false }
                        }
                    }
                ) { Text(stringResource(if (isSubmitting) R.string.saving else R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    fineToEdit?.let { fine ->
        var hariStr by remember(fine) { mutableStateOf(fine.hariTerlambat.toString()) }
        var tarifStr by remember(fine) { mutableStateOf(fine.tarifPerHari.toInt().toString()) }
        var ket by remember(fine) { mutableStateOf(fine.keterangan ?: "") }
        var errorRes by remember { mutableStateOf<Int?>(null) }
        val previewTotal = (hariStr.toIntOrNull() ?: 0) * (tarifStr.toDoubleOrNull() ?: 0.0)

        AlertDialog(
            onDismissRequest = { fineToEdit = null },
            title = { Text(stringResource(R.string.dialog_edit_fine), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    OutlinedTextField(
                        value = hariStr,
                        onValueChange = { hariStr = InputFilter.digitsOnly(it, 4); errorRes = null },
                        label = { Text(stringResource(R.string.label_days_late)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tarifStr,
                        onValueChange = { tarifStr = InputFilter.digitsOnly(it, 7); errorRes = null },
                        label = { Text(stringResource(R.string.label_rate_per_day)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = stringResource(R.string.fine_preview_total, formatRupiah(previewTotal)),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = ket,
                        onValueChange = { ket = InputFilter.multiLineText(it, 250) },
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
                    enabled = !isSubmitting,
                    onClick = {
                        val hari = hariStr.toIntOrNull()
                        val tarif = tarifStr.toDoubleOrNull()
                        val total = if (hari != null && tarif != null) hari * tarif else null
                        when {
                            hari == null || hari < 0 || tarif == null || tarif < 0 ->
                                errorRes = R.string.err_fine_non_negative
                            total == null || total > InputFilter.MAX_FINE_AMOUNT ->
                                errorRes = R.string.err_fine_total_max
                            else -> viewModel.updateFine(
                                fine.idDenda,
                                DendaUpdateRequest(hari, tarif, null, ket.trim().ifEmpty { null })
                            ) { fineToEdit = null }
                        }
                    }
                ) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { fineToEdit = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    fineToPay?.let { fine ->
        val cashNote = stringResource(R.string.note_paid_cash)
        var tglBayar by remember(fine.idDenda) { mutableStateOf(InputFilter.todayIsoDate()) }
        var catatanBayar by remember(fine.idDenda) { mutableStateOf(cashNote) }

        AlertDialog(
            onDismissRequest = { fineToPay = null },
            title = { Text(stringResource(R.string.pay_fine_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    Text(stringResource(R.string.pay_fine_msg, fine.kodePeminjaman, formatRupiah(fine.totalDenda)))
                    LybrariaDatePickerField(
                        label = stringResource(R.string.label_paid_date),
                        selectedIsoDate = tglBayar,
                        onDateSelected = { tglBayar = it },
                        enabled = !isSubmitting
                    )
                    OutlinedTextField(
                        value = catatanBayar,
                        onValueChange = { catatanBayar = InputFilter.multiLineText(it, 250) },
                        label = { Text(stringResource(R.string.label_remarks_optional)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSubmitting,
                    onClick = {
                        viewModel.payFine(
                            fine.idDenda,
                            tanggalBayar = tglBayar,
                            keterangan = catatanBayar.trim().ifEmpty { null }
                        )
                        fineToPay = null
                    }
                ) { Text(stringResource(R.string.btn_mark_paid)) }
            },
            dismissButton = {
                TextButton(onClick = { fineToPay = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    fineToDelete?.let { fine ->
        DialogKonfirmasi(
            title = stringResource(R.string.delete_fine_title),
            message = stringResource(R.string.delete_fine_msg, fine.kodePeminjaman, formatRupiah(fine.totalDenda)),
            confirmText = stringResource(R.string.delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteFine(fine.idDenda)
                fineToDelete = null
            },
            onDismiss = { fineToDelete = null }
        )
    }
}

@Composable
private fun KartuDenda(
    fine: DataDenda,
    isAdmin: Boolean,
    isSubmitting: Boolean,
    onPay: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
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
                    text = fine.kodePeminjaman,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(fine.statusDenda)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(fine.bukuJudul, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (isAdmin) {
                Text(
                    text = stringResource(R.string.fine_member_line, fine.anggotaNama, fine.anggotaNim ?: dash),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.fine_calc_line, fine.hariTerlambat, formatRupiah(fine.tarifPerHari)),
                style = MaterialTheme.typography.bodySmall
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
                    style = MaterialTheme.typography.bodySmall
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
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    Button(onClick = onPay, enabled = !isSubmitting, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.btn_mark_paid))
                    }
                    IconButton(onClick = onEdit, enabled = !isSubmitting) {
                        Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.edit))
                    }
                    IconButton(onClick = onDelete, enabled = !isSubmitting) {
                        Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
