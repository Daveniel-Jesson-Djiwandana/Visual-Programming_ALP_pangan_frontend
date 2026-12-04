package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.ItemKeranjangDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KabkotaDropdown
import java.text.NumberFormat
import java.util.Locale

private val Hijau = Color(0xFF2E7D32)
private val Ink = Color(0xFF1B1F1B)
private val Abu = Color(0xFF5F6B5F)
private val Merah = Color(0xFFC62828)

private val dummyKabkotaKeranjang = listOf(
    KabkotaDto("surabayakota", "Kota Surabaya"),
    KabkotaDto("malangkota", "Kota Malang"),
    KabkotaDto("kedirikota", "Kota Kediri"),
    KabkotaDto("sidoarjokab", "Kabupaten Sidoarjo"),
    KabkotaDto("jemberkab", "Kabupaten Jember"),
)

private val initialDummyKeranjang = listOf(
    ItemKeranjangDto("k1", "3", "Beras Medium", "kg", 5.0, 12645),
    ItemKeranjangDto("k2", "11", "Telur Ayam Ras", "kg", 2.0, 24666),
    ItemKeranjangDto("k3", "1", "Bawang Merah", "kg", 1.0, 30333),
    ItemKeranjangDto("k4", "10", "Minyak Goreng Curah", "kg", 2.0, 21166),
)

@Composable
fun KeranjangScreen() {
    var kabkota by remember { mutableStateOf(dummyKabkotaKeranjang.first()) }
    var daftarItem by remember { mutableStateOf(initialDummyKeranjang) }
    var showSelesaiDialog by remember { mutableStateOf(false) }
    var transaksiBerhasil by remember { mutableStateOf(false) }

    val totalEstimasi = daftarItem.sumOf { it.subtotalEstimasi }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Keranjang Belanja",
                    color = Ink,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Rencana belanja bahan pokok",
                    color = Abu,
                    fontSize = 13.sp,
                )
            }
            if (daftarItem.isEmpty()) {
                TextButton(onClick = {
                    daftarItem = initialDummyKeranjang
                    transaksiBerhasil = false
                }) {
                    Text("Muat Contoh", color = Hijau, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        KabkotaDropdown(
            daftar = dummyKabkotaKeranjang,
            terpilih = kabkota,
            onPilih = { kabkota = it },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(12.dp))

        if (daftarItem.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (transaksiBerhasil) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Hijau,
                        modifier = Modifier.size(48.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Belanja selesai & tercatat di Riwayat!",
                        color = Ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Tekan 'Muat Contoh' di kanan atas untuk simulasi ulang",
                        color = Abu,
                        fontSize = 13.sp,
                    )
                } else {
                    Text(
                        text = "Keranjang belanja masih kosong",
                        color = Ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "Tambahkan bahan dari menu Daftar Harga",
                        color = Abu,
                        fontSize = 13.sp,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(daftarItem, key = { it.id }) { item ->
                    ItemKeranjangCard(
                        item = item,
                        onKurang = {
                            if (item.jumlah > 1.0) {
                                daftarItem = daftarItem.map {
                                    if (it.id == item.id) it.copy(jumlah = it.jumlah - 1.0) else it
                                }
                            } else {
                                daftarItem = daftarItem.filterNot { it.id == item.id }
                            }
                        },
                        onTambah = {
                            daftarItem = daftarItem.map {
                                if (it.id == item.id) it.copy(jumlah = it.jumlah + 1.0) else it
                            }
                        },
                        onHapus = {
                            daftarItem = daftarItem.filterNot { it.id == item.id }
                        },
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Total Estimasi (${daftarItem.size} bahan)", color = Abu, fontSize = 12.sp)
                    Text(
                        text = formatRupiah(totalEstimasi),
                        color = Ink,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Button(
                    onClick = { showSelesaiDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Hijau),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Text("Selesai Belanja", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showSelesaiDialog) {
        SelesaiBelanjaDialog(
            daftarItem = daftarItem,
            onDismiss = { showSelesaiDialog = false },
            onKonfirmasi = {
                showSelesaiDialog = false
                daftarItem = emptyList()
                transaksiBerhasil = true
            },
        )
    }
}

@Composable
private fun ItemKeranjangCard(
    item: ItemKeranjangDto,
    onKurang: () -> Unit,
    onTambah: () -> Unit,
    onHapus: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.namaBahan,
                        color = Ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Estimasi: ${formatRupiah(item.hargaEstimasi)} / ${item.satuan}",
                        color = Abu,
                        fontSize = 12.sp,
                    )
                }
                IconButton(onClick = onHapus, modifier = Modifier.size(28.dp)) {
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
                    OutlinedButton(
                        onClick = onKurang,
                        modifier = Modifier.size(32.dp),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(8.dp),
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
                    OutlinedButton(
                        onClick = onTambah,
                        modifier = Modifier.size(32.dp),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah",
                            tint = Hijau,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Text(
                    text = formatRupiah(item.subtotalEstimasi),
                    color = Hijau,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun SelesaiBelanjaDialog(
    daftarItem: List<ItemKeranjangDto>,
    onDismiss: () -> Unit,
    onKonfirmasi: () -> Unit,
) {
    val hargaAktualMap = remember {
        mutableStateMapOf<String, String>().apply {
            daftarItem.forEach { put(it.id, it.hargaEstimasi.toString()) }
        }
    }

    val totalSebenarnya = daftarItem.sumOf { item ->
        val hargaSatuanAktual = hargaAktualMap[item.id]?.toIntOrNull() ?: item.hargaEstimasi
        (item.jumlah * hargaSatuanAktual).toInt()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "Konfirmasi Harga Sebenarnya",
                color = Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Sesuaikan harga satuan aktual saat belanja di pasar:",
                    color = Abu,
                    fontSize = 13.sp,
                )
                daftarItem.forEach { item ->
                    OutlinedTextField(
                        value = hargaAktualMap[item.id] ?: "",
                        onValueChange = { input ->
                            hargaAktualMap[item.id] = input.filter { it.isDigit() }
                        },
                        label = { Text("${item.namaBahan} (${formatJumlah(item.jumlah)} ${item.satuan})") },
                        prefix = { Text("Rp ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Hijau,
                            focusedLabelColor = Hijau,
                            cursorColor = Hijau,
                        ),
                    )
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Total Sebenarnya:", color = Ink, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = formatRupiah(totalSebenarnya),
                        color = Hijau,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onKonfirmasi,
                colors = ButtonDefaults.buttonColors(containerColor = Hijau),
            ) {
                Text("Simpan ke Riwayat", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Abu)
            }
        },
    )
}

private fun formatRupiah(nominal: Int): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(nominal)
}

private fun formatJumlah(jumlah: Double): String {
    return if (jumlah % 1.0 == 0.0) jumlah.toInt().toString() else jumlah.toString()
}