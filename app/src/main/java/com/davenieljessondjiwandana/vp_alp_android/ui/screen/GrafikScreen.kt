package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.ChipPil
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.GrafikEstimasiAktual
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.GrafikKontribusiBahan
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.JudulLayar
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KartuPesan
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.Memuat
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.PesanGagal
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.TombolUtama
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.kartu
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.GrafikUiState
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.GrafikViewModel

private val TealMuda = Color(0xFFD9EEEC)
private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)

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

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        JudulLayar("Grafik belanja", onKembali = onKembali)

        val pesanError = state.errorMessage
        if (pesanError != null) {
            PesanGagal(pesanError, onCobaLagi = { viewModel.muat() })
        } else if (state.isLoading) {
            Memuat()
        } else if (state.belanja.isEmpty()) {
            KartuPesan("Belum ada riwayat belanja", "Grafik muncul setelah belanja pertamamu selesai.")
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KartuGrafik("Estimasi dan yang dibayar", "${state.belanja.size} belanja terakhir") {
                    GrafikEstimasiAktual(data = state.belanja)
                }
                KartuGrafik("Pengaruh tiap bahan", "Selisih harga dibayar dan estimasi") {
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
            ChipPil(
                label = label,
                terpilih = state.periode == nilai,
                onClick = { onPilihPeriode(nilai) },
                latar = TealMuda,
            )
        }
    }
    Spacer(Modifier.height(16.dp))

    val pesanError = state.errorBahan
    if (pesanError != null) {
        Text(pesanError, color = Ink, fontSize = 15.sp)
        Spacer(Modifier.height(12.dp))
        TombolUtama("Coba lagi", onClick = onCobaLagi)
    } else if (state.isLoadingBahan) {
        Memuat()
    } else if (state.perBahan.isEmpty()) {
        Text("Belum ada data bahan di periode ini", color = Abu, fontSize = 15.sp)
    } else {
        GrafikKontribusiBahan(data = state.perBahan)
    }
}

@Composable
private fun KartuGrafik(judul: String, keterangan: String, isi: @Composable () -> Unit) {
    Column(modifier = Modifier.kartu().padding(16.dp)) {
        Text(judul, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(keterangan, color = Abu, fontSize = 14.sp)
        Spacer(Modifier.height(14.dp))
        isi()
    }
}
