package com.davenieljessondjiwandana.vp_alp_android.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.BerandaScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.DaftarHargaScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.KeranjangScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.RiwayatScreen

private val Hijau = Color(0xFF2E7D32)
private val Krem = Color(0xFFFAFBF7)
private val Abu = Color(0xFF5F6B5F)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentPath = backStackEntry?.destination?.route

    Scaffold(
        containerColor = Krem,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                bottomRoutes.forEach { route ->
                    NavigationBarItem(
                        selected = currentPath == route.path,
                        onClick = {
                            navController.navigate(route.path) {
                                popUpTo(Route.Beranda.path) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(route.icon, contentDescription = route.label) },
                        label = { Text(route.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Hijau,
                            indicatorColor = Hijau,
                            unselectedIconColor = Abu,
                            unselectedTextColor = Abu,
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Beranda.path,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Route.Beranda.path) { BerandaScreen() }
            composable(Route.Harga.path) { DaftarHargaScreen() }
            composable(Route.Keranjang.path) { KeranjangScreen() }
            composable(Route.Riwayat.path) { RiwayatScreen() }
        }
    }
}