package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah

private val Hijau = Color(0xFF2E7D32)
private val Ink = Color(0xFF1B1F1B)
private val Abu = Color(0xFF5F6B5F)

@Composable
fun HargaItemRow(
    item: HargaItemDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // null = tombol keranjang tidak ditampilkan
    onTambahKeranjang: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.nama, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text("per ${item.satuan}", color = Abu, fontSize = 12.sp)
        }
        val harga = item.harga
        if (harga == null) {
            Text("Harga belum tersedia", color = Abu, fontSize = 13.sp)
        } else {
            Text(
                formatRupiah(harga),
                color = Hijau,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        if (onTambahKeranjang != null) {
            IconButton(onClick = onTambahKeranjang) {
                Icon(
                    Icons.Filled.AddShoppingCart,
                    contentDescription = "Tambah ${item.nama} ke keranjang",
                    tint = Hijau,
                )
            }
        }
    }
}
