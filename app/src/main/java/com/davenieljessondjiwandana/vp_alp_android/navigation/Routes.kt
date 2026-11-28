package com.davenieljessondjiwandana.vp_alp_android.navigation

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
}

val bottomRoutes = listOf(Route.Beranda, Route.Harga, Route.Keranjang, Route.Riwayat)