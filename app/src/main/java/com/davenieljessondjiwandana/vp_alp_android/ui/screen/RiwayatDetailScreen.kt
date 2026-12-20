package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.davenieljessondjiwandana.vp_alp_android.data.dto.ItemRiwayatDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatDetailDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggalWaktu
import com.davenieljessondjiwandana.vp_alp_android.util.teksSelisih
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.RiwayatDetailViewModel
import kotlin.math.roundToInt

private val HijauTua = Color(0xFF1E3A2B)
private val Hijau = Color(0xFF2E6B3F)
private val SageMuda = Color(0xFFEDF3E6)
private val Ink = Color(0xFF1B2A20)
private val Abu = Color(0xFF66736A)
private val Garis = Color(0xFFE2E8DC)
private val Merah = Color(0xFFC62828)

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp)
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
            Text("Detail Riwayat", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val pesanError = state.errorMessage
            val detail = state.detail
            if (pesanError != null) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(pesanError, color = Merah, fontSize = 14.sp, textAlign = TextAlign.Center)
                    Button(
                        onClick = { viewModel.cobaLagi() },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = HijauTua),
                    ) {
                        Text("Coba lagi", color = Color.White)
                    }
                }
            } else if (state.isLoading || detail == null) {
                CircularProgressIndicator(color = HijauTua, modifier = Modifier.align(Alignment.Center))
            } else {
                IsiDetail(detail = detail)
            }
        }
    }
}

@Composable
private fun IsiDetail(detail: RiwayatDetailDto) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SageMuda),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(20.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(formatTanggalWaktu(detail.tanggalSelesai), color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(detail.namaKabkota, color = Abu, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    BarisTotal("Total estimasi", formatRupiah(detail.totalEstimasi), Abu)
                    BarisTotal("Total sebenarnya", formatRupiah(detail.totalSebenarnya), Ink)
                    HorizontalDivider(color = Garis)
                    BarisTotal(
                        "Selisih",
                        teksSelisih(detail.selisih),
                        if (detail.selisih > 0) Merah else Hijau,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Rincian bahan", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        items(detail.items, key = { it.id }) { item ->
            ItemRiwayatRow(item = item)
        }
    }
}

@Composable
private fun BarisTotal(label: String, nilai: String, warnaNilai: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Abu, fontSize = 13.sp)
        Text(nilai, color = warnaNilai, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ItemRiwayatRow(item: ItemRiwayatDto) {
    // Kontribusi per bahan = (harga sebenarnya - harga estimasi) x jumlah
    val kontribusi = ((item.hargaSebenarnya - item.hargaEstimasi) * item.jumlah).roundToInt()
    val estimasiTersedia = item.hargaEstimasi > 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Garis),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    item.namaBahan,
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Text("${formatJumlahRiwayat(item.jumlah)} ${item.satuan}", color = Abu, fontSize = 13.sp)
            }
            val teksEstimasi = if (estimasiTersedia) {
                "Estimasi ${formatRupiah(item.hargaEstimasi)} / ${item.satuan}"
            } else {
                "Estimasi: harga belum tersedia"
            }
            Text(teksEstimasi, color = Abu, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Dibayar ${formatRupiah(item.hargaSebenarnya)} / ${item.satuan}",
                    color = Ink,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                // Tanpa harga estimasi, selisih per bahan tidak bermakna
                if (estimasiTersedia) {
                    Text(
                        teksSelisih(kontribusi),
                        color = if (kontribusi > 0) Merah else Hijau,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

private fun formatJumlahRiwayat(jumlah: Double): String {
    return if (jumlah % 1.0 == 0.0) jumlah.toInt().toString() else jumlah.toString()
}
