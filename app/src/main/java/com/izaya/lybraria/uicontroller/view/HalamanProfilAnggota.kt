package com.izaya.lybraria.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.DataAnggota
import com.izaya.lybraria.uicontroller.viewmodel.AnggotaViewModel
import com.izaya.lybraria.uicontroller.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanProfilAnggota(
    viewModel: AnggotaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            LybrariaTopAppBar(title = stringResource(R.string.title_profile))
        }
    ) { innerPadding ->
        LybrariaPullToRefreshBox(
            isLoading = profileState is UiState.Loading,
            onRefresh = viewModel::loadProfile,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = profileState) {
                is UiState.Loading -> LoadingStateView(stringResource(R.string.loading_profile))
                is UiState.Error -> ErrorStateView(state.pesan.asString(), onRetry = viewModel::loadProfile)
                is UiState.Empty -> EmptyStateView(state.pesan.asString())
                is UiState.Content -> IsiProfil(
                    user = state.data,
                    onLogoutClick = { showLogoutConfirm = true }
                )
            }
        }
    }

    if (showLogoutConfirm) {
        DialogKonfirmasi(
            title = stringResource(R.string.logout_confirm_title),
            message = stringResource(R.string.logout_confirm_member_msg),
            confirmText = stringResource(R.string.logout),
            isDestructive = true,
            onConfirm = {
                showLogoutConfirm = false
                viewModel.logout()
            },
            onDismiss = { showLogoutConfirm = false }
        )
    }
}

@Composable
private fun IsiProfil(
    user: DataAnggota,
    onLogoutClick: () -> Unit
) {
    val dash = stringResource(R.string.dash)
    val resources = LocalContext.current.resources
    val fakultasLabel = remember(resources, user.programStudi) {
        KatalogAkademik.cariFakultasDariProdi(resources, user.programStudi)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                modifier = Modifier.size(46.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = user.namaLengkap,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        StatusBadge(user.statusAkun)

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_large)))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BarisProfil(stringResource(R.string.profile_nim), user.nim ?: dash)
                HorizontalDivider()
                BarisProfil(stringResource(R.string.profile_email), user.email)
                HorizontalDivider()
                BarisProfil(stringResource(R.string.profile_faculty), fakultasLabel ?: dash)
                HorizontalDivider()
                BarisProfil(stringResource(R.string.profile_prodi), user.programStudi ?: dash)
                HorizontalDivider()
                BarisProfil(stringResource(R.string.profile_phone), user.noTelepon ?: dash)
                HorizontalDivider()
                BarisProfil(
                    stringResource(R.string.profile_active_loans),
                    stringResource(R.string.profile_active_loans_val, user.jumlahPeminjamanAktif)
                )
                HorizontalDivider()
                BarisProfil(
                    stringResource(R.string.profile_unpaid_fines),
                    stringResource(R.string.profile_unpaid_fines_val, user.jumlahDendaBelumLunas)
                )
            }
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_large)))

        OutlinedButton(
            onClick = onLogoutClick,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
            Text(stringResource(R.string.logout_full), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun BarisProfil(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
