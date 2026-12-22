package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatRingkasanDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.JudulLayar
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KartuPesan
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.Memuat
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.PesanGagal
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.TombolBulat
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.warnaSelisih
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggalWaktu
import com.davenieljessondjiwandana.vp_alp_android.util.teksSelisih
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.RiwayatViewModel

private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)

@Composable
fun RiwayatScreen(
    onBukaDetail: (String) -> Unit,
    onLihatGrafik: () -> Unit,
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

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        JudulLayar("Riwayat belanja") {
            TombolBulat(Icons.Filled.BarChart, "Lihat grafik belanja", onLihatGrafik)
        }

        val pesanError = state.errorMessage
        if (pesanError != null) {
            PesanGagal(pesanError, onCobaLagi = { viewModel.muat() })
        } else if (state.isLoading) {
            Memuat()
        } else if (state.daftar.isEmpty()) {
            KartuPesan("Belum ada riwayat belanja", "Muncul di sini setelah kamu menekan Selesai belanja di Keranjang.")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            ) {
                itemsIndexed(state.daftar, key = { _, riwayat -> riwayat.id }) { index, riwayat ->
                    // Baris pertama dan terakhir dibulatkan, supaya semuanya terlihat sebagai satu kartu.
                    val atas = if (index == 0) 26.dp else 0.dp
                    val bawah = if (index == state.daftar.lastIndex) 26.dp else 0.dp
                    BarisRiwayat(
                        riwayat = riwayat,
                        onClick = { onBukaDetail(riwayat.id) },
                        modifier = Modifier
                            .clip(RoundedCornerShape(topStart = atas, topEnd = atas, bottomStart = bawah, bottomEnd = bawah))
                            .background(Color.White),
                    )
                }
            }
        }
    }
}

@Composable
private fun BarisRiwayat(riwayat: RiwayatRingkasanDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                formatTanggalWaktu(riwayat.tanggalSelesai).substringBefore(","),
                color = Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text("${riwayat.namaKabkota}, ${riwayat.jumlahItem} bahan", color = Abu, fontSize = 14.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                formatRupiah(riwayat.totalSebenarnya),
                color = Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                teksSelisih(riwayat.selisih),
                color = if (riwayat.selisih == 0) Abu else warnaSelisih(riwayat.selisih.toLong()),
                fontSize = 14.sp,
            )
        }
    }
}
