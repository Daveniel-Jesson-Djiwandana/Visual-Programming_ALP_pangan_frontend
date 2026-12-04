package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.repository.SorotanDummy
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.SorotanSection

private val Ink = Color(0xFF1B1F1B)
private val Abu = Color(0xFF5F6B5F)
private val Merah = Color(0xFFC62828)

@Composable
fun BerandaScreen(onKeluar: () -> Unit) {
    val sorotan = SorotanDummy.data

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Beranda", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = onKeluar) {
                Text("Keluar", color = Merah)
            }
        }
        Text("Ringkasan perubahan harga bahan pokok", color = Abu, fontSize = 14.sp)
        SorotanSection(sorotan = sorotan)
    }
}