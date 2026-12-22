package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatRingkasanDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.UserDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.BarisNilai
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.JudulLayar
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KartuPesan
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.Memuat
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.PesanGagal
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.TombolUtama
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.kartu
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.warnaSelisih
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiahSingkat
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggalWaktu
import com.davenieljessondjiwandana.vp_alp_android.util.teksSelisih
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.ProfilViewModel
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.StatistikBelanja

private val Teal = Color(0xFF0E7C86)
private val TealGaris = Color(0xFF9CCBCD)
private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)
private val Merah = Color(0xFFB3261E)

private val TinggiBatang = 176.dp

@Composable
fun ProfilScreen(
    onKeluar: () -> Unit,
    onPerluLogin: () -> Unit,
    onLihatGrafik: () -> Unit,
    viewModel: ProfilViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    // Dimuat ulang setiap tab dibuka supaya statistik ikut riwayat terbaru.
    LaunchedEffect(Unit) {
        viewModel.muat()
    }

    LaunchedEffect(state.perluLogin) {
        if (state.perluLogin) {
            onPerluLogin()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val user = state.user
        if (user != null) {
            KepalaProfil(user)
        } else {
            JudulLayar("Profil")
        }

        if (state.isLoading) {
            Memuat()
        }

        val pesanError = state.errorMessage
        if (pesanError != null) {
            PesanGagal(pesanError, onCobaLagi = { viewModel.muat() })
        }

        val statistik = state.statistik
        if (statistik != null && statistik.jumlahBelanja == 0) {
            KartuPesan("Belum ada belanja", "Ringkasan muncul setelah belanja pertamamu selesai.")
        } else if (statistik != null) {
            KartuBelanja(statistik, state.belanjaTerakhir, onLihatGrafik)
        }

        KartuAkun(
            namaDaerah = state.namaDaerah,
            onKeluar = {
                viewModel.keluar()
                onKeluar()
            },
        )
    }
}

@Composable
private fun KepalaProfil(user: UserDto) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(72.dp).background(Teal, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                user.nama.take(1).uppercase(),
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Column(modifier = Modifier.padding(start = 16.dp)) {
            Text(
                user.nama,
                color = Ink,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(user.email, color = Abu, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun KartuBelanja(
    statistik: StatistikBelanja,
    belanjaTerakhir: List<RiwayatRingkasanDto>,
    onLihatGrafik: () -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp).kartu().padding(20.dp)) {
        Text("Total ${statistik.jumlahBelanja} kali belanja", color = Abu, fontSize = 15.sp)
        Text(
            formatRupiah(statistik.totalDibelanjakan),
            color = Ink,
            fontSize = 40.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-1.5).sp,
        )
        Spacer(Modifier.height(16.dp))
        BatangBelanja(belanjaTerakhir)
        Spacer(Modifier.height(16.dp))
        BarisNilai("Rata-rata per belanja", formatRupiah(statistik.rataRataBelanja))
        BarisNilai("Lebih hemat dari estimasi", "${statistik.jumlahLebihHemat} dari ${statistik.jumlahBelanja}")
        BarisNilai("Total selisih", teksSelisih(statistik.totalSelisih), warnaSelisih(statistik.totalSelisih))
        Spacer(Modifier.height(14.dp))
        TombolUtama("Lihat grafik belanja", onClick = onLihatGrafik, modifier = Modifier.fillMaxWidth())
    }
}

// Satu batang per belanja, yang terbaru di kanan.
@Composable
private fun BatangBelanja(daftar: List<RiwayatRingkasanDto>) {
    val tertinggi = daftar.maxOfOrNull { it.totalSebenarnya }?.coerceAtLeast(1) ?: return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        daftar.forEachIndexed { index, belanja ->
            val terbaru = index == daftar.lastIndex
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    formatRupiahSingkat(belanja.totalSebenarnya.toLong()).removePrefix("Rp "),
                    color = if (terbaru) Ink else Abu,
                    fontSize = 13.sp,
                    fontWeight = if (terbaru) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((TinggiBatang * (belanja.totalSebenarnya.toFloat() / tertinggi)).coerceAtLeast(6.dp))
                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                        .background(if (terbaru) Teal else TealGaris),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    // "4 Des 2026, 22:30" -> "4 Des"
                    formatTanggalWaktu(belanja.tanggalSelesai).substringBefore(",").substringBeforeLast(" "),
                    color = if (terbaru) Ink else Abu,
                    fontSize = 13.sp,
                    fontWeight = if (terbaru) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun KartuAkun(namaDaerah: String?, onKeluar: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp).kartu()) {
        if (namaDaerah != null) {
            Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp)) {
                BarisNilai("Daerah belanja", namaDaerah)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onKeluar)
                .padding(horizontal = 20.dp)
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Keluar",
                color = Merah,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Merah)
        }
    }
}
