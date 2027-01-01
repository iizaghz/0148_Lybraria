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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.AnggotaCreateRequest
import com.izaya.lybraria.modeldata.AnggotaUpdateRequest
import com.izaya.lybraria.modeldata.DataAnggota
import com.izaya.lybraria.uicontroller.viewmodel.AnggotaViewModel
import com.izaya.lybraria.uicontroller.viewmodel.PenyediaViewModel

@Composable
fun HalamanAnggota(
    viewModel: AnggotaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val membersState by viewModel.membersState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val totalCount by viewModel.totalCount.collectAsStateWithLifecycle()
    val statusCounts by viewModel.statusCounts.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val feedbackText = feedback?.asString()
    val dash = stringResource(R.string.dash)

    val snackbarHostState = remember { SnackbarHostState() }
    var showCreateDialog by remember { mutableStateOf(false) }
    var memberToEdit by remember { mutableStateOf<DataAnggota?>(null) }
    var memberToDelete by remember { mutableStateOf<DataAnggota?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadMembers()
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
                Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.add_member))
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
                placeholder = stringResource(R.string.search_members_placeholder)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                item {
                    FilterChip(
                        selected = statusFilter == null,
                        onClick = { viewModel.onStatusFilterChange(null) },
                        label = {
                            Text(
                                stringResource(
                                    R.string.filter_with_count,
                                    stringResource(R.string.all),
                                    totalCount
                                )
                            )
                        }
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == "AKTIF",
                        onClick = { viewModel.onStatusFilterChange("AKTIF") },
                        label = {
                            Text(
                                stringResource(
                                    R.string.filter_with_count,
                                    stringResource(R.string.status_aktif),
                                    statusCounts["AKTIF"] ?: 0
                                )
                            )
                        }
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == "NONAKTIF",
                        onClick = { viewModel.onStatusFilterChange("NONAKTIF") },
                        label = {
                            Text(
                                stringResource(
                                    R.string.filter_with_count,
                                    stringResource(R.string.status_nonaktif),
                                    statusCounts["NONAKTIF"] ?: 0
                                )
                            )
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            LybrariaPullToRefreshBox(
                isLoading = membersState is UiState.Loading,
                onRefresh = viewModel::loadMembers,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (val state = membersState) {
                    is UiState.Loading -> LoadingStateView(stringResource(R.string.loading_members))
                    is UiState.Empty -> EmptyStateView(message = state.pesan.asString())
                    is UiState.Error -> ErrorStateView(state.pesan.asString(), viewModel::loadMembers)
                    is UiState.Content -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                        items(state.data, key = { it.idAnggota }) { member ->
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
                                            text = stringResource(R.string.member_nim_line, member.nim ?: dash),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        StatusBadge(member.statusAkun)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val resources = LocalContext.current.resources
                                    val fakultasLabel = remember(resources, member.programStudi) {
                                        KatalogAkademik.cariFakultasDariProdi(resources, member.programStudi)
                                    }
                                    Text(
                                        text = member.namaLengkap,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.member_email_prodi_line,
                                            member.email,
                                            member.programStudi ?: dash
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (!fakultasLabel.isNullOrBlank()) {
                                        Text(
                                            text = fakultasLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.member_obligation_line,
                                                member.jumlahPeminjamanAktif,
                                                member.jumlahDendaBelumLunas
                                            ),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Row {
                                            IconButton(onClick = { memberToEdit = member }, modifier = Modifier.size(36.dp)) {
                                                Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.edit), modifier = Modifier.size(20.dp))
                                            }
                                            if (member.statusAkun == "AKTIF") {
                                                IconButton(onClick = { memberToDelete = member }, modifier = Modifier.size(36.dp)) {
                                                    Icon(
                                                        Icons.Outlined.Delete,
                                                        contentDescription = stringResource(R.string.btn_deactivate),
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(20.dp)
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
            }
        }
    }

    if (showCreateDialog) {
        DialogTambahAnggota(
            isSubmitting = isSubmitting,
            onDismiss = { showCreateDialog = false },
            onSubmit = { req -> viewModel.createMember(req) { showCreateDialog = false } }
        )
    }

    memberToEdit?.let { member ->
        DialogEditAnggota(
            member = member,
            isSubmitting = isSubmitting,
            onDismiss = { memberToEdit = null },
            onSubmit = { req -> viewModel.updateMember(member.idAnggota, req) { memberToEdit = null } }
        )
    }

    memberToDelete?.let { member ->
        DialogKonfirmasi(
            title = stringResource(R.string.delete_member_title),
            message = stringResource(R.string.delete_member_msg, member.namaLengkap, member.nim ?: dash),
            confirmText = stringResource(R.string.btn_deactivate),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteMember(member.idAnggota)
                memberToDelete = null
            },
            onDismiss = { memberToDelete = null }
        )
    }
}

@Composable
private fun DialogTambahAnggota(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AnggotaCreateRequest) -> Unit
) {
    var nim by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var fakultas by remember { mutableStateOf("") }
    var prodi by remember { mutableStateOf("") }
    var telepon by remember { mutableStateOf("") }
    var errorRes by remember { mutableStateOf<Int?>(null) }

    val isRequiredFilled = nim.length == 11 &&
        nama.isNotBlank() &&
        email.isNotBlank() &&
        password.isNotBlank() &&
        fakultas.isNotBlank() &&
        prodi.isNotBlank()

    LybrariaFormDialog(
        title = stringResource(R.string.dialog_add_member),
        onDismiss = onDismiss,
        confirmButton = {
            Button(
                enabled = !isSubmitting && isRequiredFilled,
                onClick = {
                    val cleanNama = InputFilter.normalizeSpaces(nama)
                    val cleanEmail = email.trim()
                    val cleanProdi = prodi.trim().ifEmpty { null }
                    val cleanTelp = telepon.trim().ifEmpty { null }
                    when {
                        nim.isBlank() || cleanNama.isEmpty() || cleanEmail.isEmpty() || password.isBlank() || fakultas.isBlank() || cleanProdi == null ->
                            errorRes = R.string.err_member_required
                        nim.length != 11 -> errorRes = R.string.err_nim_digits_only
                        !InputFilter.isPureLettersAndSpaces(cleanNama) -> errorRes = R.string.err_name_letters_only
                        !InputFilter.isValidEmail(cleanEmail) -> errorRes = R.string.err_email_invalid
                        password.length < 6 -> errorRes = R.string.err_password_min
                        password.length > 72 -> errorRes = R.string.err_password_max
                        cleanTelp != null && cleanTelp.length !in 8..15 -> errorRes = R.string.err_phone_invalid
                        else -> onSubmit(
                            AnggotaCreateRequest(
                                nim = nim.trim(),
                                namaLengkap = cleanNama,
                                email = cleanEmail,
                                password = password,
                                programStudi = cleanProdi,
                                noTelepon = cleanTelp
                            )
                        )
                    }
                }
            ) {
                Text(stringResource(if (isSubmitting) R.string.saving else R.string.btn_register_member))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    ) {
        OutlinedTextField(
            value = nim,
            onValueChange = { nim = InputFilter.digitsOnly(it, 11); errorRes = null },
            label = { Text(stringResource(R.string.label_nim)) },
            supportingText = { Text(stringResource(R.string.nim_counter, nim.length)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = nama,
            onValueChange = { nama = InputFilter.lettersAndSpacesOnly(it, 150); errorRes = null },
            label = { Text(stringResource(R.string.label_full_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = InputFilter.noWhitespace(it, 150); errorRes = null },
            label = { Text(stringResource(R.string.label_email)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = InputFilter.singleLineText(it, 72); errorRes = null },
            label = { Text(stringResource(R.string.label_initial_password)) },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = stringResource(if (passwordVisible) R.string.hide_password else R.string.show_password)
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        FakultasProdiDropdowns(
            selectedFakultas = fakultas,
            selectedProdi = prodi,
            onFakultasSelected = { chosenFakultas, autoProdi ->
                fakultas = chosenFakultas
                prodi = autoProdi
                errorRes = null
            },
            onProdiSelected = {
                prodi = it
                errorRes = null
            },
            enabled = !isSubmitting
        )
        OutlinedTextField(
            value = telepon,
            onValueChange = { telepon = InputFilter.digitsOnly(it, 15); errorRes = null },
            label = { Text(stringResource(R.string.label_phone)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        errorRes?.let { resId ->
            Text(stringResource(resId), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun DialogEditAnggota(
    member: DataAnggota,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AnggotaUpdateRequest) -> Unit
) {
    val resources = LocalContext.current.resources
    val initialFakultas = remember(resources, member.programStudi) {
        KatalogAkademik.cariFakultasDariProdi(resources, member.programStudi) ?: ""
    }
    var nim by remember { mutableStateOf(member.nim ?: "") }
    var nama by remember { mutableStateOf(member.namaLengkap) }
    var email by remember { mutableStateOf(member.email) }
    var fakultas by remember { mutableStateOf(initialFakultas) }
    var prodi by remember { mutableStateOf(member.programStudi ?: "") }
    var telepon by remember { mutableStateOf(member.noTelepon ?: "") }
    var newPassword by remember { mutableStateOf("") }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var statusAkun by remember { mutableStateOf(member.statusAkun) }
    var errorRes by remember { mutableStateOf<Int?>(null) }

    val isRequiredFilled = nim.length == 11 &&
        nama.isNotBlank() &&
        email.isNotBlank() &&
        (fakultas.isBlank() || prodi.isNotBlank())
    val hasChanges = nim.trim() != (member.nim ?: "") ||
        InputFilter.normalizeSpaces(nama) != member.namaLengkap ||
        email.trim() != member.email ||
        prodi.trim() != (member.programStudi ?: "") ||
        telepon.trim() != (member.noTelepon ?: "") ||
        newPassword.isNotEmpty() ||
        statusAkun != member.statusAkun

    LybrariaFormDialog(
        title = stringResource(R.string.dialog_edit_member),
        onDismiss = onDismiss,
        confirmButton = {
            Button(
                enabled = !isSubmitting && isRequiredFilled && hasChanges,
                onClick = {
                    val cleanNama = InputFilter.normalizeSpaces(nama)
                    val cleanEmail = email.trim()
                    val cleanProdi = prodi.trim().ifEmpty { null }
                    val cleanTelp = telepon.trim().ifEmpty { null }
                    when {
                        nim.isBlank() || cleanNama.isEmpty() || cleanEmail.isEmpty() ->
                            errorRes = R.string.err_member_edit_required
                        fakultas.isNotBlank() && cleanProdi == null ->
                            errorRes = R.string.err_faculty_prodi_required
                        nim.length != 11 -> errorRes = R.string.err_nim_digits_only
                        !InputFilter.isPureLettersAndSpaces(cleanNama) -> errorRes = R.string.err_name_letters_only
                        !InputFilter.isValidEmail(cleanEmail) -> errorRes = R.string.err_email_invalid
                        newPassword.isNotEmpty() && newPassword.length < 6 -> errorRes = R.string.err_password_min
                        newPassword.length > 72 -> errorRes = R.string.err_password_max
                        cleanTelp != null && cleanTelp.length !in 8..15 -> errorRes = R.string.err_phone_invalid
                        else -> onSubmit(
                            AnggotaUpdateRequest(
                                nim = nim.trim(),
                                namaLengkap = cleanNama,
                                email = cleanEmail,
                                password = newPassword.ifEmpty { null },
                                programStudi = cleanProdi,
                                noTelepon = cleanTelp,
                                statusAkun = statusAkun
                            )
                        )
                    }
                }
            ) {
                Text(stringResource(if (isSubmitting) R.string.saving else R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    ) {
        OutlinedTextField(
            value = nim,
            onValueChange = { nim = InputFilter.digitsOnly(it, 11); errorRes = null },
            label = { Text(stringResource(R.string.label_nim)) },
            supportingText = { Text(stringResource(R.string.nim_counter, nim.length)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = nama,
            onValueChange = { nama = InputFilter.lettersAndSpacesOnly(it, 150); errorRes = null },
            label = { Text(stringResource(R.string.label_full_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = InputFilter.noWhitespace(it, 150); errorRes = null },
            label = { Text(stringResource(R.string.label_email)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        FakultasProdiDropdowns(
            selectedFakultas = fakultas,
            selectedProdi = prodi,
            onFakultasSelected = { chosenFakultas, autoProdi ->
                fakultas = chosenFakultas
                prodi = autoProdi
                errorRes = null
            },
            onProdiSelected = {
                prodi = it
                errorRes = null
            },
            enabled = !isSubmitting
        )
        OutlinedTextField(
            value = telepon,
            onValueChange = { telepon = InputFilter.digitsOnly(it, 15); errorRes = null },
            label = { Text(stringResource(R.string.label_phone)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = InputFilter.singleLineText(it, 72); errorRes = null },
            label = { Text(stringResource(R.string.label_reset_password)) },
            trailingIcon = {
                IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                    Icon(
                        imageVector = if (newPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = stringResource(if (newPasswordVisible) R.string.hide_password else R.string.show_password)
                    )
                }
            },
            visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
            FilterChip(
                selected = statusAkun == "AKTIF",
                onClick = { statusAkun = "AKTIF" },
                label = { Text(stringResource(R.string.status_aktif)) }
            )
            FilterChip(
                selected = statusAkun == "NONAKTIF",
                onClick = { statusAkun = "NONAKTIF" },
                label = { Text(stringResource(R.string.status_nonaktif)) }
            )
        }
        errorRes?.let { resId ->
            Text(stringResource(resId), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}
