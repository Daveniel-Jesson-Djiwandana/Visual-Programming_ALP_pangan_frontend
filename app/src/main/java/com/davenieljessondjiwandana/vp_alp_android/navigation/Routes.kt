package com.davenieljessondjiwandana.vp_alp_android.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Route(
    val path: String,
    val label: String,
    val icon: ImageVector,
) {
    data object Beranda : Route("beranda", "Beranda", Icons.Filled.Home)
    data object Harga : Route("harga", "Harga", Icons.Filled.Sell)
    data object Keranjang : Route("keranjang", "Keranjang", Icons.Filled.ShoppingCart)
    data object Riwayat : Route("riwayat", "Riwayat", Icons.Filled.History)

    // Tidak masuk bottom nav. nama, satuan, daerah dikirim lewat query supaya tidak perlu request tambahan.
    data object DetailBahan : Route(
        "detail_bahan/{kabkota}/{bahanId}?nama={nama}&satuan={satuan}&daerah={daerah}",
        "Detail bahan",
        Icons.Filled.Sell,
    ) {
        fun buatPath(kabkota: String, bahanId: String, nama: String, satuan: String, daerah: String): String {
            // Uri.encode supaya spasi dan karakter khusus aman di dalam route.
            return "detail_bahan/$kabkota/$bahanId" +
                "?nama=${Uri.encode(nama)}&satuan=${Uri.encode(satuan)}&daerah=${Uri.encode(daerah)}"
        }
    }
}

val bottomRoutes = listOf(Route.Beranda, Route.Harga, Route.Keranjang, Route.Riwayat)