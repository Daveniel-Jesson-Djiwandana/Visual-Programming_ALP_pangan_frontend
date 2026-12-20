package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.HargaItemCard
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KabkotaDropdown
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.TambahKeranjangDialog
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggal
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.DaftarHargaViewModel

private val HijauTua = Color(0xFF1E3A2B)
private val Ink = Color(0xFF1B2A20)
private val Abu = Color(0xFF66736A)
private val Garis = Color(0xFFE2E8DC)
private val Merah = Color(0xFFC62828)
private val KuningMuda = Color(0xFFFFF4D6)

private const val KategoriSemua = "Semua"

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
    var kategori by rememberSaveable { mutableStateOf(KategoriSemua) }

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

    val daftarKategori = listOf(KategoriSemua) +
        state.daftarHarga.mapNotNull { it.kategori }.distinct().sorted()
    val tampil = state.daftarHarga.filter { item ->
        val cocokNama = item.nama.contains(state.query, ignoreCase = true)
        val cocokKategori = kategori == KategoriSemua || item.kategori == kategori
        cocokNama && cocokKategori
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 16.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text("Daftar Harga", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Harga Bahan Pokok Jatim", color = Abu, fontSize = 14.sp)
            Spacer(Modifier.height(14.dp))

            val terpilih = state.kabkotaTerpilih
            if (terpilih != null) {
                KabkotaDropdown(
                    daftar = state.daftarKabkota,
                    terpilih = terpilih,
                    onPilih = { viewModel.pilihKabkota(it) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
            }

            OutlinedTextField(
                value = state.query,
                onValueChange = { viewModel.ubahQuery(it) },
                placeholder = { Text("Cari bahan", color = Abu) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Abu) },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HijauTua,
                    unfocusedBorderColor = Garis,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = Ink,
                    unfocusedTextColor = Ink,
                    cursorColor = HijauTua,
                ),
            )
        }
        Spacer(Modifier.height(12.dp))

        if (daftarKategori.size > 1) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(daftarKategori) { label ->
                    ChipKategori(label = label, terpilih = kategori == label, onClick = { kategori = label })
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        if (state.isOffline && state.errorMessage == null) {
            BannerOffline(
                tanggal = state.tanggal,
                enabled = !state.isLoading,
                onCobaLagi = { viewModel.cobaLagi() },
            )
            Spacer(Modifier.height(12.dp))
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val pesanError = state.errorMessage
            if (pesanError != null) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 20.dp),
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
                CircularProgressIndicator(
                    color = HijauTua,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else if (state.daftarHarga.isEmpty()) {
                Text(
                    "Belum ada data harga untuk daerah ini",
                    color = Abu,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            } else if (tampil.isEmpty()) {
                Text(
                    "Bahan tidak ditemukan",
                    color = Abu,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            } else {
                val terpilih = state.kabkotaTerpilih
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(tampil, key = { it.bahanId }) { item ->
                        HargaItemCard(
                            item = item,
                            onClick = {
                                if (terpilih != null) {
                                    onBukaDetail(item, terpilih)
                                }
                            },
                            onTambahKeranjang = { itemDipilih = item },
                        )
                    }
                    val sumber = state.sumber
                    val tanggal = state.tanggal
                    if (sumber != null) {
                        item(span = { GridItemSpan(2) }) {
                            val keterangan = if (tanggal != null) {
                                "Sumber: $sumber · Diperbarui ${formatTanggal(tanggal)}"
                            } else {
                                "Sumber: $sumber"
                            }
                            Text(keterangan, color = Abu, fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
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

@Composable
private fun BannerOffline(tanggal: String?, enabled: Boolean, onCobaLagi: () -> Unit) {
    val keterangan = if (tanggal != null) " (${formatTanggal(tanggal)})" else ""
    Row(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .background(KuningMuda, RoundedCornerShape(14.dp))
            .padding(start = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Mode offline, menampilkan data tersimpan$keterangan",
            color = Ink,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onCobaLagi, enabled = enabled) {
            Text("Coba lagi", color = HijauTua, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ChipKategori(label: String, terpilih: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (terpilih) HijauTua else Color.White)
            .border(1.dp, if (terpilih) HijauTua else Garis, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            label,
            color = if (terpilih) Color.White else Ink,
            fontSize = 14.sp,
            fontWeight = if (terpilih) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}
