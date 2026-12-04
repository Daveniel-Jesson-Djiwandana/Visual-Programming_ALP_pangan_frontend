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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.BerandaScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.LoginScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.RegisterScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.DaftarHargaScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.DetailBahanScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.KeranjangScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.RiwayatDetailScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.RiwayatScreen

private val Hijau = Color(0xFF2E7D32)
private val Krem = Color(0xFFFAFBF7)
private val Abu = Color(0xFF5F6B5F)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentPath = backStackEntry?.destination?.route

    // Dibaca sekali saat aplikasi dibuka: sudah login langsung ke Beranda.
    val startDestination = remember {
        if (TokenStore.sudahLogin()) Route.Beranda.path else Route.Login.path
    }
    val diLayarAuth = currentPath == Route.Login.path || currentPath == Route.Register.path

    // Setelah login atau register berhasil: ke Beranda dan buang layar auth dari back stack,
    // supaya tombol Back tidak kembali ke Login.
    fun keBeranda() {
        navController.navigate(Route.Beranda.path) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    // Dipakai saat Keluar atau saat token sudah tidak berlaku (401). Token dihapus sebelum fungsi ini dipanggil.
    fun keLogin() {
        navController.navigate(Route.Login.path) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    Scaffold(
        containerColor = Krem,
        bottomBar = {
            if (!diLayarAuth) {
                BottomNavBar(navController = navController, currentPath = currentPath)
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Route.Login.path) {
                LoginScreen(
                    onBerhasil = { keBeranda() },
                    onKeRegister = { navController.navigate(Route.Register.path) },
                )
            }
            composable(Route.Register.path) {
                RegisterScreen(
                    onBerhasil = { keBeranda() },
                    onKeLogin = { navController.popBackStack() },
                )
            }
            composable(Route.Beranda.path) {
                BerandaScreen(
                    onKeluar = {
                        TokenStore.hapus()
                        keLogin()
                    },
                )
            }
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
                    onPerluLogin = { keLogin() },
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
            composable(Route.Keranjang.path) {
                KeranjangScreen(onPerluLogin = { keLogin() })
            }
            composable(Route.Riwayat.path) {
                RiwayatScreen(
                    onBukaDetail = { id -> navController.navigate(Route.RiwayatDetail.buatPath(id)) },
                    onPerluLogin = { keLogin() },
                )
            }
            composable(
                Route.RiwayatDetail.path,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) {
                RiwayatDetailScreen(
                    onKembali = { navController.popBackStack() },
                    onPerluLogin = { keLogin() },
                )
            }
        }
    }
}

@Composable
private fun BottomNavBar(navController: NavHostController, currentPath: String?) {
    NavigationBar(containerColor = Color.White) {
        bottomRoutes.forEach { route ->
            // Saat di detail bahan atau detail riwayat, tab induknya tetap terlihat aktif.
            val diDetail = currentPath == Route.DetailBahan.path
            val diDetailRiwayat = currentPath == Route.RiwayatDetail.path
            NavigationBarItem(
                selected = currentPath == route.path ||
                    (route == Route.Harga && diDetail) ||
                    (route == Route.Riwayat && diDetailRiwayat),
                onClick = {
                    if (route == Route.Harga && diDetail) {
                        navController.popBackStack(Route.Harga.path, inclusive = false)
                    } else if (route == Route.Riwayat && diDetailRiwayat) {
                        navController.popBackStack(Route.Riwayat.path, inclusive = false)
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
}
