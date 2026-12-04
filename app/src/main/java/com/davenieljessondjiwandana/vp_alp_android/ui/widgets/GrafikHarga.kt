package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaPointDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggalPendek

private val Hijau = Color(0xFF2E7D32)
private val Abu = Color(0xFF5F6B5F)
private val Garis = Color(0xFFE3E7E1)

// Grafik garis sederhana. Sumbu X = urutan hari, sumbu Y = harga (min di bawah, max di atas).
@Composable
fun GrafikHarga(data: List<HargaPointDto>, modifier: Modifier = Modifier) {
    if (data.isEmpty()) {
        return
    }
    val daftarHarga = data.map { it.harga }
    val terendah = daftarHarga.min()
    val tertinggi = daftarHarga.max()
    // Kalau harga sama terus, rentang 0 akan membuat pembagian error, jadi dipaksa minimal 1.
    val rentang = (tertinggi - terendah).coerceAtLeast(1)

    Column(modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth().height(180.dp)) {
            Column(
                modifier = Modifier.fillMaxHeight().padding(end = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatRupiah(tertinggi), color = Abu, fontSize = 10.sp)
                Text(formatRupiah(terendah), color = Abu, fontSize = 10.sp)
            }

            Canvas(modifier = Modifier.weight(1f).fillMaxHeight()) {
                val lebar = size.width
                val tinggi = size.height

                // Garis bantu horizontal: atas, tengah, bawah
                for (i in 0..2) {
                    val y = tinggi * i / 2f
                    drawLine(Garis, Offset(0f, y), Offset(lebar, y), strokeWidth = 1.dp.toPx())
                }

                fun titik(index: Int): Offset {
                    val x = if (data.size == 1) {
                        lebar / 2f
                    } else {
                        lebar * index / (data.size - 1).toFloat()
                    }
                    val y = tinggi - (daftarHarga[index] - terendah).toFloat() / rentang * tinggi
                    return Offset(x, y)
                }

                val garis = Path()
                daftarHarga.indices.forEach { index ->
                    val p = titik(index)
                    if (index == 0) {
                        garis.moveTo(p.x, p.y)
                    } else {
                        garis.lineTo(p.x, p.y)
                    }
                }

                // Area di bawah garis, diwarnai tipis
                val area = Path()
                area.addPath(garis)
                area.lineTo(titik(data.lastIndex).x, tinggi)
                area.lineTo(titik(0).x, tinggi)
                area.close()
                drawPath(area, color = Hijau.copy(alpha = 0.12f))

                drawPath(garis, color = Hijau, style = Stroke(width = 2.5.dp.toPx()))
                drawCircle(Hijau, radius = 4.dp.toPx(), center = titik(data.lastIndex))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(formatTanggalPendek(data.first().tanggal), color = Abu, fontSize = 10.sp)
            Text(formatTanggalPendek(data.last().tanggal), color = Abu, fontSize = 10.sp)
        }
    }
}
