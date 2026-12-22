package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatTanggalPendek

private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)

// Nama daerah yang bisa diganti, dengan tanggal data di bawahnya. Dipakai di Beranda dan Harga.
@Composable
fun HeaderDaerah(
    daftar: List<KabkotaDto>,
    terpilih: KabkotaDto?,
    tanggal: String?,
    onPilih: (KabkotaDto) -> Unit,
    aksi: @Composable () -> Unit = {},
) {
    var terbuka by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)
            .heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            if (terpilih != null) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClickLabel = "Pilih daerah") { terbuka = true }
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            terpilih.nama,
                            color = Ink,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.5).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = Ink)
                    }
                    if (tanggal != null) {
                        Text("Data SISKAPERBAPO, ${formatTanggalPendek(tanggal)}", color = Abu, fontSize = 14.sp)
                    }
                }
            }
            MenuKabkota(terbuka, daftar, onPilih = onPilih, onTutup = { terbuka = false })
        }
        aksi()
    }
}

@Composable
fun MenuKabkota(terbuka: Boolean, daftar: List<KabkotaDto>, onPilih: (KabkotaDto) -> Unit, onTutup: () -> Unit) {
    DropdownMenu(
        expanded = terbuka,
        onDismissRequest = onTutup,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
    ) {
        daftar.forEach { kabkota ->
            DropdownMenuItem(
                text = { Text(kabkota.nama, color = Ink, fontSize = 16.sp) },
                onClick = {
                    onPilih(kabkota)
                    onTutup()
                },
            )
        }
    }
}
