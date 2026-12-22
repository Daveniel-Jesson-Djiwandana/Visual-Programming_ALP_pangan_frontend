package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.util.gambarBahan

private val Teal = Color(0xFF0E7C86)
private val TealMuda = Color(0xFFD9EEEC)
private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)

// Bagian kecil yang dipakai hampir semua layar.

fun Modifier.kartu(): Modifier = fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Color.White)

// Belanja lebih hemat ditandai teal, selain itu warna teks biasa.
fun warnaSelisih(selisih: Long): Color = if (selisih < 0) Teal else Ink

@Composable
fun JudulLayar(
    judul: String,
    subjudul: String? = null,
    onKembali: (() -> Unit)? = null,
    aksi: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (onKembali != null) 16.dp else 20.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onKembali != null) {
            TombolBulat(Icons.AutoMirrored.Filled.ArrowBack, "Kembali", onKembali)
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                judul,
                color = Ink,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp,
            )
            if (subjudul != null) {
                Text(subjudul, color = Abu, fontSize = 14.sp)
            }
        }
        aksi()
    }
}

@Composable
fun TombolBulat(ikon: ImageVector, keterangan: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(ikon, contentDescription = keterangan, tint = Ink)
    }
}

// Foto bahan di kotak teal muda. Kalau fotonya tidak ada, pakai huruf awal nama bahan.
@Composable
fun FotoBahan(nama: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(58.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(TealMuda),
        contentAlignment = Alignment.Center,
    ) {
        val gambar = gambarBahan(nama)
        if (gambar != null) {
            Image(
                painter = painterResource(gambar),
                contentDescription = null,
                // Latar putih foto ikut berwarna teal muda
                colorFilter = ColorFilter.tint(TealMuda, BlendMode.Multiply),
            )
        } else {
            Text(nama.take(1).uppercase(), color = Teal, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun KartuPesan(judul: String, keterangan: String? = null, aksi: (@Composable () -> Unit)? = null) {
    Column(modifier = Modifier.padding(horizontal = 16.dp).kartu().padding(20.dp)) {
        Text(judul, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        if (keterangan != null) {
            Spacer(Modifier.height(4.dp))
            Text(keterangan, color = Abu, fontSize = 15.sp)
        }
        if (aksi != null) {
            Spacer(Modifier.height(16.dp))
            aksi()
        }
    }
}

@Composable
fun PesanGagal(pesan: String, onCobaLagi: () -> Unit) {
    KartuPesan(pesan) { TombolUtama("Coba lagi", onClick = onCobaLagi) }
}

@Composable
fun Memuat() {
    Box(modifier = Modifier.fillMaxWidth().height(320.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Teal)
    }
}

@Composable
fun TombolUtama(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    sedangProses: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !sedangProses,
        modifier = modifier.heightIn(min = 50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = Color.White),
    ) {
        if (sedangProses) {
            CircularProgressIndicator(color = Teal, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
        } else {
            Text(teks, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun BarisNilai(label: String, nilai: String, warna: Color = Ink) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
        Text(label, color = Abu, fontSize = 15.sp, modifier = Modifier.weight(1f).padding(end = 12.dp))
        Text(nilai, color = warna, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

// Wajib menurut lisensi CC BY 2.0, tampil di setiap layar yang memakai foto_cabe.
@Composable
fun KreditFoto(modifier: Modifier = Modifier) {
    val gayaLink = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))
    Text(
        buildAnnotatedString {
            append("Foto cabe: ")
            withLink(LinkAnnotation.Url("https://www.flickr.com/photos/around_the_corner/11775958146", gayaLink)) {
                append("xia.aike")
            }
            append(", ")
            withLink(LinkAnnotation.Url("https://creativecommons.org/licenses/by/2.0/", gayaLink)) {
                append("CC BY 2.0")
            }
            append(", dipotong dan diretus")
        },
        color = Abu,
        fontSize = 12.sp,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 14.dp),
    )
}
