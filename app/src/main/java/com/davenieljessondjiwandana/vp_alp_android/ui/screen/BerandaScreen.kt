package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanItemDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.FotoBahan
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.HeaderDaerah
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KartuPerubahanUtama
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KartuPesan
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KreditFoto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.Memuat
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.PesanGagal
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.TambahKeranjangDialog
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.TombolBulat
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.kartu
import com.davenieljessondjiwandana.vp_alp_android.util.formatAngka
import com.davenieljessondjiwandana.vp_alp_android.util.formatPersenBulat
import com.davenieljessondjiwandana.vp_alp_android.util.fotoBesarBahan
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.BerandaViewModel

private val Teal = Color(0xFF0E7C86)
private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)

@Composable
fun BerandaScreen(
    onLihatHarga: () -> Unit,
    onBukaDetail: (SorotanItemDto, KabkotaDto) -> Unit,
    onPerluLogin: () -> Unit,
    viewModel: BerandaViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var dialogTerbuka by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.muat()
        viewModel.muatJumlahKeranjang()
    }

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

    val kabkota = state.kabkotaTerpilih
    val berita = state.berita

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp),
    ) {
        HeaderDaerah(
            daftar = state.daftarKabkota,
            terpilih = kabkota,
            tanggal = state.sorotan?.tanggalTerbaru,
            onPilih = { viewModel.pilihKabkota(it) },
        ) {
            TombolBulat(Icons.Filled.Search, "Cari bahan", onLihatHarga)
        }

        val pesanError = state.errorMessage
        val sorotan = state.sorotan
        if (pesanError != null) {
            PesanGagal(pesanError, onCobaLagi = { viewModel.muat() })
        } else if (sorotan == null || kabkota == null) {
            Memuat()
        } else if (berita == null && state.perubahan.isEmpty()) {
            val pesan = if (sorotan.tanggalPembanding == null) {
                "Belum ada data harga yang bisa dibandingkan di daerah ini."
            } else {
                "Belum ada harga yang berubah belakangan ini."
            }
            KartuPesan(pesan)
        } else {
            if (berita != null) {
                KartuPerubahanUtama(
                    berita = berita,
                    grafik = state.grafikUtama,
                    onClick = { onBukaDetail(berita.item, kabkota) },
                    onTambah = { dialogTerbuka = true },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            if (state.perubahan.isNotEmpty()) {
                DaftarPerubahan(state.perubahan, onBukaDetail = { onBukaDetail(it, kabkota) })
            }
            if (berita != null && fotoBesarBahan(berita.item.nama) != null) {
                KreditFoto()
            }
        }
    }

    if (dialogTerbuka && berita != null && kabkota != null) {
        val item = berita.item
        // Harga di dialog adalah harga terbaru. Berita bisa berasal dari hari sebelumnya, tetapi setelah itu
        // harganya tidak berubah untuk bahan mana pun, jadi nilainya sama.
        TambahKeranjangDialog(
            item = HargaItemDto(item.bahanId, item.nama, item.satuan, kategori = null, harga = item.hargaTerbaru),
            namaDaerah = kabkota.nama,
            onTambah = { jumlah ->
                viewModel.tambahKeKeranjang(item, jumlah)
                dialogTerbuka = false
            },
            onBatal = { dialogTerbuka = false },
        )
    }
}

@Composable
private fun DaftarPerubahan(items: List<SorotanItemDto>, onBukaDetail: (SorotanItemDto) -> Unit) {
    Text(
        "Berubah minggu ini",
        color = Ink,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp),
    )
    Column(modifier = Modifier.padding(horizontal = 16.dp).kartu().padding(vertical = 4.dp)) {
        items.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onBukaDetail(item) }
                    .padding(start = 8.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FotoBahan(item.nama)
                Spacer(Modifier.width(13.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.nama, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Minggu lalu ${formatAngka(item.hargaPembanding.toLong())}",
                        color = Abu,
                        fontSize = 14.sp,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        formatAngka(item.hargaTerbaru.toLong()),
                        color = Ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        formatPersenBulat(item.persen),
                        color = if (item.persen < 0) Teal else Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
