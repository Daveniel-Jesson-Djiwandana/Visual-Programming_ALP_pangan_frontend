package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.ItemRiwayatDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatDetailDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.BarisNilai
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.FotoBahan
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.JudulLayar
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.Memuat
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.PesanGagal
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.kartu
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.warnaSelisih
import com.davenieljessondjiwandana.vp_alp_android.util.formatAngka
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggalWaktu
import com.davenieljessondjiwandana.vp_alp_android.util.teksSelisih
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.RiwayatDetailViewModel
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)

// Hanya baca: riwayat adalah catatan permanen, tidak ada tombol ubah atau hapus.
@Composable
fun RiwayatDetailScreen(
    onKembali: () -> Unit,
    onPerluLogin: () -> Unit,
    viewModel: RiwayatDetailViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.perluLogin) {
        if (state.perluLogin) {
            onPerluLogin()
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        val detail = state.detail
        JudulLayar(
            judul = if (detail != null) formatTanggalWaktu(detail.tanggalSelesai) else "Detail riwayat",
            subjudul = detail?.namaKabkota,
            onKembali = onKembali,
        )

        val pesanError = state.errorMessage
        if (pesanError != null) {
            PesanGagal(pesanError, onCobaLagi = { viewModel.cobaLagi() })
        } else if (state.isLoading || detail == null) {
            Memuat()
        } else {
            IsiDetail(detail = detail)
        }
    }
}

@Composable
private fun IsiDetail(detail: RiwayatDetailDto) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
    ) {
        Column(modifier = Modifier.kartu().padding(20.dp)) {
            Text("Total dibayar", color = Abu, fontSize = 15.sp)
            Text(
                formatRupiah(detail.totalSebenarnya),
                color = Ink,
                fontSize = 36.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-1).sp,
            )
            Spacer(Modifier.height(8.dp))
            BarisNilai("Estimasi", formatRupiah(detail.totalEstimasi))
            BarisNilai("Selisih", teksSelisih(detail.selisih), warnaSelisih(detail.selisih.toLong()))
        }
        Text(
            "${detail.items.size} bahan",
            color = Ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp, top = 20.dp, bottom = 10.dp),
        )
        Column(modifier = Modifier.kartu().padding(vertical = 4.dp)) {
            detail.items.forEach { item -> BarisItem(item) }
        }
    }
}

@Composable
private fun BarisItem(item: ItemRiwayatDto) {
    // Kontribusi per bahan = (harga sebenarnya - harga estimasi) x jumlah
    val kontribusi = ((item.hargaSebenarnya - item.hargaEstimasi) * item.jumlah).roundToInt()
    val estimasiTersedia = item.hargaEstimasi > 0

    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FotoBahan(item.namaBahan)
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.namaBahan, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "${formatJumlahRiwayat(item.jumlah)} ${item.satuan} x ${formatAngka(item.hargaSebenarnya.toLong())}",
                color = Abu,
                fontSize = 14.sp,
            )
            Text(
                if (estimasiTersedia) {
                    "Estimasi ${formatAngka(item.hargaEstimasi.toLong())}"
                } else {
                    "Tanpa harga estimasi"
                },
                color = Abu,
                fontSize = 14.sp,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                formatAngka((item.hargaSebenarnya * item.jumlah).roundToLong()),
                color = Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
            // Tanpa harga estimasi, selisih per bahan tidak bermakna
            if (estimasiTersedia && kontribusi != 0) {
                Text(
                    (if (kontribusi > 0) "+" else "−") + formatAngka(abs(kontribusi).toLong()),
                    color = warnaSelisih(kontribusi.toLong()),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

private fun formatJumlahRiwayat(jumlah: Double): String {
    return if (jumlah % 1.0 == 0.0) jumlah.toInt().toString() else jumlah.toString()
}
