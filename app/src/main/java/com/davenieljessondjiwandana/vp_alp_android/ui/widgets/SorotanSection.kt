package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.models.dto.SorotanItemDto
import com.davenieljessondjiwandana.vp_alp_android.models.dto.SorotanResponseDto
import java.util.Locale
import kotlin.math.abs

private val Ink = Color(0xFF1B1F1B)
private val Abu = Color(0xFF5F6B5F)
private val Merah = Color(0xFFC62828)
private val MerahMuda = Color(0xFFFDECEA)
private val Hijau = Color(0xFF2E7D32)
private val HijauMuda = Color(0xFFE8F5E9)

private val LocaleId: Locale = Locale.forLanguageTag("id-ID")

private fun formatRupiah(harga: Int): String {
    return "Rp " + String.format(LocaleId, "%,d", harga)
}

private fun formatPersen(persen: Double): String {
    return String.format(LocaleId, "%.1f%%", abs(persen))
}

@Composable
fun SorotanSection(
    sorotan: SorotanResponseDto,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Sorotan Harga", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(
            "${sorotan.tanggalPembanding} → ${sorotan.tanggalTerbaru}",
            color = Abu,
            fontSize = 12.sp,
        )
        SorotanGroup(
            judul = "Harga naik",
            items = sorotan.naik,
            warna = Merah,
            warnaLatar = MerahMuda,
            pesanKosong = "Tidak ada bahan yang naik 5% atau lebih.",
        )
        SorotanGroup(
            judul = "Harga turun",
            items = sorotan.turun,
            warna = Hijau,
            warnaLatar = HijauMuda,
            pesanKosong = "Tidak ada bahan yang turun 5% atau lebih.",
        )
    }
}

@Composable
private fun SorotanGroup(
    judul: String,
    items: List<SorotanItemDto>,
    warna: Color,
    warnaLatar: Color,
    pesanKosong: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(judul, color = warna, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        if (items.isEmpty()) {
            Text(pesanKosong, color = Abu, fontSize = 13.sp)
        } else {
            items.forEach { item ->
                SorotanRow(item = item, warna = warna, warnaLatar = warnaLatar)
            }
        }
    }
}

@Composable
private fun SorotanRow(
    item: SorotanItemDto,
    warna: Color,
    warnaLatar: Color,
) {
    val panah = if (item.persen >= 0) "▲" else "▼"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(warnaLatar)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.nama, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "per ${item.satuan} · sebelumnya ${formatRupiah(item.hargaPembanding)}",
                color = Abu,
                fontSize = 12.sp,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(formatRupiah(item.hargaTerbaru), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text("$panah ${formatPersen(item.persen)}", color = warna, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
