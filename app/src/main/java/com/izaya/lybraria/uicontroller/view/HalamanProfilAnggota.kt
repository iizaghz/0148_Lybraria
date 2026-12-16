package com.izaya.lybraria.uicontroller.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.izaya.lybraria.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanProfilAnggota(
    user: ItemAnggotaUi = sampleAnggotaUi().first(),
    onLogout: () -> Unit = {}
) {
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            LybrariaTopAppBar(title = stringResource(R.string.title_profile))
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            IsiProfil(
                user = user,
                onLogoutClick = { showLogoutConfirm = true }
            )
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
                onLogout()
            },
            onDismiss = { showLogoutConfirm = false }
        )
    }
}

@Composable
private fun IsiProfil(
    user: ItemAnggotaUi,
    onLogoutClick: () -> Unit
) {
    val dash = stringResource(R.string.dash)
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

        Button(
            onClick = onLogoutClick,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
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
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
