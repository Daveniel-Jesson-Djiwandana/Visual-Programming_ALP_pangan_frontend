package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KontribusiBahanDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import kotlin.math.abs


private val Teal = Color(0xFF0E7C86)
private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)
private val Garis = Color(0xFFDCE6E5)

// Garis tengah = sesuai estimasi. Ke kanan membuat total naik, ke kiri membuat total turun.
@Composable
fun GrafikKontribusiBahan(data: List<KontribusiBahanDto>, modifier: Modifier = Modifier) {
    if (data.isEmpty()) {
        return
    }
    val terbesar = data.maxOf { abs(it.kontribusi) }.coerceAtLeast(1)
    val ringkasan = "Grafik pengaruh ${data.size} bahan ke total belanja. " +
        "${data.count { it.kontribusi > 0 }} bahan membuat total naik, " +
        "${data.count { it.kontribusi < 0 }} bahan membuat total turun."

    Column(
        modifier = modifier.semantics { contentDescription = ringkasan },
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LegendaGrafik(listOf("Total turun" to Teal, "Total naik" to Ink))
        data.forEach { bahan ->
            val warna = if (bahan.kontribusi > 0) {
                Ink
            } else if (bahan.kontribusi < 0) {
                Teal
            } else {
                Abu
            }
            val tanda = if (bahan.kontribusi > 0) {
                "+"
            } else if (bahan.kontribusi < 0) {
                "-"
            } else {
                ""
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "${bahan.namaBahan} (${bahan.jumlahBelanja}x belanja)",
                        color = Ink,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                    )
                    Text(
                        tanda + formatRupiah(abs(bahan.kontribusi)),
                        color = warna,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (bahan.kontribusi != 0) {
                    Canvas(Modifier.fillMaxWidth().height(14.dp)) {
                        val tengah = size.width / 2f
                        val panjang = abs(bahan.kontribusi).toFloat() / terbesar * tengah
                        val kiri = if (bahan.kontribusi < 0) tengah - panjang else tengah
                        drawRect(warna, Offset(kiri, 0f), Size(panjang, size.height))
                        drawLine(Garis, Offset(tengah, 0f), Offset(tengah, size.height), strokeWidth = 2.dp.toPx())
                    }
                }
            }
        }
    }
}
