package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto

private val Ink = Color(0xFF10201F)
private val TealMuda = Color(0xFFD9EEEC)

// Pilihan daerah selebar kolom isian, dipakai di Keranjang dan Daftar akun.
@Composable
fun KabkotaDropdown(
    daftar: List<KabkotaDto>,
    terpilih: KabkotaDto,
    onPilih: (KabkotaDto) -> Unit,
    modifier: Modifier = Modifier,
    latar: Color = TealMuda,
) {
    var terbuka by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(latar)
                .clickable(onClickLabel = "Pilih daerah") { terbuka = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                terpilih.nama,
                color = Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = Ink)
        }
        MenuKabkota(terbuka, daftar, onPilih = onPilih, onTutup = { terbuka = false })
    }
}
