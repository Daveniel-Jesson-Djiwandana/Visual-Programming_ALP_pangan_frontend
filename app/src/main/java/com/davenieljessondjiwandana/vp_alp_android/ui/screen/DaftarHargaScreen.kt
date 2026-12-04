package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.HargaItemRow
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KabkotaDropdown
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.TambahKeranjangDialog
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggal
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.DaftarHargaViewModel

private val Hijau = Color(0xFF2E7D32)
private val Ink = Color(0xFF1B1F1B)
private val Abu = Color(0xFF5F6B5F)
private val Merah = Color(0xFFC62828)

@Composable
fun DaftarHargaScreen(
    onBukaDetail: (HargaItemDto, KabkotaDto) -> Unit,
    onPerluLogin: () -> Unit,
    viewModel: DaftarHargaViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    // Bahan yang sedang dibuka di dialog Tambah ke keranjang (null = dialog tertutup)
    var itemDipilih by remember { mutableStateOf<HargaItemDto?>(null) }

    LaunchedEffect(state.pesanKeranjang) {
        val pesan = state.pesanKeranjang
        if (pesan != null) {
            Toast.makeText(context, pesan, Toast.LENGTH_SHORT).show()
            viewModel.pesanKeranjangSudahTampil()
        }
    }

    LaunchedEffect(state.perluLogin) {
        if (state.perluLogin) {
            onPerluLogin()
        }
    }

    val tampil = state.daftarHarga.filter { it.nama.contains(state.query, ignoreCase = true) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "Harga Bahan Pokok Jatim",
            color = Ink,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))

        val terpilih = state.kabkotaTerpilih
        if (terpilih != null) {
            KabkotaDropdown(
                daftar = state.daftarKabkota,
                terpilih = terpilih,
                onPilih = { viewModel.pilihKabkota(it) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
        }

        OutlinedTextField(
            value = state.query,
            onValueChange = { viewModel.ubahQuery(it) },
            label = { Text("Cari bahan") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Hijau,
                focusedLabelColor = Hijau,
                cursorColor = Hijau,
            ),
        )
        Spacer(Modifier.height(8.dp))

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
                        onClick = { viewModel.cobaLagi() },
                        colors = ButtonDefaults.buttonColors(containerColor = Hijau),
                    ) {
                        Text("Coba lagi")
                    }
                }
            } else if (state.isLoading) {
                CircularProgressIndicator(
                    color = Hijau,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else if (state.daftarHarga.isEmpty()) {
                Text("Belum ada data harga untuk daerah ini", color = Abu, fontSize = 14.sp)
            } else if (tampil.isEmpty()) {
                Text("Bahan tidak ditemukan", color = Abu, fontSize = 14.sp)
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(tampil, key = { it.bahanId }) { item ->
                        HargaItemRow(
                            item = item,
                            onClick = {
                                if (terpilih != null) {
                                    onBukaDetail(item, terpilih)
                                }
                            },
                            onTambahKeranjang = { itemDipilih = item },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }

        val sumber = state.sumber
        val tanggal = state.tanggal
        if (sumber != null) {
            val keterangan = if (tanggal != null) {
                "Sumber: $sumber · Diperbarui ${formatTanggal(tanggal)}"
            } else {
                "Sumber: $sumber"
            }
            Text(keterangan, color = Abu, fontSize = 11.sp)
        }
    }

    val dialogItem = itemDipilih
    val daerah = state.kabkotaTerpilih
    if (dialogItem != null && daerah != null) {
        TambahKeranjangDialog(
            item = dialogItem,
            namaDaerah = daerah.nama,
            onTambah = { jumlah ->
                viewModel.tambahKeKeranjang(dialogItem, jumlah)
                itemDipilih = null
            },
            onBatal = { itemDipilih = null },
        )
    }
}
