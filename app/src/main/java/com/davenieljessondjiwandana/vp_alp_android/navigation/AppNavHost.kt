package com.davenieljessondjiwandana.vp_alp_android.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import com.davenieljessondjiwandana.vp_alp_android.repository.KeranjangRepository
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.BerandaScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.DaftarHargaScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.DetailBahanScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.GrafikScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.KeranjangScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.LoginScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.ProfilScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.RegisterScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.RiwayatDetailScreen
import com.davenieljessondjiwandana.vp_alp_android.ui.screen.RiwayatScreen

private val Teal = Color(0xFF0E7C86)
private val TealMuda = Color(0xFFD9EEEC)
private val Abu = Color(0xFF56696A)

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
        KeranjangRepository.resetJumlah()
        // Isi tab yang tersimpan ikut dibuang, supaya user berikutnya tidak melihat data user ini.
        bottomRoutes.forEach { navController.clearBackStack(it.path) }
    }

    Scaffold(
        containerColor = TealMuda,
        // Tiap layar mengatur jarak status bar sendiri, supaya header bisa penuh sampai atas.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                    onLihatHarga = {
                        navController.navigate(Route.Harga.path) {
                            popUpTo(Route.Beranda.path) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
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
            composable(Route.Profil.path) {
                ProfilScreen(
                    onLihatGrafik = { navController.navigate(Route.Grafik.path) },
                    onKeluar = { keLogin() },
                    onPerluLogin = { keLogin() },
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
                    onLihatGrafik = { navController.navigate(Route.Grafik.path) },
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
            composable(Route.Grafik.path) {
                GrafikScreen(
                    onKembali = { navController.popBackStack() },
                    onPerluLogin = { keLogin() },
                )
            }
        }
    }
}

@Composable
private fun BottomNavBar(navController: NavHostController, currentPath: String?) {
    // Di layar yang bukan tab (detail, grafik), layar sebelumnya selalu salah satu tab.
    val layarSebelumnya = if (bottomRoutes.any { it.path == currentPath }) {
        null
    } else {
        navController.previousBackStackEntry?.destination?.route
    }
    // Tab yang terlihat aktif. Detail bahan bisa dibuka dari Beranda atau Harga, Grafik dari Riwayat atau Profil.
    val tabAktif = when (currentPath) {
        Route.DetailBahan.path, Route.Grafik.path -> layarSebelumnya
        Route.RiwayatDetail.path -> Route.Riwayat.path
        else -> currentPath
    }

    fun buka(route: Route) {
        if (route.path == layarSebelumnya) {
            navController.popBackStack(route.path, inclusive = false)
        } else {
            navController.navigate(route.path) {
                popUpTo(Route.Beranda.path) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val jumlahKeranjang by KeranjangRepository.jumlahItem.collectAsState()

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            bottomRoutes.forEach { route ->
                val aktif = route.path == tabAktif
                val warna = if (aktif) Teal else Abu
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .selectable(selected = aktif, role = Role.Tab, onClick = { buka(route) })
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BadgedBox(
                        badge = {
                            if (route == Route.Keranjang && jumlahKeranjang > 0) {
                                Badge(containerColor = Teal, contentColor = Color.White) {
                                    Text(
                                        "$jumlahKeranjang",
                                        modifier = Modifier.semantics {
                                            contentDescription = "$jumlahKeranjang bahan"
                                        },
                                    )
                                }
                            }
                        },
                    ) {
                        Icon(route.icon, contentDescription = null, tint = warna, modifier = Modifier.size(25.dp))
                    }
                    Text(
                        route.label,
                        color = warna,
                        fontSize = 13.sp,
                        fontWeight = if (aktif) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
