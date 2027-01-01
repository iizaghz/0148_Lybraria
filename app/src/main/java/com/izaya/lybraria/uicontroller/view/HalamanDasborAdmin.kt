package com.izaya.lybraria.uicontroller.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.izaya.lybraria.R
import com.izaya.lybraria.modeldata.DataAnggota
import com.izaya.lybraria.modeldata.DataRingkasanDasbor
import com.izaya.lybraria.ui.theme.*
import com.izaya.lybraria.uicontroller.viewmodel.DashboardViewModel
import com.izaya.lybraria.uicontroller.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDasborAdmin(
    currentUser: DataAnggota?,
    viewModel: DashboardViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    val pesanText = pesan?.asString()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadSummary()
    }

    LaunchedEffect(pesanText) {
        pesanText?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearPesan()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.title_dashboard), fontWeight = FontWeight.Bold)
                        Text(
                            text = currentUser?.namaLengkap ?: stringResource(R.string.role_librarian_default),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showLogoutConfirm = true }) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = stringResource(R.string.logout))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LybrariaPullToRefreshBox(
            isLoading = uiState is UiState.Loading,
            onRefresh = viewModel::loadSummary,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is UiState.Loading -> LoadingStateView(stringResource(R.string.loading_dashboard))
                is UiState.Error -> ErrorStateView(state.pesan.asString(), onRetry = viewModel::loadSummary)
                is UiState.Empty -> EmptyStateView(state.pesan.asString())
                is UiState.Content -> IsiDasbor(
                    summary = state.data,
                    onExportTxt = { viewModel.exportSummary("txt") },
                    onExportJson = { viewModel.exportSummary("json") }
                )
            }
        }
    }

    if (showLogoutConfirm) {
        DialogKonfirmasi(
            title = stringResource(R.string.logout_confirm_title),
            message = stringResource(R.string.logout_confirm_admin_msg),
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
private fun IsiDasbor(
    summary: DataRingkasanDasbor,
    onExportTxt: () -> Unit,
    onExportJson: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.section_operational_summary),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KartuStatistik(
                title = stringResource(R.string.stat_active_books),
                value = summary.totalBukuAktif.toString(),
                subtitle = stringResource(R.string.stat_copies_available, summary.totalEksemplarTersedia),
                icon = Icons.AutoMirrored.Outlined.MenuBook,
                containerColor = NavyContainer,
                accentColor = NavyPrimary,
                modifier = Modifier.weight(1f)
            )
            KartuStatistik(
                title = stringResource(R.string.stat_active_members),
                value = summary.totalAnggotaAktif.toString(),
                subtitle = stringResource(R.string.stat_inactive_members, summary.totalAnggotaNonaktif),
                icon = Icons.Outlined.People,
                containerColor = StatusGreenBg,
                accentColor = StatusGreenText,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KartuStatistik(
                title = stringResource(R.string.stat_pending_loans),
                value = summary.peminjamanDiajukan.toString(),
                subtitle = stringResource(R.string.stat_pending_subtitle),
                icon = Icons.Outlined.PendingActions,
                containerColor = StatusAmberBg,
                accentColor = StatusAmberText,
                modifier = Modifier.weight(1f)
            )
            KartuStatistik(
                title = stringResource(R.string.stat_borrowed_loans),
                value = summary.peminjamanDipinjam.toString(),
                subtitle = stringResource(R.string.stat_overdue_subtitle, summary.peminjamanTerlambat),
                icon = Icons.Outlined.SyncAlt,
                containerColor = StatusBlueBg,
                accentColor = StatusBlueText,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KartuStatistik(
                title = stringResource(R.string.stat_categories),
                value = summary.totalKategori.toString(),
                subtitle = stringResource(R.string.stat_categories_subtitle),
                icon = Icons.Outlined.Category,
                containerColor = TealContainer,
                accentColor = TealTertiary,
                modifier = Modifier.weight(1f)
            )
            KartuStatistik(
                title = stringResource(R.string.stat_unpaid_fines),
                value = summary.dendaBelumLunasCount.toString(),
                subtitle = formatRupiah(summary.dendaBelumLunasNominal),
                icon = Icons.Outlined.Payments,
                containerColor = StatusRedBg,
                accentColor = StatusRedText,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))) {
                Text(
                    text = stringResource(R.string.section_offline_report),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.offline_report_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(onClick = onExportTxt, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.save_txt))
                    }
                    OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.save_json))
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuStatistik(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(color = containerColor, shape = RoundedCornerShape(10.dp)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.padding_small))
                        .size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
