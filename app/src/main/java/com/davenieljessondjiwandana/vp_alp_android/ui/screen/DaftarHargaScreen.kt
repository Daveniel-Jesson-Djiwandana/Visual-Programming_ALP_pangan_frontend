package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.HargaItemRow
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KabkotaDropdown

private val Hijau = Color(0xFF2E7D32)
private val Ink = Color(0xFF1B1F1B)
private val Abu = Color(0xFF5F6B5F)


private val dummyKabkota = listOf(
    KabkotaDto("surabayakota", "Kota Surabaya"),
    KabkotaDto("malangkota", "Kota Malang"),
    KabkotaDto("kedirikota", "Kota Kediri"),
    KabkotaDto("sidoarjokab", "Kabupaten Sidoarjo"),
    KabkotaDto("jemberkab", "Kabupaten Jember"),
)

private val dummyHarga = listOf(
    HargaItemDto("1", "Bawang Merah", "kg", "Bumbu", 30333),
    HargaItemDto("2", "Bawang Putih", "kg", "Bumbu", 31833),
    HargaItemDto("3", "Beras Medium", "kg", "Beras", 12645),
    HargaItemDto("4", "Beras Premium", "kg", "Beras", 16166),
    HargaItemDto("5", "Cabe Merah Keriting", "kg", "Bumbu", 51166),
    HargaItemDto("6", "Cabe Rawit Merah", "kg", "Bumbu", 50166),
    HargaItemDto("7", "Daging Ayam Ras", "kg", "Daging", 35500),
    HargaItemDto("8", "Daging Sapi Paha Belakang", "kg", "Daging", 128333),
    HargaItemDto("9", "Gula Kristal Putih", "kg", "Gula", 17750),
    HargaItemDto("10", "Minyak Goreng Curah", "kg", "Minyak Goreng", 21166),
    HargaItemDto("11", "Telur Ayam Ras", "kg", "Telur", 24666),
    HargaItemDto("12", "Tepung Terigu", "kg", "Tepung", 12583),
)

@Composable
fun DaftarHargaScreen() {
    var kabkota by remember { mutableStateOf(dummyKabkota.first()) }
    var query by remember { mutableStateOf("") }

    val tampil = dummyHarga.filter { it.nama.contains(query, ignoreCase = true) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "Harga Bahan Pokok Jatim",
            color = Ink,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))

        KabkotaDropdown(
            daftar = dummyKabkota,
            terpilih = kabkota,
            onPilih = { kabkota = it },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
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

        if (tampil.isEmpty()) {
            Text(
                "Bahan tidak ditemukan",
                color = Abu,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(tampil, key = { it.bahanId }) { item ->
                    HargaItemRow(item)
                    HorizontalDivider()
                }
            }
        }

        Text(
            "Sumber: SISKAPERBAPO Disperindag Jawa Timur · Diperbarui 28 Nov 2026",
            color = Abu,
            fontSize = 11.sp,
        )
    }
}