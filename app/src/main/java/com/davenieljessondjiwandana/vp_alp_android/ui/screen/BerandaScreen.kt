package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanItemDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.ChipPil
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KabkotaDropdown
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.SorotanSection
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.BerandaViewModel

private val HijauTua = Color(0xFF1E3A2B)
private val Hijau = Color(0xFF2E6B3F)
private val Sage = Color(0xFFD5E4C8)
private val SageMuda = Color(0xFFEDF3E6)
private val Ink = Color(0xFF1B2A20)
private val Abu = Color(0xFF66736A)
private val Garis = Color(0xFFE2E8DC)
private val Merah = Color(0xFFC62828)

private const val FilterSemua = "Semua"
private const val FilterNaik = "Harga naik"
private const val FilterTurun = "Harga turun"

@Composable
fun BerandaScreen(
    onLihatHarga: () -> Unit,
    onBukaProfil: () -> Unit,
    onBukaDetail: (SorotanItemDto, KabkotaDto) -> Unit,
    viewModel: BerandaViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    var filter by rememberSaveable { mutableStateOf(FilterSemua) }

    LaunchedEffect(Unit) {
        viewModel.muat()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Eco, contentDescription = null, tint = HijauTua, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                "Pangan Jatim",
                color = HijauTua,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Garis, CircleShape)
                    .clickable(onClick = onBukaProfil),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Person,
                    contentDescription = "Profil",
                    tint = Ink,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Column {
            Text("Hai, Selamat Datang!", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Ringkasan perubahan harga bahan pokok", color = Abu, fontSize = 14.sp)
        }

        val kabkota = state.kabkotaTerpilih
        if (kabkota != null) {
            KabkotaDropdown(
                daftar = state.daftarKabkota,
                terpilih = kabkota,
                onPilih = { viewModel.pilihKabkota(it) },
            )
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(FilterSemua, FilterNaik, FilterTurun).forEach { label ->
                ChipPil(label = label, terpilih = filter == label, onClick = { filter = label })
            }
        }

        BannerHero(onLihatHarga = onLihatHarga)

        val pesanError = state.errorMessage
        val sorotan = state.sorotan
        if (pesanError != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(pesanError, color = Merah, fontSize = 14.sp, textAlign = TextAlign.Center)
                Button(
                    onClick = { viewModel.muat() },
                    colors = ButtonDefaults.buttonColors(containerColor = HijauTua),
                    shape = CircleShape,
                ) {
                    Text("Coba lagi", color = Color.White)
                }
            }
        } else if (sorotan != null && kabkota != null) {
            SorotanSection(
                sorotan = sorotan,
                onBukaDetail = { item -> onBukaDetail(item, kabkota) },
                tampilkanNaik = filter != FilterTurun,
                tampilkanTurun = filter != FilterNaik,
            )
        } else {
            Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = HijauTua)
            }
        }
    }
}

@Composable
private fun BannerHero(onLihatHarga: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(SageMuda, Sage))),
    ) {
        // Daun dekorasi di pojok
        Icon(
            Icons.Filled.Eco,
            contentDescription = null,
            tint = Hijau.copy(alpha = 0.18f),
            modifier = Modifier
                .size(140.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 30.dp, y = 30.dp)
                .rotate(-20f),
        )
        Box(
            modifier = Modifier
                .padding(end = 20.dp)
                .size(104.dp)
                .align(Alignment.CenterEnd)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.ShoppingBasket,
                contentDescription = null,
                tint = HijauTua,
                modifier = Modifier.size(56.dp),
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 20.dp, end = 140.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                "Belanja Hemat\nHari Ini",
                color = HijauTua,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Text("Cek harga sebelum ke pasar", color = Abu, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onLihatHarga,
                colors = ButtonDefaults.buttonColors(containerColor = HijauTua),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text("Lihat Harga", color = Color.White, fontSize = 14.sp)
            }
        }
    }
}
