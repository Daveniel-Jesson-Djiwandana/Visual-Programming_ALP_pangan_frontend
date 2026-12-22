package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.ChipPil
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.HargaItemCard
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.HeaderDaerah
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KartuPesan
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.Memuat
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.PesanGagal
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.TambahKeranjangDialog
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.kartu
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggal
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.DaftarHargaViewModel

private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)

private const val KategoriSemua = "Semua"
private const val KategoriLain = "Lainnya"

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

    // Dikelompokkan per kategori, urut abjad
    val kelompok = state.daftarHarga
        .filter { it.nama.contains(state.query, ignoreCase = true) }
        .groupBy { it.kategori ?: KategoriLain }
        .toSortedMap()
        .filterKeys { kategori == KategoriSemua || it == kategori }
    val daftarKategori = listOf(KategoriSemua) +
        state.daftarHarga.map { it.kategori ?: KategoriLain }.distinct().sorted()

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        HeaderDaerah(
            daftar = state.daftarKabkota,
            terpilih = state.kabkotaTerpilih,
            tanggal = state.tanggal,
            onPilih = { viewModel.pilihKabkota(it) },
        )
        OutlinedTextField(
            value = state.query,
            onValueChange = { viewModel.ubahQuery(it) },
            placeholder = { Text("Cari bahan", color = Abu) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Ink) },
            singleLine = true,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
            ),
        )
        Spacer(Modifier.height(12.dp))

        if (state.daftarHarga.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(daftarKategori) { label ->
                    ChipPil(label = label, terpilih = kategori == label, onClick = { kategori = label })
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

        val pesanError = state.errorMessage
        val terpilih = state.kabkotaTerpilih
        if (pesanError != null) {
            PesanGagal(pesanError, onCobaLagi = { viewModel.cobaLagi() })
        } else if (state.isLoading) {
            Memuat()
        } else if (state.daftarHarga.isEmpty()) {
            KartuPesan("Belum ada data harga untuk daerah ini")
        } else if (kelompok.isEmpty()) {
            KartuPesan("Bahan tidak ditemukan", "Coba kata lain atau pilih kategori Semua.")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            ) {
                kelompok.forEach { (nama, daftar) ->
                    item(key = nama) {
                        if (kategori == KategoriSemua) {
                            Text(
                                nama,
                                color = Ink,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 10.dp),
                            )
                        }
                        Column(modifier = Modifier.kartu().padding(vertical = 4.dp)) {
                            daftar.forEach { item ->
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
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
                val sumber = state.sumber
                if (sumber != null) {
                    item {
                        Text(
                            "Sumber: $sumber",
                            color = Abu,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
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
    val keterangan = if (tanggal != null) " dari ${formatTanggal(tanggal)}" else ""
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Ink)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Tidak ada koneksi. Ini data tersimpan$keterangan.",
            color = Color.White,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f).padding(vertical = 10.dp),
        )
        TextButton(onClick = onCobaLagi, enabled = enabled) {
            Text("Coba lagi", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
