package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.GrafikHarga
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggal
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.DetailBahanViewModel
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.RingkasanHarga
import java.util.Locale

private val Hijau = Color(0xFF2E7D32)
private val Ink = Color(0xFF1B1F1B)
private val Abu = Color(0xFF5F6B5F)
private val Merah = Color(0xFFC62828)
private val Kartu = Color.White

@Composable
fun DetailBahanScreen(
    nama: String,
    satuan: String,
    namaDaerah: String,
    onKembali: () -> Unit,
    viewModel: DetailBahanViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onKembali) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Ink)
            }
            Column {
                Text(nama, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("$namaDaerah · per $satuan", color = Abu, fontSize = 12.sp)
            }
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
                        colors = ButtonDefaults.buttonColors(containerColor = Hijau),
                    ) {
                        Text("Coba lagi")
                    }
                }
            } else if (state.isLoading) {
                CircularProgressIndicator(color = Hijau, modifier = Modifier.align(Alignment.Center))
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
                ) {
                    item {
                        KartuRingkasan(ringkasan = ringkasan, jumlahHari = state.data.size)
                    }
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Kartu, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                        ) {
                            Text(
                                "Grafik ${state.data.size} hari terakhir",
                                color = Ink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            GrafikHarga(data = state.data, modifier = Modifier.padding(top = 12.dp))
                        }
                    }
                    item {
                        Text(
                            "Riwayat harga harian",
                            color = Ink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    // Terbaru di atas
                    items(state.data.reversed(), key = { it.tanggal }) { titik ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(formatTanggal(titik.tanggal), color = Ink, fontSize = 14.sp)
                                Text(formatRupiah(titik.harga), color = Ink, fontSize = 14.sp)
                            }
                            HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                    item {
                        val sumber = state.sumber
                        if (sumber != null) {
                            Text(
                                "Sumber: $sumber",
                                color = Abu,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(bottom = 16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuRingkasan(ringkasan: RingkasanHarga, jumlahHari: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Kartu, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Harga terbaru", color = Abu, fontSize = 12.sp)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                formatRupiah(ringkasan.terbaru),
                color = Hijau,
                fontSize = 24.sp,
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
                    String.format(Locale("id", "ID"), "%+.1f%% dalam %d hari", persen, jumlahHari),
                    color = warna,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            NilaiRingkasan("Terendah", ringkasan.terendah, Modifier.weight(1f))
            NilaiRingkasan("Rata-rata", ringkasan.rataRata, Modifier.weight(1f))
            NilaiRingkasan("Tertinggi", ringkasan.tertinggi, Modifier.weight(1f))
        }
    }
}

@Composable
private fun NilaiRingkasan(label: String, nilai: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, color = Abu, fontSize = 11.sp)
        Text(formatRupiah(nilai), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
