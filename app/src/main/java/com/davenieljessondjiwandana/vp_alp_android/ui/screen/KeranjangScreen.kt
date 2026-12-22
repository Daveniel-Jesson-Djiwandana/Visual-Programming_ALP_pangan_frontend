package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.ItemKeranjangDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KeranjangDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatDetailDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.BarisNilai
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.FotoBahan
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.JudulLayar
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KabkotaDropdown
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KartuPesan
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.Memuat
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.PesanGagal
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.TombolUtama
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.kartu
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.warnaSelisih
import com.davenieljessondjiwandana.vp_alp_android.util.formatAngka
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.teksSelisih
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.KeranjangViewModel
import kotlin.math.roundToInt
import kotlin.math.roundToLong


private val Teal = Color(0xFF0E7C86)
private val TealMuda = Color(0xFFD9EEEC)
private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)
private val Garis = Color(0xFFDCE6E5)
private val Merah = Color(0xFFB3261E)

@Composable
fun KeranjangScreen(
    onPerluLogin: () -> Unit,
    viewModel: KeranjangViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    var tampilDialogSelesai by remember { mutableStateOf(false) }
    var tampilKonfirmasiKosongkan by remember { mutableStateOf(false) }

    // Muat ulang setiap kali tab Keranjang dibuka, karena bahan bisa ditambah dari tab Harga.
    LaunchedEffect(Unit) {
        viewModel.muat()
    }

    LaunchedEffect(state.perluLogin) {
        if (state.perluLogin) {
            onPerluLogin()
        }
    }

    // Dialog ditutup setelah server berhasil menyimpan riwayat.
    LaunchedEffect(state.riwayatBaru) {
        if (state.riwayatBaru != null) {
            tampilDialogSelesai = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        JudulLayar("Keranjang") {
            if (state.keranjang != null) {
                TextButton(
                    onClick = { tampilKonfirmasiKosongkan = true },
                    enabled = !state.isMenyimpan,
                ) {
                    Text("Kosongkan", color = Merah, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        val keranjang = state.keranjang
        val riwayatBaru = state.riwayatBaru
        val pesanError = state.errorMessage

        if (state.isLoading) {
            Memuat()
        } else if (riwayatBaru != null) {
            SelesaiBerhasil(riwayat = riwayatBaru, onTutup = { viewModel.tutupPesanSukses() })
        } else if (keranjang == null && pesanError != null) {
            // Gagal memuat belum tentu kosong, jadi jangan tampilkan "keranjang kosong".
            PesanGagal(pesanError, onCobaLagi = { viewModel.muat() })
        } else if (keranjang == null || keranjang.items.isEmpty()) {
            KartuPesan("Keranjang masih kosong", "Tekan tombol + di samping bahan untuk mengisinya.") {
                TombolUtama(
                    "Pakai keranjang terakhir",
                    onClick = { viewModel.pakaiKeranjangTerakhir() },
                    enabled = !state.isMenyimpan,
                )
            }
        } else {
            // Error saat dialog terbuka ditampilkan di dalam dialog, bukan di sini.
            if (pesanError != null && !tampilDialogSelesai) {
                Text(
                    pesanError,
                    color = Merah,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
                )
            }
            IsiKeranjang(
                keranjang = keranjang,
                daftarKabkota = state.daftarKabkota,
                sedangMenyimpan = state.isMenyimpan,
                onPilihKabkota = { viewModel.ubahKabkota(it) },
                onUbahJumlah = { item, jumlahBaru -> viewModel.ubahJumlah(item, jumlahBaru) },
                onHapus = { viewModel.hapusItem(it) },
                onSelesai = {
                    viewModel.hapusError()
                    tampilDialogSelesai = true
                },
                modifier = Modifier.weight(1f),
            )
        }
    }

    val keranjang = state.keranjang
    if (tampilDialogSelesai && keranjang != null) {
        SelesaiBelanjaDialog(
            items = keranjang.items,
            sedangMenyimpan = state.isMenyimpan,
            pesanError = state.errorMessage,
            onBatal = {
                tampilDialogSelesai = false
                viewModel.hapusError()
            },
            onSimpan = { hargaPerBahan, tidakDibeli -> viewModel.selesai(hargaPerBahan, tidakDibeli) },
        )
    }

    if (tampilKonfirmasiKosongkan) {
        AlertDialog(
            onDismissRequest = { tampilKonfirmasiKosongkan = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(26.dp),
            title = { Text("Kosongkan keranjang?", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold) },
            text = { Text("Semua bahan di keranjang akan dihapus.", color = Abu) },
            confirmButton = {
                Button(
                    onClick = {
                        tampilKonfirmasiKosongkan = false
                        viewModel.kosongkan()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Merah),
                ) {
                    Text("Kosongkan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilKonfirmasiKosongkan = false }) {
                    Text("Batal", color = Abu)
                }
            },
        )
    }
}

@Composable
private fun SelesaiBerhasil(riwayat: RiwayatDetailDto, onTutup: () -> Unit) {
    KartuPesan("Belanja tercatat di Riwayat") {
        BarisNilai("Estimasi", formatRupiah(riwayat.totalEstimasi))
        BarisNilai("Dibayar", formatRupiah(riwayat.totalSebenarnya))
        BarisNilai("Selisih", teksSelisih(riwayat.selisih), warnaSelisih(riwayat.selisih.toLong()))
        Spacer(Modifier.height(14.dp))
        TombolUtama("Oke", onClick = onTutup, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun IsiKeranjang(
    keranjang: KeranjangDto,
    daftarKabkota: List<KabkotaDto>,
    sedangMenyimpan: Boolean,
    onPilihKabkota: (KabkotaDto) -> Unit,
    onUbahJumlah: (ItemKeranjangDto, Double) -> Unit,
    onHapus: (ItemKeranjangDto) -> Unit,
    onSelesai: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
        // Kalau daftar daerah gagal dimuat, tetap tampilkan daerah keranjang (tanpa bisa diganti).
        val kabkotaKeranjang = daftarKabkota.firstOrNull { it.kode == keranjang.kabkota }
            ?: KabkotaDto(keranjang.kabkota, keranjang.namaKabkota)
        KabkotaDropdown(
            daftar = daftarKabkota,
            terpilih = kabkotaKeranjang,
            onPilih = onPilihKabkota,
            modifier = Modifier.fillMaxWidth(),
            latar = Color.White,
        )
        Text(
            "Estimasi mengikuti harga di daerah ini",
            color = Abu,
            fontSize = 14.sp,
            modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 12.dp),
        )

        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier.kartu().verticalScroll(rememberScrollState()).padding(vertical = 4.dp),
            ) {
                keranjang.items.forEach { item ->
                    key(item.id) {
                        BarisKeranjang(
                            item = item,
                            enabled = !sedangMenyimpan,
                            onKurang = { onUbahJumlah(item, item.jumlah - 1.0) },
                            onTambah = { onUbahJumlah(item, item.jumlah + 1.0) },
                            onHapus = { onHapus(item) },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Ringkasan total di bawah daftar
        Row(
            modifier = Modifier.kartu().padding(start = 20.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text("Estimasi ${keranjang.items.size} bahan", color = Abu, fontSize = 14.sp)
                Text(
                    formatRupiah(keranjang.totalEstimasi),
                    color = Ink,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.5).sp,
                )
            }
            TombolUtama("Selesai belanja", onClick = onSelesai, enabled = !sedangMenyimpan)
        }
    }
}

@Composable
private fun BarisKeranjang(
    item: ItemKeranjangDto,
    enabled: Boolean,
    onKurang: () -> Unit,
    onTambah: () -> Unit,
    onHapus: () -> Unit,
) {
    val hargaTersedia = item.hargaEstimasi > 0

    Row(modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 4.dp)) {
        FotoBahan(item.namaBahan)
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.padding(end = 12.dp)) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(item.namaBahan, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (hargaTersedia) {
                            "${formatAngka(item.hargaEstimasi.toLong())} per ${item.satuan}"
                        } else {
                            "Harga belum tersedia"
                        },
                        color = Abu,
                        fontSize = 14.sp,
                    )
                }
                Text(
                    if (hargaTersedia) formatAngka(item.subtotal.toLong()) else "-",
                    color = Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TombolJumlah(Icons.Filled.Remove, "Kurangi ${item.namaBahan}", enabled, onKurang)
                Text(
                    "${formatJumlah(item.jumlah)} ${item.satuan}",
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.defaultMinSize(minWidth = 60.dp).padding(horizontal = 4.dp),
                )
                TombolJumlah(Icons.Filled.Add, "Tambah ${item.namaBahan}", enabled, onTambah)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onHapus, enabled = enabled) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Hapus ${item.namaBahan}", tint = Abu)
                }
            }
        }
    }
}

// Area sentuh 48dp dari IconButton, lingkarannya 36dp.
@Composable
private fun TombolJumlah(ikon: ImageVector, keterangan: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) {
        Box(
            modifier = Modifier.size(36.dp).background(TealMuda, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(ikon, contentDescription = keterangan, tint = Ink, modifier = Modifier.size(18.dp))
        }
    }
}

// Konfirmasi harga sebenarnya per satuan. Ini kesempatan terakhir mengoreksi,
// karena riwayat tidak bisa diubah setelah disimpan.
@Composable
private fun SelesaiBelanjaDialog(
    items: List<ItemKeranjangDto>,
    sedangMenyimpan: Boolean,
    pesanError: String?,
    onBatal: () -> Unit,
    onSimpan: (Map<String, Int>, List<String>) -> Unit,
) {
    // Kunci = bahanId. Diisi awal dengan harga estimasi, kosong kalau harga belum tersedia.
    val teksHarga = remember {
        mutableStateMapOf<String, String>().apply {
            items.forEach { item ->
                put(item.bahanId, if (item.hargaEstimasi > 0) item.hargaEstimasi.toString() else "")
            }
        }
    }

    // bahanId yang centangnya dilepas (batal dibeli)
    var tidakDibeli by remember { mutableStateOf(emptySet<String>()) }

    val itemDibeli = items.filter { it.bahanId !in tidakDibeli }
    val hargaPerBahan = itemDibeli.associate { item ->
        item.bahanId to (teksHarga[item.bahanId]?.toIntOrNull() ?: 0)
    }
    val semuaTerisi = hargaPerBahan.values.all { it > 0 }
    // Dibulatkan seperti Math.round di server
    val totalSebenarnya = itemDibeli.sumOf { item ->
        item.jumlah * (hargaPerBahan[item.bahanId] ?: 0)
    }.roundToInt()

    AlertDialog(
        onDismissRequest = {
            if (!sedangMenyimpan) {
                onBatal()
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text("Harga yang dibayar", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    "Isi harga per satuan yang benar-benar dibayar. Hapus centang bahan yang tidak jadi dibeli. Riwayat tidak bisa diubah setelah disimpan.",
                    color = Abu,
                    fontSize = 15.sp,
                )
                items.forEach { item ->
                    val nilai = teksHarga[item.bahanId].orEmpty()
                    val dibeli = item.bahanId !in tidakDibeli
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = dibeli,
                            onCheckedChange = { dicentang ->
                                tidakDibeli = if (dicentang) {
                                    tidakDibeli - item.bahanId
                                } else {
                                    tidakDibeli + item.bahanId
                                }
                            },
                            enabled = !sedangMenyimpan,
                            colors = CheckboxDefaults.colors(checkedColor = Teal),
                            modifier = Modifier.semantics { contentDescription = "${item.namaBahan} dibeli" },
                        )
                        OutlinedTextField(
                            value = nilai,
                            onValueChange = { input ->
                                teksHarga[item.bahanId] = input.filter { it.isDigit() }.take(9)
                            },
                            label = { Text("${item.namaBahan} per ${item.satuan} (${formatJumlah(item.jumlah)} ${item.satuan})") },
                            prefix = { Text("Rp ") },
                            singleLine = true,
                            isError = dibeli && (nilai.toIntOrNull() ?: 0) <= 0,
                            enabled = dibeli && !sedangMenyimpan,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Teal,
                                focusedLabelColor = Teal,
                                cursorColor = Teal,
                            ),
                        )
                    }
                }
                HorizontalDivider(color = Garis)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Total dibayar", color = Ink, fontWeight = FontWeight.SemiBold)
                    Text(formatRupiah(totalSebenarnya), color = Teal, fontWeight = FontWeight.SemiBold)
                }
                if (itemDibeli.isEmpty()) {
                    Text("Minimal satu bahan harus dibeli", color = Merah, fontSize = 14.sp)
                } else if (!semuaTerisi) {
                    Text("Semua harga wajib diisi dan lebih dari 0", color = Merah, fontSize = 14.sp)
                }
                if (pesanError != null) {
                    Text(pesanError, color = Merah, fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSimpan(hargaPerBahan, tidakDibeli.toList()) },
                enabled = itemDibeli.isNotEmpty() && semuaTerisi && !sedangMenyimpan,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Teal),
            ) {
                if (sedangMenyimpan) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Text("Simpan ke riwayat", color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal, enabled = !sedangMenyimpan) {
                Text("Batal", color = Abu)
            }
        },
    )
}

private fun formatJumlah(jumlah: Double): String {
    // 0.1 + 0.2 di Double menjadi 0.30000000000000004, jadi dibulatkan 3 desimal.
    val bulat = (jumlah * 1000).roundToLong() / 1000.0
    return if (bulat % 1.0 == 0.0) bulat.toLong().toString() else bulat.toString()
}
