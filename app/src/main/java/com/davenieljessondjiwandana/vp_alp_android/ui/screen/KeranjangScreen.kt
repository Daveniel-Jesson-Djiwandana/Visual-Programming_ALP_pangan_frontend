package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KabkotaDropdown
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.teksSelisih
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.KeranjangViewModel
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val HijauTua = Color(0xFF1E3A2B)
private val Hijau = Color(0xFF2E6B3F)
private val Sage = Color(0xFFD5E4C8)
private val SageMuda = Color(0xFFEDF3E6)
private val Ink = Color(0xFF1B2A20)
private val Abu = Color(0xFF66736A)
private val Garis = Color(0xFFE2E8DC)
private val MerahMuda = Color(0xFFFDECEA)
private val Merah = Color(0xFFC62828)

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Keranjang Belanja", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Rencana belanja bahan pokok", color = Abu, fontSize = 14.sp)
            }
            if (state.keranjang != null) {
                TextButton(
                    onClick = { tampilKonfirmasiKosongkan = true },
                    enabled = !state.isMenyimpan,
                ) {
                    Text("Kosongkan", color = Merah)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        val keranjang = state.keranjang
        val riwayatBaru = state.riwayatBaru
        val pesanError = state.errorMessage

        // Error saat dialog terbuka ditampilkan di dalam dialog, bukan di sini.
        if (pesanError != null && !tampilDialogSelesai) {
            Text(pesanError, color = Merah, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }

        if (state.isLoading) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = HijauTua)
            }
        } else if (riwayatBaru != null) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                SelesaiBerhasil(riwayat = riwayatBaru, onTutup = { viewModel.tutupPesanSukses() })
            }
        } else if (keranjang == null && pesanError != null) {
            // Gagal memuat belum tentu kosong, jadi jangan tampilkan "keranjang kosong".
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Button(
                    onClick = { viewModel.muat() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = HijauTua),
                ) {
                    Text("Coba lagi", color = Color.White)
                }
            }
        } else if (keranjang == null || keranjang.items.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                KeranjangKosong(
                    sedangMenyimpan = state.isMenyimpan,
                    onPakaiTerakhir = { viewModel.pakaiKeranjangTerakhir() },
                )
            }
        } else {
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
            shape = RoundedCornerShape(24.dp),
            title = { Text("Kosongkan keranjang?", color = Ink, fontWeight = FontWeight.Bold) },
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
private fun KeranjangKosong(sedangMenyimpan: Boolean, onPakaiTerakhir: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(96.dp).background(Sage, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.ShoppingBag,
                contentDescription = null,
                tint = HijauTua,
                modifier = Modifier.size(44.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("Keranjang belanja masih kosong", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(
            "Tambahkan bahan lewat tombol keranjang di tab Harga",
            color = Abu,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onPakaiTerakhir,
            enabled = !sedangMenyimpan,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = HijauTua),
        ) {
            Text("Pakai keranjang terakhir", color = Color.White)
        }
    }
}

@Composable
private fun SelesaiBerhasil(riwayat: RiwayatDetailDto, onTutup: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = Hijau,
            modifier = Modifier.size(48.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text("Belanja selesai dan tercatat di Riwayat", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text("Estimasi: ${formatRupiah(riwayat.totalEstimasi)}", color = Abu, fontSize = 14.sp)
        Text("Sebenarnya: ${formatRupiah(riwayat.totalSebenarnya)}", color = Abu, fontSize = 14.sp)
        Text(
            teksSelisih(riwayat.selisih),
            color = if (riwayat.selisih > 0) Merah else Hijau,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onTutup,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = HijauTua),
        ) {
            Text("Oke", color = Color.White)
        }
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
    Column(modifier = modifier) {
        // Kalau daftar daerah gagal dimuat, tetap tampilkan daerah keranjang (tanpa bisa diganti).
        val kabkotaKeranjang = daftarKabkota.firstOrNull { it.kode == keranjang.kabkota }
            ?: KabkotaDto(keranjang.kabkota, keranjang.namaKabkota)
        KabkotaDropdown(
            daftar = daftarKabkota,
            terpilih = kabkotaKeranjang,
            onPilih = onPilihKabkota,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "Ganti daerah akan menghitung ulang harga estimasi semua bahan",
            color = Abu,
            fontSize = 11.sp,
        )

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(keranjang.items, key = { it.id }) { item ->
                ItemKeranjangCard(
                    item = item,
                    enabled = !sedangMenyimpan,
                    onKurang = { onUbahJumlah(item, item.jumlah - 1.0) },
                    onTambah = { onUbahJumlah(item, item.jumlah + 1.0) },
                    onHapus = { onHapus(item) },
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Ringkasan total di bawah daftar
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SageMuda),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Total Estimasi (${keranjang.items.size} bahan)", color = Abu, fontSize = 12.sp)
                    Text(
                        text = formatRupiah(keranjang.totalEstimasi),
                        color = Ink,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Button(
                    onClick = onSelesai,
                    enabled = !sedangMenyimpan,
                    colors = ButtonDefaults.buttonColors(containerColor = HijauTua),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                ) {
                    Text("Selesai Belanja", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ItemKeranjangCard(
    item: ItemKeranjangDto,
    enabled: Boolean,
    onKurang: () -> Unit,
    onTambah: () -> Unit,
    onHapus: () -> Unit,
) {
    val hargaTersedia = item.hargaEstimasi > 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Garis),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.namaBahan, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    val keteranganHarga = if (hargaTersedia) {
                        "Estimasi: ${formatRupiah(item.hargaEstimasi)} / ${item.satuan}"
                    } else {
                        "Harga belum tersedia"
                    }
                    Text(keteranganHarga, color = Abu, fontSize = 12.sp)
                }
                IconButton(
                    onClick = onHapus,
                    enabled = enabled,
                    modifier = Modifier.size(32.dp).background(MerahMuda, CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus item",
                        tint = Merah,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onKurang,
                        enabled = enabled,
                        modifier = Modifier.size(32.dp).background(SageMuda, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Kurangi",
                            tint = Ink,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = "${formatJumlah(item.jumlah)} ${item.satuan}",
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    IconButton(
                        onClick = onTambah,
                        enabled = enabled,
                        modifier = Modifier.size(32.dp).background(SageMuda, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah",
                            tint = HijauTua,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Text(
                    text = if (hargaTersedia) formatRupiah(item.subtotal) else "-",
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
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
        shape = RoundedCornerShape(24.dp),
        title = {
            Text("Harga Sebenarnya", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
                    fontSize = 13.sp,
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
                            colors = CheckboxDefaults.colors(checkedColor = HijauTua),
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
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = HijauTua,
                                focusedLabelColor = HijauTua,
                                cursorColor = HijauTua,
                            ),
                        )
                    }
                }
                HorizontalDivider(color = Garis)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Total Sebenarnya:", color = Ink, fontWeight = FontWeight.SemiBold)
                    Text(formatRupiah(totalSebenarnya), color = HijauTua, fontWeight = FontWeight.Bold)
                }
                if (itemDibeli.isEmpty()) {
                    Text("Minimal satu bahan harus dibeli", color = Merah, fontSize = 12.sp)
                } else if (!semuaTerisi) {
                    Text("Semua harga wajib diisi dan lebih dari 0", color = Merah, fontSize = 12.sp)
                }
                if (pesanError != null) {
                    Text(pesanError, color = Merah, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSimpan(hargaPerBahan, tidakDibeli.toList()) },
                enabled = itemDibeli.isNotEmpty() && semuaTerisi && !sedangMenyimpan,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = HijauTua),
            ) {
                if (sedangMenyimpan) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Text("Simpan ke Riwayat", color = Color.White)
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
