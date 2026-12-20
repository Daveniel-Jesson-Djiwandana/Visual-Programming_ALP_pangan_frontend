package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.teksSelisih
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.ProfilViewModel
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.StatistikBelanja

private val HijauTua = Color(0xFF1E3A2B)
private val Hijau = Color(0xFF2E6B3F)
private val Sage = Color(0xFFD5E4C8)
private val SageMuda = Color(0xFFEDF3E6)
private val Ink = Color(0xFF1B2A20)
private val Abu = Color(0xFF66736A)
private val Garis = Color(0xFFE2E8DC)
private val Merah = Color(0xFFC62828)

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
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Profil", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)

        val user = state.user
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = HijauTua)
            }
        } else if (user != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(SageMuda, Sage)))
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(HijauTua),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        user.nama.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(user.nama, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(user.email, color = Abu, fontSize = 13.sp)
                }
            }
        }

        val pesanError = state.errorMessage
        if (pesanError != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(pesanError, color = Merah, fontSize = 14.sp, textAlign = TextAlign.Center)
                Button(
                    onClick = { viewModel.muat() },
                    colors = ButtonDefaults.buttonColors(containerColor = HijauTua),
                    shape = CircleShape,
                ) {
                    Text("Coba lagi", color = Color.White)
                }
            }
        }

        val statistik = state.statistik
        if (statistik != null) {
            KartuStatistik(statistik = statistik, onLihatGrafik = onLihatGrafik)
        }

        OutlinedButton(
            onClick = {
                viewModel.keluar()
                onKeluar()
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = CircleShape,
            border = BorderStroke(1.dp, Merah),
        ) {
            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = Merah, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Keluar", color = Merah, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun KartuStatistik(statistik: StatistikBelanja, onLihatGrafik: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Statistik Belanja", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KotakStatistik(
                ikon = Icons.Outlined.Receipt,
                label = "Jumlah belanja",
                nilai = "${statistik.jumlahBelanja} kali",
                modifier = Modifier.weight(1f),
            )
            KotakStatistik(
                ikon = Icons.Outlined.Payments,
                label = "Total dibelanjakan",
                nilai = formatRupiah(statistik.totalDibelanjakan),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KotakStatistik(
                ikon = Icons.Outlined.ShowChart,
                label = "Rata-rata per belanja",
                nilai = formatRupiah(statistik.rataRataBelanja),
                modifier = Modifier.weight(1f),
            )
            KotakStatistik(
                ikon = Icons.Outlined.Savings,
                label = "Lebih hemat dari estimasi",
                nilai = "${statistik.jumlahLebihHemat} kali",
                modifier = Modifier.weight(1f),
            )
        }
        val warnaSelisih = if (statistik.totalSelisih > 0) Merah else Hijau
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(warnaSelisih.copy(alpha = 0.1f))
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Total selisih", color = Ink, fontSize = 14.sp)
            Text(
                teksSelisih(statistik.totalSelisih),
                color = warnaSelisih,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Button(
            onClick = onLihatGrafik,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HijauTua),
            shape = CircleShape,
        ) {
            Text("Lihat grafik belanja", color = Color.White, fontSize = 14.sp)
        }
    }
}

@Composable
private fun KotakStatistik(ikon: ImageVector, label: String, nilai: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.dp, Garis, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(SageMuda),
            contentAlignment = Alignment.Center,
        ) {
            Icon(ikon, contentDescription = null, tint = HijauTua, modifier = Modifier.size(18.dp))
        }
        Text(label, color = Abu, fontSize = 12.sp, minLines = 2, lineHeight = 15.sp)
        Text(nilai, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}
