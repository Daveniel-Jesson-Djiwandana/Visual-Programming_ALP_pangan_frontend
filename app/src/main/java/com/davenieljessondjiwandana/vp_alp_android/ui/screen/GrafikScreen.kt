package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.ChipPil
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.GrafikEstimasiAktual
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.GrafikKontribusiBahan
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.GrafikUiState
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.GrafikViewModel

private val HijauTua = Color(0xFF1E3A2B)
private val Ink = Color(0xFF1B2A20)
private val Abu = Color(0xFF66736A)
private val Garis = Color(0xFFE2E8DC)
private val Merah = Color(0xFFC62828)

// Nilai yang dikirim ke server dan label di chip
private val daftarPeriode = listOf("30" to "30 hari", "90" to "90 hari", "semua" to "Semua")

@Composable
fun GrafikScreen(
    onKembali: () -> Unit,
    onPerluLogin: () -> Unit,
    viewModel: GrafikViewModel = viewModel(),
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onKembali,
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.White, CircleShape)
                    .border(1.dp, Garis, CircleShape),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Ink)
            }
            Spacer(Modifier.width(12.dp))
            Text("Grafik Belanja", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val pesanError = state.errorMessage
            if (pesanError != null) {
                PesanGagal(
                    pesan = pesanError,
                    onCobaLagi = { viewModel.muat() },
                    modifier = Modifier.align(Alignment.Center),
                )
            } else if (state.isLoading) {
                CircularProgressIndicator(color = HijauTua, modifier = Modifier.align(Alignment.Center))
            } else if (state.belanja.isEmpty()) {
                Text(
                    "Belum ada riwayat belanja untuk dianalisis",
                    color = Abu,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    KartuGrafik("Estimasi vs sebenarnya", "${state.belanja.size} belanja terakhir") {
                        GrafikEstimasiAktual(data = state.belanja)
                    }
                    KartuGrafik("Pengaruh tiap bahan", "Selisih harga sebenarnya dan estimasi per bahan") {
                        IsiPerBahan(
                            state = state,
                            onPilihPeriode = { viewModel.pilihPeriode(it) },
                            onCobaLagi = { viewModel.muatPerBahan() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IsiPerBahan(
    state: GrafikUiState,
    onPilihPeriode: (String) -> Unit,
    onCobaLagi: () -> Unit,
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        daftarPeriode.forEach { (nilai, label) ->
            ChipPil(label = label, terpilih = state.periode == nilai, onClick = { onPilihPeriode(nilai) })
        }
    }
    Spacer(Modifier.height(16.dp))

    val pesanError = state.errorBahan
    if (pesanError != null) {
        PesanGagal(pesan = pesanError, onCobaLagi = onCobaLagi, modifier = Modifier.fillMaxWidth())
    } else if (state.isLoadingBahan) {
        Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = HijauTua)
        }
    } else if (state.perBahan.isEmpty()) {
        Text("Belum ada data bahan di periode ini", color = Abu, fontSize = 13.sp)
    } else {
        GrafikKontribusiBahan(data = state.perBahan)
    }
}

@Composable
private fun KartuGrafik(judul: String, keterangan: String, isi: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.dp, Garis, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Text(judul, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(keterangan, color = Abu, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        isi()
    }
}

@Composable
private fun PesanGagal(pesan: String, onCobaLagi: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(pesan, color = Merah, fontSize = 14.sp, textAlign = TextAlign.Center)
        Button(
            onClick = onCobaLagi,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = HijauTua),
        ) {
            Text("Coba lagi", color = Color.White)
        }
    }
}
