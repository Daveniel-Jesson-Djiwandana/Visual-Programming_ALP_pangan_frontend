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
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.BerandaScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.DaftarHargaScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.DetailBahanScreen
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
                    // Saat di detail bahan, tab Harga tetap terlihat aktif.
                    val diDetail = currentPath == Route.DetailBahan.path
                    NavigationBarItem(
                        selected = currentPath == route.path || (route == Route.Harga && diDetail),
                        onClick = {
                            if (route == Route.Harga && diDetail) {
                                navController.popBackStack(Route.Harga.path, inclusive = false)
                            } else {
                                navController.navigate(route.path) {
                                    popUpTo(Route.Beranda.path) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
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
            composable(Route.Harga.path) {
                DaftarHargaScreen(
                    onBukaDetail = { item, kabkota ->
                        navController.navigate(
                            Route.DetailBahan.buatPath(
                                kabkota = kabkota.kode,
                                bahanId = item.bahanId,
                                nama = item.nama,
                                satuan = item.satuan,
                                daerah = kabkota.nama,
                            ),
                        )
                    },
                )
            }
            composable(
                Route.DetailBahan.path,
                arguments = listOf(
                    navArgument("kabkota") { type = NavType.StringType },
                    navArgument("bahanId") { type = NavType.StringType },
                    navArgument("nama") { defaultValue = "" },
                    navArgument("satuan") { defaultValue = "" },
                    navArgument("daerah") { defaultValue = "" },
                ),
            ) { entry ->
                val args = entry.arguments
                DetailBahanScreen(
                    nama = args?.getString("nama").orEmpty(),
                    satuan = args?.getString("satuan").orEmpty(),
                    namaDaerah = args?.getString("daerah").orEmpty(),
                    onKembali = { navController.popBackStack() },
                )
            }
            composable(Route.Keranjang.path) { KeranjangScreen() }
            composable(Route.Riwayat.path) { RiwayatScreen() }
        }
    }
}