package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanItemDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanResponseDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggal
import com.davenieljessondjiwandana.vp_alp_android.util.gambarBahan
import java.util.Locale
import kotlin.math.abs

private val Ink = Color(0xFF1B2A20)
private val Abu = Color(0xFF66736A)
private val Merah = Color(0xFFC62828)
private val MerahMuda = Color(0xFFFDECEA)
private val Hijau = Color(0xFF2E6B3F)
private val HijauMuda = Color(0xFFE3EFD9)
private val Garis = Color(0xFFE2E8DC)

private val LocaleId: Locale = Locale.forLanguageTag("id-ID")

private fun formatPersen(persen: Double): String {
    return String.format(LocaleId, "%.1f%%", abs(persen))
}

@Composable
fun SorotanSection(
    sorotan: SorotanResponseDto,
    onBukaDetail: (SorotanItemDto) -> Unit,
    modifier: Modifier = Modifier,
    tampilkanNaik: Boolean = true,
    tampilkanTurun: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val terbaru = sorotan.tanggalTerbaru
        val pembanding = sorotan.tanggalPembanding
        if (terbaru == null || pembanding == null) {
            Text("Sorotan Harga", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text("Belum ada data harga yang bisa dibandingkan di daerah ini.", color = Abu, fontSize = 13.sp)
            return@Column
        }
        Column {
            Text("Sorotan Harga", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "${formatTanggal(pembanding)} → ${formatTanggal(terbaru)}",
                color = Abu,
                fontSize = 12.sp,
            )
        }
        if (tampilkanNaik) {
            SorotanGroup(
                judul = "Harga naik",
                items = sorotan.naik,
                warna = Merah,
                warnaLatar = MerahMuda,
                ikon = Icons.AutoMirrored.Filled.TrendingUp,
                pesanKosong = "Tidak ada bahan yang naik 5% atau lebih.",
                onBukaDetail = onBukaDetail,
            )
        }
        if (tampilkanTurun) {
            SorotanGroup(
                judul = "Harga turun",
                items = sorotan.turun,
                warna = Hijau,
                warnaLatar = HijauMuda,
                ikon = Icons.AutoMirrored.Filled.TrendingDown,
                pesanKosong = "Tidak ada bahan yang turun 5% atau lebih.",
                onBukaDetail = onBukaDetail,
            )
        }
    }
}

@Composable
private fun SorotanGroup(
    judul: String,
    items: List<SorotanItemDto>,
    warna: Color,
    warnaLatar: Color,
    ikon: ImageVector,
    pesanKosong: String,
    onBukaDetail: (SorotanItemDto) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(judul, color = warna, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        if (items.isEmpty()) {
            Text(pesanKosong, color = Abu, fontSize = 13.sp)
        } else {
            items.forEach { item ->
                SorotanRow(
                    item = item,
                    warna = warna,
                    warnaLatar = warnaLatar,
                    ikon = ikon,
                    onClick = { onBukaDetail(item) },
                )
            }
        }
    }
}

@Composable
private fun SorotanRow(
    item: SorotanItemDto,
    warna: Color,
    warnaLatar: Color,
    ikon: ImageVector,
    onClick: () -> Unit,
) {
    val gambar = gambarBahan(item.nama)
    val panah = if (item.persen >= 0) "▲" else "▼"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.dp, Garis, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (gambar != null) Color.White else warnaLatar),
            contentAlignment = Alignment.Center,
        ) {
            if (gambar != null) {
                Image(
                    painter = painterResource(gambar),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(40.dp),
                )
            } else {
                Icon(ikon, contentDescription = null, tint = warna, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(item.nama, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "per ${item.satuan} · sebelumnya ${formatRupiah(item.hargaPembanding)}",
                color = Abu,
                fontSize = 12.sp,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(formatRupiah(item.hargaTerbaru), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clip(CircleShape)
                    .background(warnaLatar)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text("$panah ${formatPersen(item.persen)}", color = warna, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
