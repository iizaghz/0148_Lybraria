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
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.izaya.lybraria.R
import kotlinx.coroutines.launch

data class ItemAnggotaUi(
    val idAnggota: Int,
    val nim: String? = null,
    val namaLengkap: String,
    val email: String,
    val programStudi: String? = null,
    val noTelepon: String? = null,
    val statusAkun: String = "AKTIF",
    val jumlahPeminjamanAktif: Int = 0,
    val jumlahDendaBelumLunas: Int = 0
)

fun sampleAnggotaUi(): List<ItemAnggotaUi> = listOf(
    ItemAnggotaUi(
        idAnggota = 2,
        nim = "2300018148",
        namaLengkap = "Sukma Hawa Iza Ghazali",
        email = "mahasiswa@lybraria.ac.id",
        programStudi = "Teknologi Informasi",
        noTelepon = "081234567890",
        statusAkun = "AKTIF",
        jumlahPeminjamanAktif = 1,
        jumlahDendaBelumLunas = 1
    ),
    ItemAnggotaUi(
        idAnggota = 3,
        nim = "2300018152",
        namaLengkap = "Nadia Kusuma",
        email = "nadia.kusuma@lybraria.ac.id",
        programStudi = "Sistem Informasi",
        noTelepon = "081298765432",
        statusAkun = "AKTIF",
        jumlahPeminjamanAktif = 1,
        jumlahDendaBelumLunas = 0
    ),
    ItemAnggotaUi(
        idAnggota = 4,
        nim = "2200018099",
        namaLengkap = "Raka Saputra",
        email = "raka.saputra@lybraria.ac.id",
        programStudi = "Teknik Informatika",
        noTelepon = "081355551234",
        statusAkun = "NONAKTIF",
        jumlahPeminjamanAktif = 0,
        jumlahDendaBelumLunas = 0
    )
)

@Composable
fun HalamanAnggota() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val dash = stringResource(R.string.dash)

    val members = remember { mutableStateListOf<ItemAnggotaUi>().apply { addAll(sampleAnggotaUi()) } }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var memberToEdit by remember { mutableStateOf<ItemAnggotaUi?>(null) }
    var memberToDelete by remember { mutableStateOf<ItemAnggotaUi?>(null) }

    val filteredMembers = remember(members.toList(), searchQuery, statusFilter) {
        val q = searchQuery.trim()
        members.filter { member ->
            val matchStatus = statusFilter == null || member.statusAkun == statusFilter
            val matchQuery = q.isEmpty() ||
                (member.nim?.contains(q, ignoreCase = true) == true) ||
                member.namaLengkap.contains(q, ignoreCase = true) ||
                member.email.contains(q, ignoreCase = true) ||
                (member.programStudi?.contains(q, ignoreCase = true) == true)
            matchStatus && matchQuery
        }
    }

    Scaffold(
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
                onValueChange = { searchQuery = it },
                placeholder = stringResource(R.string.search_members_placeholder)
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
                        selected = statusFilter == "AKTIF",
                        onClick = { statusFilter = "AKTIF" },
                        label = { Text(stringResource(R.string.status_aktif)) }
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == "NONAKTIF",
                        onClick = { statusFilter = "NONAKTIF" },
                        label = { Text(stringResource(R.string.status_nonaktif)) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            if (filteredMembers.isEmpty()) {
                EmptyStateView(
                    message = stringResource(R.string.empty_members),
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
                    items(filteredMembers, key = { it.idAnggota }) { member ->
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
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row {
                                        IconButton(
                                            onClick = { memberToEdit = member },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                Icons.Outlined.Edit,
                                                contentDescription = stringResource(R.string.edit),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        if (member.statusAkun == "AKTIF") {
                                            IconButton(
                                                onClick = { memberToDelete = member },
                                                modifier = Modifier.size(36.dp)
                                            ) {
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

    if (showCreateDialog) {
        DialogTambahAnggota(
            onDismiss = { showCreateDialog = false },
            onSubmit = { created ->
                val nextId = (members.maxOfOrNull { it.idAnggota } ?: 0) + 1
                members.add(0, created.copy(idAnggota = nextId))
                showCreateDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.msg_member_created, created.namaLengkap)
                    )
                }
            }
        )
    }

    memberToEdit?.let { member ->
        DialogEditAnggota(
            member = member,
            onDismiss = { memberToEdit = null },
            onSubmit = { updated ->
                val idx = members.indexOfFirst { it.idAnggota == member.idAnggota }
                if (idx >= 0) {
                    members[idx] = updated
                }
                memberToEdit = null
                scope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.msg_member_updated, updated.namaLengkap)
                    )
                }
            }
        )
    }

    memberToDelete?.let { member ->
        DialogKonfirmasi(
            title = stringResource(R.string.delete_member_title),
            message = stringResource(R.string.delete_member_msg, member.namaLengkap, member.nim ?: dash),
            confirmText = stringResource(R.string.btn_deactivate),
            isDestructive = true,
            onConfirm = {
                val idx = members.indexOfFirst { it.idAnggota == member.idAnggota }
                if (idx >= 0) {
                    members[idx] = member.copy(statusAkun = "NONAKTIF")
                }
                memberToDelete = null
                scope.launch {
                    snackbarHostState.showSnackbar(context.getString(R.string.msg_member_deleted))
                }
            },
            onDismiss = { memberToDelete = null }
        )
    }
}

@Composable
private fun DialogTambahAnggota(
    onDismiss: () -> Unit,
    onSubmit: (ItemAnggotaUi) -> Unit
) {
    var nim by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var prodi by remember { mutableStateOf("") }
    var telepon by remember { mutableStateOf("") }
    var errorRes by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_add_member), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                OutlinedTextField(value = nim, onValueChange = { nim = it; errorRes = null }, label = { Text(stringResource(R.string.label_nim)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nama, onValueChange = { nama = it; errorRes = null }, label = { Text(stringResource(R.string.label_full_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it; errorRes = null }, label = { Text(stringResource(R.string.label_email)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = password, onValueChange = { password = it; errorRes = null }, label = { Text(stringResource(R.string.label_initial_password)) }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = prodi, onValueChange = { prodi = it }, label = { Text(stringResource(R.string.label_study_program)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = telepon, onValueChange = { telepon = it }, label = { Text(stringResource(R.string.label_phone)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                errorRes?.let { resId ->
                    Text(stringResource(resId), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        nim.isBlank() || nama.isBlank() || email.isBlank() || password.isBlank() ->
                            errorRes = R.string.err_member_required
                        password.length < 6 -> errorRes = R.string.err_password_min
                        else -> onSubmit(
                            ItemAnggotaUi(
                                idAnggota = 0,
                                nim = nim.trim(),
                                namaLengkap = nama.trim(),
                                email = email.trim(),
                                programStudi = prodi.trim().ifEmpty { null },
                                noTelepon = telepon.trim().ifEmpty { null },
                                statusAkun = "AKTIF"
                            )
                        )
                    }
                }
            ) {
                Text(stringResource(R.string.btn_register_member))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

@Composable
private fun DialogEditAnggota(
    member: ItemAnggotaUi,
    onDismiss: () -> Unit,
    onSubmit: (ItemAnggotaUi) -> Unit
) {
    var nim by remember { mutableStateOf(member.nim ?: "") }
    var nama by remember { mutableStateOf(member.namaLengkap) }
    var email by remember { mutableStateOf(member.email) }
    var prodi by remember { mutableStateOf(member.programStudi ?: "") }
    var telepon by remember { mutableStateOf(member.noTelepon ?: "") }
    var newPassword by remember { mutableStateOf("") }
    var statusAkun by remember { mutableStateOf(member.statusAkun) }
    var errorRes by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_edit_member), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                OutlinedTextField(value = nim, onValueChange = { nim = it; errorRes = null }, label = { Text(stringResource(R.string.label_nim)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nama, onValueChange = { nama = it; errorRes = null }, label = { Text(stringResource(R.string.label_full_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it; errorRes = null }, label = { Text(stringResource(R.string.label_email)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = prodi, onValueChange = { prodi = it }, label = { Text(stringResource(R.string.label_study_program)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = telepon, onValueChange = { telepon = it }, label = { Text(stringResource(R.string.label_phone)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = newPassword, onValueChange = { newPassword = it; errorRes = null }, label = { Text(stringResource(R.string.label_reset_password)) }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())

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
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        nim.isBlank() || nama.isBlank() || email.isBlank() ->
                            errorRes = R.string.err_member_edit_required
                        newPassword.isNotEmpty() && newPassword.length < 6 ->
                            errorRes = R.string.err_password_min
                        else -> onSubmit(
                            member.copy(
                                nim = nim.trim(),
                                namaLengkap = nama.trim(),
                                email = email.trim(),
                                programStudi = prodi.trim().ifEmpty { null },
                                noTelepon = telepon.trim().ifEmpty { null },
                                statusAkun = statusAkun
                            )
                        )
                    }
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
