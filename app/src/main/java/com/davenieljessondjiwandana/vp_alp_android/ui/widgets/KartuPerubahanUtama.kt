package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaPointDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatAngka
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggalPendek
import com.davenieljessondjiwandana.vp_alp_android.util.fotoBesarBahan
import com.davenieljessondjiwandana.vp_alp_android.util.gambarBahan
import com.davenieljessondjiwandana.vp_alp_android.util.namaHariPendek
import com.davenieljessondjiwandana.vp_alp_android.util.teksPerubahan
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.BeritaUtama

private val Teal = Color(0xFF0E7C86)
private val TealMuda = Color(0xFFD9EEEC)
private val TealGaris = Color(0xFF9CCBCD)
private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)

// Foto besar dengan teks di bawahnya. Bahan tanpa foto penuh memakai foto kecil di latar teal muda.
@Composable
fun FotoUtama(
    nama: String,
    modifier: Modifier = Modifier,
    tinggi: Dp = 280.dp,
    isi: @Composable RowScope.(warnaTeks: Color) -> Unit,
) {
    val fotoBesar = fotoBesarBahan(nama)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(tinggi)
            .clip(RoundedCornerShape(20.dp))
            .background(TealMuda),
    ) {
        if (fotoBesar != null) {
            Image(
                painter = painterResource(fotoBesar),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Gelap di bagian bawah supaya teks putih terbaca
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.3f to Color.Transparent,
                            0.6f to Color.Black.copy(alpha = 0.6f),
                            1f to Color.Black.copy(alpha = 0.8f),
                        ),
                    ),
            )
        } else {
            val gambar = gambarBahan(nama)
            if (gambar != null) {
                Image(
                    painter = painterResource(gambar),
                    contentDescription = null,
                    // Latar putih foto ikut berwarna teal muda
                    colorFilter = ColorFilter.tint(TealMuda, BlendMode.Multiply),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                        .size(tinggi - 130.dp),
                )
            }
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            isi(if (fotoBesar != null) Color.White else Ink)
        }
    }
}

// Berita utama Beranda: bahan dengan perubahan harga terbesar, ditulis seperti judul berita.
@Composable
fun KartuPerubahanUtama(
    berita: BeritaUtama,
    grafik: List<HargaPointDto>,
    onClick: () -> Unit,
    onTambah: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val item = berita.item
    Column(
        modifier = modifier
            .kartu()
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        FotoUtama(item.nama) { warnaTeks ->
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    "Perubahan harga terbesar, ${formatTanggalPendek(berita.tanggal)}",
                    color = warnaTeks,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    "${item.nama} ${teksPerubahan(item.persen)}",
                    color = warnaTeks,
                    fontSize = 30.sp,
                    lineHeight = 33.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.8).sp,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
                Text(
                    "${formatAngka(item.hargaPembanding.toLong())} jadi ${formatAngka(item.hargaTerbaru.toLong())} " +
                        "per ${item.satuan} dalam ${if (berita.harian) "sehari" else "seminggu"}",
                    color = warnaTeks,
                    fontSize = 15.sp,
                )
            }
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onTambah),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = "Tambah ${item.nama} ke keranjang",
                    tint = Ink,
                )
            }
        }
        if (grafik.size >= 2) {
            GrafikMingguan(
                data = grafik,
                tanggalPembanding = berita.tanggalPembanding,
                modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 14.dp, bottom = 4.dp),
            )
        }
    }
}

// Garis tebal menandai bagian yang diberitakan, dari tanggal pembanding sampai titik terakhir.
@Composable
private fun GrafikMingguan(data: List<HargaPointDto>, tanggalPembanding: String, modifier: Modifier = Modifier) {
    val pengukur = rememberTextMeasurer()
    val gayaLabel = LocalTextStyle.current.copy(color = Abu, fontSize = 13.sp)
    val gayaTebal = gayaLabel.copy(color = Ink, fontWeight = FontWeight.SemiBold)

    val terendah = data.minOf { it.harga }
    // Kalau harga sama terus, rentang 0 akan membuat pembagian error, jadi dipaksa minimal 1.
    val rentang = (data.maxOf { it.harga } - terendah).coerceAtLeast(1)
    val awalBerita = data.indexOfFirst { it.tanggal == tanggalPembanding }.coerceIn(0, data.lastIndex - 1)
    val ringkasan = "Grafik harga ${formatTanggalPendek(data.first().tanggal)} sampai " +
        "${formatTanggalPendek(data.last().tanggal)}, dari ${formatRupiah(data.first().harga)} " +
        "menjadi ${formatRupiah(data.last().harga)}."

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .semantics { contentDescription = ringkasan },
    ) {
        val tepi = 14.dp.toPx()
        // Atas dan bawah disisakan untuk label harga, paling bawah untuk nama hari
        val atas = 24.dp.toPx()
        val bawah = size.height - 48.dp.toPx()

        val titik = data.mapIndexed { index, p ->
            Offset(
                x = tepi + (size.width - 2 * tepi) * index / data.lastIndex,
                y = bawah - (p.harga - terendah).toFloat() / rentang * (bawah - atas),
            )
        }
        for (index in 1..titik.lastIndex) {
            val diberitakan = index > awalBerita
            drawLine(
                color = if (diberitakan) Teal else TealGaris,
                start = titik[index - 1],
                end = titik[index],
                strokeWidth = (if (diberitakan) 3.5.dp else 2.5.dp).toPx(),
                cap = StrokeCap.Round,
            )
        }
        titik.forEachIndexed { index, p ->
            val warna = if (index >= awalBerita) Teal else TealGaris
            if (index == titik.lastIndex) {
                drawCircle(Teal, radius = 6.5.dp.toPx(), center = p)
            } else {
                drawCircle(Color.White, radius = 3.5.dp.toPx(), center = p)
                drawCircle(warna, radius = 3.5.dp.toPx(), center = p, style = Stroke(2.dp.toPx()))
            }
            val hari = pengukur.measure(
                namaHariPendek(data[index].tanggal),
                if (index == titik.lastIndex) gayaTebal else gayaLabel,
            )
            drawText(hari, topLeft = Offset(p.x - hari.size.width / 2f, size.height - hari.size.height))
        }

        // Label harga pembanding ditaruh di sisi yang tidak dilewati garis
        val p = titik[awalBerita]
        val label = pengukur.measure(formatAngka(data[awalBerita].harga.toLong()), gayaTebal)
        val garisNaik = titik[awalBerita + 1].y < p.y
        val y = if (garisNaik) p.y + 7.dp.toPx() else p.y - 7.dp.toPx() - label.size.height
        val x = (p.x - 11.dp.toPx()).coerceAtMost(size.width - label.size.width)
        drawText(label, topLeft = Offset(x, y))
    }
}
