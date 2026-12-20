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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaPointDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.PrediksiPointDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggalPendek

private val Hijau = Color(0xFF1E3A2B)
private val Abu = Color(0xFF66736A)
private val Garis = Color(0xFFE3E7E1)
private val Oranye = Color(0xFFC96A12)

// Grafik garis sederhana. Sumbu X = urutan hari, sumbu Y = harga (min di bawah, max di atas).
// Kalau ada prediksi, garisnya putus-putus dan menyambung dari harga terakhir.
@Composable
fun GrafikHarga(
    data: List<HargaPointDto>,
    modifier: Modifier = Modifier,
    prediksi: List<PrediksiPointDto> = emptyList(),
) {
    if (data.isEmpty()) {
        return
    }
    val daftarHarga = data.map { it.harga }
    // Skala harus mencakup rentang prediksi juga
    val semuaNilai = daftarHarga + prediksi.flatMap { listOf(it.bawah, it.prediksi, it.atas) }
    val terendah = semuaNilai.min()
    val tertinggi = semuaNilai.max()
    val jumlahTitik = data.size + prediksi.size
    // Kalau harga sama terus, rentang 0 akan membuat pembagian error, jadi dipaksa minimal 1.
    val rentang = (tertinggi - terendah).coerceAtLeast(1)

    var ringkasan = "Grafik harga ${formatTanggalPendek(data.first().tanggal)} sampai " +
        "${formatTanggalPendek(data.last().tanggal)}, dari ${formatRupiah(daftarHarga.first())} " +
        "menjadi ${formatRupiah(daftarHarga.last())}."
    if (prediksi.isNotEmpty()) {
        ringkasan += " Prediksi ${formatTanggalPendek(prediksi.last().tanggal)}: " +
            "${formatRupiah(prediksi.last().prediksi)}."
    }

    Column(modifier = modifier.semantics { contentDescription = ringkasan }) {
        if (prediksi.isNotEmpty()) {
            LegendaGrafik(
                listOf("Harga asli" to Hijau, "Prediksi" to Oranye),
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }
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

                fun titik(index: Int, harga: Int): Offset {
                    val x = if (jumlahTitik == 1) {
                        lebar / 2f
                    } else {
                        lebar * index / (jumlahTitik - 1).toFloat()
                    }
                    val y = tinggi - (harga - terendah).toFloat() / rentang * tinggi
                    return Offset(x, y)
                }

                val terakhir = titik(data.lastIndex, daftarHarga.last())

                val garis = Path()
                daftarHarga.indices.forEach { index ->
                    val p = titik(index, daftarHarga[index])
                    if (index == 0) {
                        garis.moveTo(p.x, p.y)
                    } else {
                        garis.lineTo(p.x, p.y)
                    }
                }

                // Area di bawah garis, diwarnai tipis
                val area = Path()
                area.addPath(garis)
                area.lineTo(terakhir.x, tinggi)
                area.lineTo(titik(0, daftarHarga.first()).x, tinggi)
                area.close()
                drawPath(area, color = Hijau.copy(alpha = 0.12f))

                if (prediksi.isNotEmpty()) {
                    // Pita rentang: menyusuri batas atas, lalu kembali lewat batas bawah
                    val pita = Path()
                    val garisPrediksi = Path()
                    pita.moveTo(terakhir.x, terakhir.y)
                    garisPrediksi.moveTo(terakhir.x, terakhir.y)
                    prediksi.forEachIndexed { index, p ->
                        val atas = titik(data.size + index, p.atas)
                        val tengah = titik(data.size + index, p.prediksi)
                        pita.lineTo(atas.x, atas.y)
                        garisPrediksi.lineTo(tengah.x, tengah.y)
                    }
                    for (index in prediksi.indices.reversed()) {
                        val bawah = titik(data.size + index, prediksi[index].bawah)
                        pita.lineTo(bawah.x, bawah.y)
                    }
                    pita.close()
                    drawPath(pita, color = Oranye.copy(alpha = 0.18f))
                    val putus = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))
                    drawPath(garisPrediksi, Oranye, style = Stroke(width = 2.5.dp.toPx(), pathEffect = putus))
                }

                drawPath(garis, color = Hijau, style = Stroke(width = 2.5.dp.toPx()))
                drawCircle(Hijau, radius = 4.dp.toPx(), center = terakhir)
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
            // Dibagi sesuai jumlah hari supaya tanggal terakhir pas di batas awal prediksi
            Row(
                modifier = Modifier.weight(data.size.toFloat()),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatTanggalPendek(data.first().tanggal), color = Abu, fontSize = 10.sp)
                Text(formatTanggalPendek(data.last().tanggal), color = Abu, fontSize = 10.sp)
            }
            if (prediksi.isNotEmpty()) {
                Text(
                    formatTanggalPendek(prediksi.last().tanggal),
                    color = Oranye,
                    fontSize = 10.sp,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier.weight(prediksi.size.toFloat()),
                )
            }
        }
    }
}
