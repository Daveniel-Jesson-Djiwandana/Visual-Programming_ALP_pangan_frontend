package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto

private val HijauTua = Color(0xFF1E3A2B)
private val Ink = Color(0xFF1B2A20)
private val Garis = Color(0xFFE2E8DC)

@Composable
fun KabkotaDropdown(
    daftar: List<KabkotaDto>,
    terpilih: KabkotaDto,
    onPilih: (KabkotaDto) -> Unit,
    modifier: Modifier = Modifier,
) {
    var terbuka by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(Color.White)
                .border(1.dp, Garis, CircleShape)
                .clickable { terbuka = true }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = HijauTua, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                terpilih.nama,
                color = Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Pilih daerah", tint = Ink)
        }
        DropdownMenu(
            expanded = terbuka,
            onDismissRequest = { terbuka = false },
            containerColor = Color.White,
        ) {
            daftar.forEach { kabkota ->
                DropdownMenuItem(
                    text = { Text(kabkota.nama, color = Ink) },
                    onClick = {
                        onPilih(kabkota)
                        terbuka = false
                    },
                )
            }
        }
    }
}
