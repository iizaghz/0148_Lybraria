package com.izaya.lybraria.uicontroller.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.izaya.lybraria.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanMasterAdmin() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabResIds = listOf(R.string.tab_books, R.string.tab_categories, R.string.tab_members)

    Scaffold(
        topBar = {
            Column {
                LybrariaTopAppBar(title = stringResource(R.string.title_master_data))
                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    tabResIds.forEachIndexed { index, titleRes ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(stringResource(titleRes), fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HalamanBuku(isAdmin = true, showTopBar = false)
                1 -> HalamanKategori()
                2 -> HalamanAnggota()
            }
        }
    }
}
