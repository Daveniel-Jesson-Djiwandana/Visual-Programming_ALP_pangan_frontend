package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatAngka

private val TealMuda = Color(0xFFD9EEEC)
private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)

// Satu baris bahan di Daftar Harga.
@Composable
fun HargaItemCard(
    item: HargaItemDto,
    onClick: () -> Unit,
    onTambahKeranjang: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 8.dp, end = 10.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FotoBahan(item.nama)
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.nama, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text("per ${item.satuan}", color = Abu, fontSize = 14.sp)
        }
        Spacer(Modifier.width(8.dp))
        val harga = item.harga
        if (harga == null) {
            Text("Belum ada", color = Abu, fontSize = 14.sp)
        } else {
            Text(formatAngka(harga.toLong()), color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(TealMuda)
                .clickable(onClick = onTambahKeranjang),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Tambah ${item.nama} ke keranjang", tint = Ink)
        }
    }
}
