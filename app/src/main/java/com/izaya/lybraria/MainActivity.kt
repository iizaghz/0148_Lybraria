package com.izaya.lybraria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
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
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.izaya.lybraria.ui.theme.LybrariaTheme
import com.izaya.lybraria.uicontroller.route.DestinasiDasborAdmin
import com.izaya.lybraria.uicontroller.route.DestinasiLogin
import com.izaya.lybraria.uicontroller.route.DestinasiMasterAdmin
import com.izaya.lybraria.uicontroller.view.HalamanDasborAdmin
import com.izaya.lybraria.uicontroller.view.HalamanLogin
import com.izaya.lybraria.uicontroller.view.HalamanMasterAdmin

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

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute == DestinasiDasborAdmin.route || currentRoute == DestinasiMasterAdmin.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == DestinasiDasborAdmin.route,
                        onClick = {
                            navController.navigate(DestinasiDasborAdmin.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Outlined.Dashboard, contentDescription = null) },
                        label = { Text(stringResource(DestinasiDasborAdmin.titleRes)) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == DestinasiMasterAdmin.route,
                        onClick = {
                            navController.navigate(DestinasiMasterAdmin.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Outlined.Inventory2, contentDescription = null) },
                        label = { Text(stringResource(DestinasiMasterAdmin.titleRes)) }
                    )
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
                            loggedInIdentifier = identifier
                            navController.navigate(DestinasiDasborAdmin.route) {
                                popUpTo(DestinasiLogin.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(DestinasiDasborAdmin.route) {
                    HalamanDasborAdmin(
                        namaPetugas = loggedInIdentifier,
                        onLogout = {
                            loggedInIdentifier = null
                            navController.navigate(DestinasiLogin.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
                composable(DestinasiMasterAdmin.route) {
                    HalamanMasterAdmin()
                }
            }
        }
    }
}
