package com.davenieljessondjiwandana.vp_alp_android.util

import java.text.NumberFormat
import java.util.Locale

private val namaBulan = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des",
)

fun formatRupiah(angka: Int): String {
    val format = NumberFormat.getNumberInstance(Locale("id", "ID"))
    return "Rp ${format.format(angka)}"
}

// "2026-11-28" -> "28 Nov 2026". Ditulis manual karena java.time butuh API 26, minSdk kita 24.
fun formatTanggal(tanggal: String): String {
    val bagian = tanggal.split("-")
    if (bagian.size != 3) {
        return tanggal
    }
    val bulan = bagian[1].toIntOrNull()
    if (bulan == null || bulan !in 1..12) {
        return tanggal
    }
    return "${bagian[2].trimStart('0')} ${namaBulan[bulan - 1]} ${bagian[0]}"
}

// "2026-11-28" -> "28 Nov" (untuk label grafik yang sempit)
fun formatTanggalPendek(tanggal: String): String {
    val lengkap = formatTanggal(tanggal)
    val bagian = lengkap.split(" ")
    if (bagian.size != 3) {
        return lengkap
    }
    return "${bagian[0]} ${bagian[1]}"
}
