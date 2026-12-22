package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaPointDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.PrediksiDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.BarisNilai
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.FotoUtama
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.GrafikHarga
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.JudulLayar
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KartuPesan
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KreditFoto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.Memuat
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.PesanGagal
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.kartu
import com.davenieljessondjiwandana.vp_alp_android.util.formatAngka
import com.davenieljessondjiwandana.vp_alp_android.util.formatPersenBulat
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggal
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggalPendek
import com.davenieljessondjiwandana.vp_alp_android.util.fotoBesarBahan
import com.davenieljessondjiwandana.vp_alp_android.util.namaHariPendek
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.DetailBahanViewModel
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.RingkasanHarga
import java.util.Locale

private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)

@Composable
fun DetailBahanScreen(
    nama: String,
    satuan: String,
    namaDaerah: String,
    onKembali: () -> Unit,
    viewModel: DetailBahanViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        JudulLayar(nama, subjudul = namaDaerah, onKembali = onKembali)

        val pesanError = state.errorMessage
        val ringkasan = state.ringkasan
        if (pesanError != null) {
            PesanGagal(pesanError, onCobaLagi = { viewModel.cobaLagi() })
        } else if (state.isLoading) {
            Memuat()
        } else if (ringkasan == null) {
            KartuPesan("Belum ada riwayat harga untuk bahan ini di daerah ini")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            ) {
                item {
                    KartuHarga(nama, satuan, ringkasan, state.data, state.prediksi)
                }
                item {
                    KartuPrediksi(prediksi = state.prediksi, isLoading = state.isLoadingPrediksi)
                }
                item {
                    KartuHarian(state.data)
                }
                item {
                    val sumber = state.sumber
                    if (sumber != null) {
                        Text(
                            "Sumber: $sumber",
                            color = Abu,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                    if (fotoBesarBahan(nama) != null) {
                        KreditFoto(modifier = Modifier.offset(x = (-16).dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuHarga(
    nama: String,
    satuan: String,
    ringkasan: RingkasanHarga,
    data: List<HargaPointDto>,
    prediksi: PrediksiDto?,
) {
    Column(modifier = Modifier.kartu().padding(8.dp)) {
        FotoUtama(nama, tinggi = 260.dp) { warnaTeks ->
            Column {
                Text(
                    "Per $satuan, ${formatTanggalPendek(data.last().tanggal)}",
                    color = warnaTeks,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                )
                Row {
                    Text(
                        formatAngka(ringkasan.terbaru.toLong()),
                        color = warnaTeks,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-1.5).sp,
                        modifier = Modifier.alignByBaseline(),
                    )
                    val persen = ringkasan.perubahanPersen
                    if (persen != null) {
                        Text(
                            "${formatPersenBulat(persen)} sejak ${formatTanggalPendek(data.first().tanggal)}",
                            color = warnaTeks,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 10.dp).alignByBaseline(),
                        )
                    }
                }
            }
        }
        GrafikHarga(
            data = data,
            prediksi = prediksi?.data.orEmpty(),
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 18.dp),
        )
        Row(modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 18.dp, bottom = 8.dp)) {
            NilaiRingkasan("Terendah", ringkasan.terendah, Modifier.weight(1f))
            NilaiRingkasan("Rata-rata", ringkasan.rataRata, Modifier.weight(1f))
            NilaiRingkasan("Tertinggi", ringkasan.tertinggi, Modifier.weight(1f))
        }
    }
}

@Composable
private fun NilaiRingkasan(label: String, nilai: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, color = Abu, fontSize = 14.sp)
        Text(formatAngka(nilai.toLong()), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun KartuPrediksi(prediksi: PrediksiDto?, isLoading: Boolean) {
    Column(modifier = Modifier.kartu().padding(16.dp)) {
        Text("Prediksi 7 hari", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        if (isLoading) {
            Text("Menghitung prediksi...", color = Abu, fontSize = 15.sp)
        } else if (prediksi == null) {
            Text("Prediksi belum bisa dimuat", color = Abu, fontSize = 15.sp)
        } else if (prediksi.data.isEmpty()) {
            Text("Data harga belum cukup untuk membuat prediksi", color = Abu, fontSize = 15.sp)
        } else {
            prediksi.data.forEach { titik ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text(
                        "${namaHariPendek(titik.tanggal)}, ${formatTanggalPendek(titik.tanggal)}",
                        color = Abu,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "${formatAngka(titik.bawah.toLong())} – ${formatAngka(titik.atas.toLong())}",
                        color = Abu,
                        fontSize = 14.sp,
                    )
                    Text(
                        formatAngka(titik.prediksi.toLong()),
                        color = Ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.defaultMinSize(minWidth = 76.dp),
                    )
                }
            }
            var keterangan = "Perkiraan dari harga sebelumnya, bukan jaminan harga nanti."
            if (prediksi.mape != null) {
                keterangan += String.format(Locale("id", "ID"), " Saat diuji rata-rata meleset %.1f%%.", prediksi.mape)
            }
            if (prediksi.metode != null) {
                keterangan += " Metode ${prediksi.metode}."
            }
            Spacer(Modifier.height(6.dp))
            Text(keterangan, color = Abu, fontSize = 13.sp)
        }
    }
}

@Composable
private fun KartuHarian(data: List<HargaPointDto>) {
    Column(modifier = Modifier.kartu().padding(16.dp)) {
        Text("Harga harian", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        // Terbaru di atas
        data.reversed().forEach { titik ->
            BarisNilai(formatTanggal(titik.tanggal), formatAngka(titik.harga.toLong()))
        }
    }
}
