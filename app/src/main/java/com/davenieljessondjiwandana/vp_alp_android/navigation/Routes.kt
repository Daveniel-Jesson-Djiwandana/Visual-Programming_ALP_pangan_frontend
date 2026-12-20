package com.davenieljessondjiwandana.vp_alp_android.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Route(
    val path: String,
    val label: String,
    val icon: ImageVector,
) {
    data object Beranda : Route("beranda", "Beranda", Icons.Outlined.Home)
    data object Harga : Route("harga", "Harga", Icons.Outlined.Sell)
    data object Keranjang : Route("keranjang", "Keranjang", Icons.Filled.ShoppingCart)
    data object Riwayat : Route("riwayat", "Riwayat", Icons.Outlined.History)
    data object Profil : Route("profil", "Profil", Icons.Outlined.Person)

    // Tidak masuk bottom nav. Tab Riwayat tetap terlihat aktif saat di layar ini.
    data object RiwayatDetail : Route("riwayat_detail/{id}", "Detail riwayat", Icons.Outlined.History) {
        fun buatPath(id: String): String {
            return "riwayat_detail/$id"
        }
    }

    // Dibuka dari Riwayat dan Profil. Tab Riwayat yang terlihat aktif.
    data object Grafik : Route("grafik", "Grafik", Icons.Outlined.History)

    // Tidak masuk bottom nav, dan bottom nav disembunyikan di dua layar ini.
    data object Login : Route("login", "Masuk", Icons.Filled.Lock)
    data object Register : Route("register", "Daftar", Icons.Filled.PersonAdd)

    // Tidak masuk bottom nav. nama, satuan, daerah dikirim lewat query supaya tidak perlu request tambahan.
    data object DetailBahan : Route(
        "detail_bahan/{kabkota}/{bahanId}?nama={nama}&satuan={satuan}&daerah={daerah}",
        "Detail bahan",
        Icons.Outlined.Sell,
    ) {
        fun buatPath(kabkota: String, bahanId: String, nama: String, satuan: String, daerah: String): String {
            // Uri.encode supaya spasi dan karakter khusus aman di dalam route.
            return "detail_bahan/$kabkota/$bahanId" +
                "?nama=${Uri.encode(nama)}&satuan=${Uri.encode(satuan)}&daerah=${Uri.encode(daerah)}"
        }
    }
}

// Keranjang di urutan ketiga supaya tombol bulatnya pas di tengah
val bottomRoutes = listOf(Route.Beranda, Route.Harga, Route.Keranjang, Route.Riwayat, Route.Profil)