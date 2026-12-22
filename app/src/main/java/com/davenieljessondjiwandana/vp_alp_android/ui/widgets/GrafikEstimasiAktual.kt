package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.EstimasiAktualDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiahSingkat
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggalWaktu


private val WarnaEstimasi = Color(0xFF9CCBCD)
private val WarnaSebenarnya = Color(0xFF0E7C86)
private val Abu = Color(0xFF56696A)
private val Garis = Color(0xFFDCE6E5)

private val TinggiGrafik = 220.dp

// Dua batang per belanja: estimasi dan sebenarnya. Bisa digeser ke samping, yang terbaru di kanan.
@Composable
fun GrafikEstimasiAktual(data: List<EstimasiAktualDto>, modifier: Modifier = Modifier) {
    if (data.isEmpty()) {
        return
    }
    val pengukur = rememberTextMeasurer(cacheSize = 64)
    val gaya = LocalTextStyle.current.copy(color = Abu, fontSize = 12.sp)
    fun ukur(teks: String): TextLayoutResult = pengukur.measure(teks, gaya, maxLines = 1)
    // Tanpa "Rp" supaya label muat di atas batang
    fun ukurHarga(nilai: Int): TextLayoutResult = ukur(formatRupiahSingkat(nilai.toLong()).removePrefix("Rp "))

    val tertinggi = data.maxOf { maxOf(it.totalEstimasi, it.totalSebenarnya) }.coerceAtLeast(1)
    val labelSumbu = listOf(tertinggi, tertinggi / 2, 0).map { ukurHarga(it) }
    val labelEstimasi = data.map { ukurHarga(it.totalEstimasi) }
    val labelSebenarnya = data.map { ukurHarga(it.totalSebenarnya) }
    // "4 Des 2026, 22:30" -> "4 Des"
    val labelTanggal = data.map {
        ukur(formatTanggalWaktu(it.tanggalSelesai).substringBefore(",").substringBeforeLast(" "))
    }

    // Lebar mengikuti label terpanjang supaya label tidak bertumpuk saat ukuran huruf HP diperbesar.
    val lebarSumbu = labelSumbu.maxOf { it.size.width }
    val lebarKolom = (labelEstimasi + labelSebenarnya).maxOf { it.size.width }
    val tinggiLabel = labelSumbu.first().size.height
    val density = LocalDensity.current
    val lebarSel = with(density) { lebarKolom.toDp() } + 6.dp
    val lebarGrup = lebarSel * 2 + 16.dp

    val terbaru = data.last()
    val ringkasan = "Grafik batang estimasi dan belanja sebenarnya untuk ${data.size} belanja. " +
        "Belanja terbaru: estimasi ${formatRupiah(terbaru.totalEstimasi)}, " +
        "sebenarnya ${formatRupiah(terbaru.totalSebenarnya)}."

    Column(modifier = modifier.semantics { contentDescription = ringkasan }) {
        LegendaGrafik(listOf("Estimasi" to WarnaEstimasi, "Dibayar" to WarnaSebenarnya))

        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            // Sumbu Y tidak ikut bergeser
            Canvas(Modifier.width(with(density) { lebarSumbu.toDp() } + 8.dp).height(TinggiGrafik)) {
                labelSumbu.forEachIndexed { index, label ->
                    val y = yGaris(index, tinggiLabel)
                    drawText(label, topLeft = Offset(0f, y - tinggiLabel / 2f))
                }
            }
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState(initial = Int.MAX_VALUE))) {
                Canvas(Modifier.width(lebarGrup * data.size).height(TinggiGrafik)) {
                    for (i in 0..2) {
                        val y = yGaris(i, tinggiLabel)
                        drawLine(Garis, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                    }
                    val atas = yGaris(0, tinggiLabel)
                    val dasar = yGaris(2, tinggiLabel)
                    val lebarBatang = 24.dp.toPx()

                    fun batang(nilai: Int, tengahX: Float, warna: Color, label: TextLayoutResult) {
                        val tinggi = nilai.toFloat() / tertinggi * (dasar - atas)
                        drawRect(warna, Offset(tengahX - lebarBatang / 2f, dasar - tinggi), Size(lebarBatang, tinggi))
                        drawText(
                            label,
                            topLeft = Offset(tengahX - label.size.width / 2f, dasar - tinggi - tinggiLabel - 2.dp.toPx()),
                        )
                    }

                    data.forEachIndexed { index, belanja ->
                        val tengahGrup = lebarGrup.toPx() * (index + 0.5f)
                        val geser = lebarSel.toPx() / 2f
                        batang(belanja.totalEstimasi, tengahGrup - geser, WarnaEstimasi, labelEstimasi[index])
                        batang(belanja.totalSebenarnya, tengahGrup + geser, WarnaSebenarnya, labelSebenarnya[index])
                        drawText(
                            labelTanggal[index],
                            topLeft = Offset(tengahGrup - labelTanggal[index].size.width / 2f, dasar + 6.dp.toPx()),
                        )
                    }
                }
            }
        }
    }
}

// Posisi garis bantu: 0 = nilai tertinggi, 1 = tengah, 2 = nol.
// Atas disisakan untuk label batang, bawah untuk tanggal.
private fun DrawScope.yGaris(index: Int, tinggiLabel: Int): Float {
    val atas = tinggiLabel + 4.dp.toPx()
    val dasar = size.height - tinggiLabel - 8.dp.toPx()
    return atas + (dasar - atas) * index / 2f
}
