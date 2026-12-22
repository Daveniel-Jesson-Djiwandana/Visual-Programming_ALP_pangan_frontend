package com.davenieljessondjiwandana.vp_alp_android.util

import java.text.NumberFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt

private val namaBulan = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des",
)

fun formatRupiah(angka: Int): String = formatRupiah(angka.toLong())

fun formatRupiah(angka: Long): String = "Rp ${formatAngka(angka)}"

// 59333 -> "59.333"
fun formatAngka(angka: Long): String = NumberFormat.getNumberInstance(Locale("id", "ID")).format(angka)

// Versi pendek untuk label grafik: 25000 -> "Rp 25 rb", 1200000 -> "Rp 1,2 jt".
fun formatRupiahSingkat(angka: Long): String {
    val format = NumberFormat.getNumberInstance(Locale("id", "ID"))
    format.maximumFractionDigits = 1
    // Batas 999.950 (bukan 1.000.000) supaya hasil pembulatan tidak menjadi "1.000 rb"
    return if (angka >= 999_950_000) {
        "Rp ${format.format(angka / 1_000_000_000.0)} M"
    } else if (angka >= 999_950) {
        "Rp ${format.format(angka / 1_000_000.0)} jt"
    } else if (angka >= 1_000) {
        "Rp ${format.format(angka / 1_000.0)} rb"
    } else {
        "Rp $angka"
    }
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

private val namaHari = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

// "2026-12-20" -> "Min"
fun namaHariPendek(tanggal: String): String {
    val bagian = tanggal.split("-").mapNotNull { it.toIntOrNull() }
    if (bagian.size != 3) {
        return tanggal
    }
    val kalender = Calendar.getInstance()
    kalender.clear()
    kalender.set(bagian[0], bagian[1] - 1, bagian[2])
    return namaHari[kalender.get(Calendar.DAY_OF_WEEK) - 1]
}

// 56.83 -> "+57%", -17.6 -> "−18%"
fun formatPersenBulat(persen: Double): String {
    val tanda = if (persen < 0) "−" else "+"
    return "$tanda${abs(persen).roundToInt()}%"
}

// Untuk judul berita: 57.1 -> "naik 57%", -0.42 -> "turun 0,4%"
fun teksPerubahan(persen: Double): String {
    val besar = abs(persen)
    val angka = if (besar < 1) String.format(Locale("id", "ID"), "%.1f", besar) else "${besar.roundToInt()}"
    return "${if (persen < 0) "turun" else "naik"} $angka%"
}

// selisih = total sebenarnya - total estimasi. Positif berarti belanja lebih mahal dari estimasi.
fun teksSelisih(selisih: Int): String = teksSelisih(selisih.toLong())

fun teksSelisih(selisih: Long): String {
    return if (selisih > 0) {
        "Lebih mahal ${formatRupiah(selisih)}"
    } else if (selisih < 0) {
        "Lebih hemat ${formatRupiah(-selisih)}"
    } else {
        "Sesuai estimasi"
    }
}

// "2026-12-04T15:30:00.000Z" (UTC dari server) -> "4 Des 2026, 22:30" (jam HP).
// Pakai SimpleDateFormat karena java.time butuh API 26.
fun formatTanggalWaktu(iso: String): String {
    val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
    parser.timeZone = TimeZone.getTimeZone("UTC")
    val waktu = try {
        parser.parse(iso)
    } catch (e: ParseException) {
        null
    }
    if (waktu == null) {
        return iso
    }
    val kalender = Calendar.getInstance()
    kalender.time = waktu
    val tanggal = kalender.get(Calendar.DAY_OF_MONTH)
    val bulan = namaBulan[kalender.get(Calendar.MONTH)]
    val tahun = kalender.get(Calendar.YEAR)
    val jam = String.format(Locale.US, "%02d:%02d", kalender.get(Calendar.HOUR_OF_DAY), kalender.get(Calendar.MINUTE))
    return "$tanggal $bulan $tahun, $jam"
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
