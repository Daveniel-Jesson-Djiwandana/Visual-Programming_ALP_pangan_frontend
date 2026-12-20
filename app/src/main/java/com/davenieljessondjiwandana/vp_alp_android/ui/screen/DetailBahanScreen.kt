package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.PrediksiDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.GrafikHarga
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggal
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggalPendek
import com.davenieljessondjiwandana.vp_alp_android.util.gambarBahan
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.DetailBahanViewModel
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.RingkasanHarga
import java.util.Locale

private val HijauTua = Color(0xFF1E3A2B)
private val Hijau = Color(0xFF2E6B3F)
private val Sage = Color(0xFFD5E4C8)
private val SageMuda = Color(0xFFEDF3E6)
private val Ink = Color(0xFF1B2A20)
private val Abu = Color(0xFF66736A)
private val Garis = Color(0xFFE2E8DC)
private val Merah = Color(0xFFC62828)
private val Lembar = Color(0xFFFBFCF8)

private val TinggiHeader = 260.dp

@Composable
fun DetailBahanScreen(
    nama: String,
    satuan: String,
    namaDaerah: String,
    onKembali: () -> Unit,
    viewModel: DetailBahanViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val gambar = gambarBahan(nama)

    Box(modifier = Modifier.fillMaxSize()) {
        // Header besar bergaya foto produk
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TinggiHeader + 40.dp)
                .background(Brush.verticalGradient(listOf(Sage, SageMuda))),
        ) {
            Icon(
                Icons.Filled.Eco,
                contentDescription = null,
                tint = Hijau.copy(alpha = 0.15f),
                modifier = Modifier
                    .size(200.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = 60.dp)
                    .rotate(-25f),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 24.dp)
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(if (gambar != null) Color.White else Color.White.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center,
            ) {
                if (gambar != null) {
                    Image(
                        painter = painterResource(gambar),
                        contentDescription = nama,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                    )
                } else {
                    Text(
                        nama.take(1).uppercase(),
                        color = HijauTua,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.85f))
                    .clickable(onClick = onKembali),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Ink)
            }
        }

        // Lembar isi yang menimpa bagian bawah header
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = TinggiHeader)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(Lembar)
                .padding(horizontal = 20.dp),
        ) {
            Column(modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)) {
                Text(namaDaerah, color = Abu, fontSize = 13.sp)
                Text(nama, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Harga per $satuan", color = Abu, fontSize = 14.sp)
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val pesanError = state.errorMessage
                val ringkasan = state.ringkasan
                if (pesanError != null) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(pesanError, color = Merah, fontSize = 14.sp, textAlign = TextAlign.Center)
                        Button(
                            onClick = { viewModel.cobaLagi() },
                            colors = ButtonDefaults.buttonColors(containerColor = HijauTua),
                            shape = CircleShape,
                        ) {
                            Text("Coba lagi", color = Color.White)
                        }
                    }
                } else if (state.isLoading) {
                    CircularProgressIndicator(color = HijauTua, modifier = Modifier.align(Alignment.Center))
                } else if (ringkasan == null) {
                    Text(
                        "Belum ada riwayat harga untuk bahan ini di daerah ini",
                        color = Abu,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        item {
                            KartuRingkasan(ringkasan = ringkasan, sejak = state.data.first().tanggal)
                        }
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White)
                                    .border(1.dp, Garis, RoundedCornerShape(20.dp))
                                    .padding(16.dp),
                            ) {
                                Text(
                                    "Grafik ${state.data.size} data terakhir",
                                    color = Ink,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                GrafikHarga(
                                    data = state.data,
                                    prediksi = state.prediksi?.data.orEmpty(),
                                    modifier = Modifier.padding(top = 12.dp),
                                )
                            }
                        }
                        item {
                            KartuPrediksi(prediksi = state.prediksi, isLoading = state.isLoadingPrediksi)
                        }
                        item {
                            Text(
                                "Riwayat harga harian",
                                color = Ink,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        // Terbaru di atas
                        items(state.data.reversed(), key = { it.tanggal }) { titik ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .border(1.dp, Garis, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(formatTanggal(titik.tanggal), color = Abu, fontSize = 14.sp)
                                Text(
                                    formatRupiah(titik.harga),
                                    color = Ink,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        item {
                            val sumber = state.sumber
                            if (sumber != null) {
                                Text("Sumber: $sumber", color = Abu, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuRingkasan(ringkasan: RingkasanHarga, sejak: String) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                formatRupiah(ringkasan.terbaru),
                color = Ink,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
            val persen = ringkasan.perubahanPersen
            if (persen != null) {
                // Bagi pembeli, harga naik = kabar buruk (merah), turun = kabar baik (hijau).
                val warna = if (persen > 0) {
                    Merah
                } else if (persen < 0) {
                    Hijau
                } else {
                    Abu
                }
                Text(
                    String.format(Locale("id", "ID"), "%+.1f%% sejak %s", persen, formatTanggalPendek(sejak)),
                    color = warna,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .clip(CircleShape)
                        .background(warna.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NilaiRingkasan("Terendah", ringkasan.terendah, Modifier.weight(1f))
            NilaiRingkasan("Rata-rata", ringkasan.rataRata, Modifier.weight(1f))
            NilaiRingkasan("Tertinggi", ringkasan.tertinggi, Modifier.weight(1f))
        }
    }
}

@Composable
private fun KartuPrediksi(prediksi: PrediksiDto?, isLoading: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.dp, Garis, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Prediksi 7 hari", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        if (isLoading) {
            Text("Menghitung prediksi...", color = Abu, fontSize = 13.sp)
        } else if (prediksi == null) {
            Text("Prediksi belum bisa dimuat", color = Abu, fontSize = 13.sp)
        } else if (prediksi.data.isEmpty()) {
            Text("Data harga belum cukup untuk membuat prediksi", color = Abu, fontSize = 13.sp)
        } else {
            prediksi.data.forEach { titik ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        formatTanggal(titik.tanggal),
                        color = Abu,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            formatRupiah(titik.prediksi),
                            color = Ink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "${formatRupiah(titik.bawah)} - ${formatRupiah(titik.atas)}",
                            color = Abu,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
            if (prediksi.metode != null) {
                Text("Metode: ${prediksi.metode}", color = Abu, fontSize = 12.sp)
            }
            if (prediksi.mape != null) {
                Text(
                    String.format(Locale("id", "ID"), "Saat diuji, rata-rata meleset %.1f%%", prediksi.mape),
                    color = Abu,
                    fontSize = 12.sp,
                )
            }
            Text(
                "Ini hanya perkiraan dari harga sebelumnya, bukan jaminan harga nanti.",
                color = Abu,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun NilaiRingkasan(label: String, nilai: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SageMuda)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, color = Abu, fontSize = 11.sp)
        Text(formatRupiah(nilai), color = HijauTua, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
