package com.izaya.lybraria.uicontroller.route

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.izaya.lybraria.AplikasiLybraria
import com.izaya.lybraria.modeldata.DataAnggota
import com.izaya.lybraria.uicontroller.view.*

private data class ItemNavigasi(
    val destinasi: DestinasiNavigasi,
    val icon: ImageVector
)

@Composable
fun LybrariaApp(modifier: Modifier = Modifier) {
    val aplikasi = LocalContext.current.applicationContext as AplikasiLybraria
    val sessionState by aplikasi.container.sessionManager.sessionState.collectAsStateWithLifecycle()

    if (!sessionState.isLoggedIn || sessionState.user == null) {
        HalamanLogin()
    } else {
        val user = sessionState.user!!
        if (user.role.equals("ADMIN", ignoreCase = true)) {
            HostNavigasiAdmin(currentUser = user, modifier = modifier)
        } else {
            HostNavigasiAnggota(modifier = modifier)
        }
    }
}

@Composable
fun HostNavigasiAdmin(
    currentUser: DataAnggota,
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val menuTabs = listOf(
        ItemNavigasi(DestinasiDasborAdmin, Icons.Outlined.Dashboard),
        ItemNavigasi(DestinasiMasterAdmin, Icons.AutoMirrored.Outlined.LibraryBooks),
        ItemNavigasi(DestinasiSirkulasiAdmin, Icons.Outlined.SyncAlt),
        ItemNavigasi(DestinasiDendaAdmin, Icons.Outlined.Payments),
        ItemNavigasi(DestinasiArsipAdmin, Icons.Outlined.FolderOpen)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                menuTabs.forEach { item ->
                    val label = stringResource(item.destinasi.titleRes)
                    NavigationBarItem(
                        selected = currentRoute == item.destinasi.route,
                        onClick = {
                            navController.navigate(item.destinasi.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DestinasiDasborAdmin.route,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(DestinasiDasborAdmin.route) {
                HalamanDasborAdmin(currentUser = currentUser)
            }
            composable(DestinasiMasterAdmin.route) {
                HalamanMasterAdmin()
            }
            composable(DestinasiSirkulasiAdmin.route) {
                HalamanPeminjaman(isAdmin = true)
            }
            composable(DestinasiDendaAdmin.route) {
                HalamanDenda(isAdmin = true)
            }
            composable(DestinasiArsipAdmin.route) {
                HalamanArsipLokal()
            }
        }
    }
}

@Composable
fun HostNavigasiAnggota(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val menuTabs = listOf(
        ItemNavigasi(DestinasiKatalogAnggota, Icons.AutoMirrored.Outlined.MenuBook),
        ItemNavigasi(DestinasiPinjamAnggota, Icons.Outlined.History),
        ItemNavigasi(DestinasiDendaAnggota, Icons.Outlined.Payments),
        ItemNavigasi(DestinasiArsipAnggota, Icons.Outlined.FolderOpen),
        ItemNavigasi(DestinasiProfilAnggota, Icons.Outlined.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                menuTabs.forEach { item ->
                    val label = stringResource(item.destinasi.titleRes)
                    NavigationBarItem(
                        selected = currentRoute == item.destinasi.route,
                        onClick = {
                            navController.navigate(item.destinasi.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DestinasiKatalogAnggota.route,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(DestinasiKatalogAnggota.route) {
                HalamanBuku(isAdmin = false, showTopBar = true)
            }
            composable(DestinasiPinjamAnggota.route) {
                HalamanPeminjaman(isAdmin = false)
            }
            composable(DestinasiDendaAnggota.route) {
                HalamanDenda(isAdmin = false)
            }
            composable(DestinasiArsipAnggota.route) {
                HalamanArsipLokal()
            }
            composable(DestinasiProfilAnggota.route) {
                HalamanProfilAnggota()
            }
        }
    }
}
