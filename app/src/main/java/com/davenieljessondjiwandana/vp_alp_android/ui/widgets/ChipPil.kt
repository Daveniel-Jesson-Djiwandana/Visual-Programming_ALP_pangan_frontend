package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.background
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

private val Teal = Color(0xFF0E7C86)
private val Ink = Color(0xFF10201F)

@Composable
fun ChipPil(label: String, terpilih: Boolean, onClick: () -> Unit, latar: Color = Color.White) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (terpilih) Teal else latar)
            .selectable(selected = terpilih, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            label,
            color = if (terpilih) Color.White else Ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
