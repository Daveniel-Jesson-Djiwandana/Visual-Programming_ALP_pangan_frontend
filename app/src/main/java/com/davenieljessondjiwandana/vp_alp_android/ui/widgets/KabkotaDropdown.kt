package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto

private val Hijau = Color(0xFF2E7D32)

@Composable
fun KabkotaDropdown(
    daftar: List<KabkotaDto>,
    terpilih: KabkotaDto,
    onPilih: (KabkotaDto) -> Unit,
    modifier: Modifier = Modifier,
) {
    var terbuka by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { terbuka = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Hijau),
        ) {
            Text(terpilih.nama, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Pilih daerah")
        }
        DropdownMenu(
            expanded = terbuka,
            onDismissRequest = { terbuka = false },
            containerColor = Color.White,
        ) {
            daftar.forEach { kabkota ->
                DropdownMenuItem(
                    text = { Text(kabkota.nama) },
                    onClick = {
                        onPilih(kabkota)
                        terbuka = false
                    },
                )
            }
        }
    }
}