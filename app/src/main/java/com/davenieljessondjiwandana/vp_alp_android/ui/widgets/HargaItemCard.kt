package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah
import com.davenieljessondjiwandana.vp_alp_android.util.gambarBahan

private val HijauTua = Color(0xFF1E3A2B)
private val Hijau = Color(0xFF2E6B3F)
private val Sage = Color(0xFFD5E4C8)
private val SageMuda = Color(0xFFEDF3E6)
private val Ink = Color(0xFF1B2A20)
private val Abu = Color(0xFF66736A)
private val Garis = Color(0xFFE2E8DC)

// Kartu bahan untuk grid Daftar Harga. Kalau foto bahan tidak ada, pakai huruf awal nama bahan.
@Composable
fun HargaItemCard(
    item: HargaItemDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // null = tombol keranjang tidak ditampilkan
    onTambahKeranjang: (() -> Unit)? = null,
) {
    val bentuk = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .clip(bentuk)
            .background(Color.White)
            .border(1.dp, Garis, bentuk)
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        val gambar = gambarBahan(item.nama)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .clip(RoundedCornerShape(16.dp))
                .then(
                    if (gambar != null) Modifier.background(Color.White)
                    else Modifier.background(Brush.linearGradient(listOf(SageMuda, Sage))),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (gambar != null) {
                Image(
                    painter = painterResource(gambar),
                    contentDescription = item.nama,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .padding(4.dp),
                )
            } else {
                Text(
                    item.nama.take(1).uppercase(),
                    color = HijauTua,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            val kategori = item.kategori
            if (kategori != null) {
                Text(
                    kategori,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(Hijau)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            item.nama,
            color = Ink,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            minLines = 2,
            lineHeight = 18.sp,
            overflow = TextOverflow.Ellipsis,
        )
        Text("per ${item.satuan}", color = Abu, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val harga = item.harga
            if (harga == null) {
                Text("Belum tersedia", color = Abu, fontSize = 12.sp, modifier = Modifier.weight(1f))
            } else {
                Text(
                    formatRupiah(harga),
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
            }
            if (onTambahKeranjang != null) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(HijauTua)
                        .clickable(onClick = onTambahKeranjang),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.ShoppingBag,
                        contentDescription = "Tambah ${item.nama} ke keranjang",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
