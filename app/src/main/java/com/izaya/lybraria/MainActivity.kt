package com.izaya.lybraria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.izaya.lybraria.ui.theme.LybrariaTheme
import com.izaya.lybraria.uicontroller.route.DestinasiArsipAdmin
import com.izaya.lybraria.uicontroller.route.DestinasiArsipAnggota
import com.izaya.lybraria.uicontroller.route.DestinasiDasborAdmin
import com.izaya.lybraria.uicontroller.route.DestinasiDendaAdmin
import com.izaya.lybraria.uicontroller.route.DestinasiDendaAnggota
import com.izaya.lybraria.uicontroller.route.DestinasiKatalogAnggota
import com.izaya.lybraria.uicontroller.route.DestinasiLogin
import com.izaya.lybraria.uicontroller.route.DestinasiMasterAdmin
import com.izaya.lybraria.uicontroller.route.DestinasiNavigasi
import com.izaya.lybraria.uicontroller.route.DestinasiPinjamAnggota
import com.izaya.lybraria.uicontroller.route.DestinasiProfilAnggota
import com.izaya.lybraria.uicontroller.route.DestinasiSirkulasiAdmin
import com.izaya.lybraria.uicontroller.view.HalamanArsipLokal
import com.izaya.lybraria.uicontroller.view.HalamanBuku
import com.izaya.lybraria.uicontroller.view.HalamanDasborAdmin
import com.izaya.lybraria.uicontroller.view.HalamanDenda
import com.izaya.lybraria.uicontroller.view.HalamanLogin
import com.izaya.lybraria.uicontroller.view.HalamanMasterAdmin
import com.izaya.lybraria.uicontroller.view.HalamanPeminjaman
import com.izaya.lybraria.uicontroller.view.HalamanProfilAnggota

private data class PreviewNavItem(
    val destinasi: DestinasiNavigasi,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LybrariaTheme {
                LybrariaPreviewHost()
            }
        }
    }
}

@Composable
private fun LybrariaPreviewHost() {
    val navController = rememberNavController()
    var loggedInIdentifier by remember { mutableStateOf<String?>(null) }
    var isAdminSession by remember { mutableStateOf(false) }

    val adminItems = remember {
        listOf(
            PreviewNavItem(DestinasiDasborAdmin, Icons.Outlined.Dashboard),
            PreviewNavItem(DestinasiMasterAdmin, Icons.Outlined.Inventory2),
            PreviewNavItem(DestinasiSirkulasiAdmin, Icons.Outlined.SyncAlt),
            PreviewNavItem(DestinasiDendaAdmin, Icons.Outlined.Payments),
            PreviewNavItem(DestinasiArsipAdmin, Icons.Outlined.Folder)
        )
    }
    val memberItems = remember {
        listOf(
            PreviewNavItem(DestinasiKatalogAnggota, Icons.AutoMirrored.Outlined.MenuBook),
            PreviewNavItem(DestinasiPinjamAnggota, Icons.Outlined.SyncAlt),
            PreviewNavItem(DestinasiDendaAnggota, Icons.Outlined.Payments),
            PreviewNavItem(DestinasiArsipAnggota, Icons.Outlined.Folder),
            PreviewNavItem(DestinasiProfilAnggota, Icons.Outlined.Person)
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val activeItems = if (isAdminSession) adminItems else memberItems
    val showBottomBar = loggedInIdentifier != null && currentRoute != DestinasiLogin.route

    val handleLogout: () -> Unit = {
        loggedInIdentifier = null
        isAdminSession = false
        navController.navigate(DestinasiLogin.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    activeItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.destinasi.route,
                            onClick = {
                                navController.navigate(item.destinasi.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(item.destinasi.titleRes), maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = DestinasiLogin.route
            ) {
                composable(DestinasiLogin.route) {
                    HalamanLogin(
                        onLoginSuccess = { identifier ->
                            val admin = identifier.contains("admin", ignoreCase = true)
                            loggedInIdentifier = identifier
                            isAdminSession = admin
                            val target = if (admin) DestinasiDasborAdmin.route else DestinasiKatalogAnggota.route
                            navController.navigate(target) {
                                popUpTo(DestinasiLogin.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(DestinasiDasborAdmin.route) {
                    HalamanDasborAdmin(
                        namaPetugas = loggedInIdentifier,
                        onLogout = handleLogout
                    )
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
                composable(DestinasiKatalogAnggota.route) {
                    HalamanBuku(isAdmin = false)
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
                    HalamanProfilAnggota(onLogout = handleLogout)
                }
            }
        }
    }
}
