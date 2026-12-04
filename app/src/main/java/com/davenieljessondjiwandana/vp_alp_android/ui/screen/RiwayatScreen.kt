package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatRingkasanDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggalWaktu
import com.davenieljessondjiwandana.vp_alp_android.util.teksSelisih
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.RiwayatViewModel

private val Hijau = Color(0xFF2E7D32)
private val Ink = Color(0xFF1B1F1B)
private val Abu = Color(0xFF5F6B5F)
private val Merah = Color(0xFFC62828)

@Composable
fun RiwayatScreen(
    onBukaDetail: (String) -> Unit,
    onPerluLogin: () -> Unit,
    viewModel: RiwayatViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.muat()
    }

    LaunchedEffect(state.perluLogin) {
        if (state.perluLogin) {
            onPerluLogin()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Riwayat Belanja", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Perbandingan estimasi dan belanja sebenarnya", color = Abu, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val pesanError = state.errorMessage
            if (pesanError != null) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(pesanError, color = Merah, fontSize = 14.sp, textAlign = TextAlign.Center)
                    Button(
                        onClick = { viewModel.muat() },
                        colors = ButtonDefaults.buttonColors(containerColor = Hijau),
                    ) {
                        Text("Coba lagi")
                    }
                }
            } else if (state.isLoading) {
                CircularProgressIndicator(color = Hijau, modifier = Modifier.align(Alignment.Center))
            } else if (state.daftar.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Belum ada riwayat belanja", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Text(
                        "Riwayat muncul setelah kamu menekan Selesai Belanja di Keranjang",
                        color = Abu,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.daftar, key = { it.id }) { riwayat ->
                        RiwayatCard(riwayat = riwayat, onClick = { onBukaDetail(riwayat.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun RiwayatCard(riwayat: RiwayatRingkasanDto, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    formatTanggalWaktu(riwayat.tanggalSelesai),
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text("${riwayat.jumlahItem} bahan", color = Abu, fontSize = 12.sp)
            }
            Text(riwayat.namaKabkota, color = Abu, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text("Estimasi ${formatRupiah(riwayat.totalEstimasi)}", color = Abu, fontSize = 12.sp)
                    Text(
                        "Sebenarnya ${formatRupiah(riwayat.totalSebenarnya)}",
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Text(
                    teksSelisih(riwayat.selisih),
                    color = if (riwayat.selisih > 0) Merah else Hijau,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
