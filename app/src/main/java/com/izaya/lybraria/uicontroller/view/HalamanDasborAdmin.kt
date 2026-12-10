package com.izaya.lybraria.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.izaya.lybraria.R
import com.izaya.lybraria.ui.theme.NavyContainer
import com.izaya.lybraria.ui.theme.NavyPrimary
import com.izaya.lybraria.ui.theme.StatusAmberBg
import com.izaya.lybraria.ui.theme.StatusAmberText
import com.izaya.lybraria.ui.theme.StatusBlueBg
import com.izaya.lybraria.ui.theme.StatusBlueText
import com.izaya.lybraria.ui.theme.StatusGreenBg
import com.izaya.lybraria.ui.theme.StatusGreenText
import com.izaya.lybraria.ui.theme.StatusRedBg
import com.izaya.lybraria.ui.theme.StatusRedText
import com.izaya.lybraria.ui.theme.TealContainer
import com.izaya.lybraria.ui.theme.TealTertiary
import kotlinx.coroutines.launch

data class RingkasanDasborUi(
    val totalBukuAktif: Int = 3,
    val totalEksemplarTersedia: Int = 14,
    val totalKategori: Int = 4,
    val totalAnggotaAktif: Int = 12,
    val totalAnggotaNonaktif: Int = 1,
    val peminjamanDiajukan: Int = 2,
    val peminjamanDipinjam: Int = 5,
    val peminjamanTerlambat: Int = 1,
    val dendaBelumLunasCount: Int = 1,
    val dendaBelumLunasNominal: Double = 3000.0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDasborAdmin(
    namaPetugas: String? = null,
    summary: RingkasanDasborUi = RingkasanDasborUi(),
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.title_dashboard), fontWeight = FontWeight.Bold)
                        Text(
                            text = namaPetugas?.takeIf { it.isNotBlank() }
                                ?: stringResource(R.string.role_librarian_default),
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                        FilledTonalButton(
                            onClick = {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        context.getString(R.string.msg_summary_archived, "dasbor_lybraria.txt")
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.save_txt))
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        context.getString(R.string.msg_summary_archived, "dasbor_lybraria.json")
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.save_json))
                        }
                    }
                }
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
                onLogout()
            },
            onDismiss = { showLogoutConfirm = false }
        )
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
