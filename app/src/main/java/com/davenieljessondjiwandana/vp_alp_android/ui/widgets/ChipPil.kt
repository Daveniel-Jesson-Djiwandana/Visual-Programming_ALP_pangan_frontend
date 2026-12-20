package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val HijauTua = Color(0xFF1E3A2B)
private val Ink = Color(0xFF1B2A20)
private val Garis = Color(0xFFE2E8DC)

@Composable
fun ChipPil(label: String, terpilih: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (terpilih) HijauTua else Color.White)
            .border(1.dp, if (terpilih) HijauTua else Garis, CircleShape)
            .selectable(selected = terpilih, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            label,
            color = if (terpilih) Color.White else Ink,
            fontSize = 14.sp,
            fontWeight = if (terpilih) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}
