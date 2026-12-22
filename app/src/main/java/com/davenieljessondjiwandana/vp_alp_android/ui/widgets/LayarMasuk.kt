package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.R

private val Teal = Color(0xFF0E7C86)
private val TealMuda = Color(0xFFD9EEEC)
private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)

// Kerangka layar Masuk dan Daftar akun: rak foto bahan di atas, lembar putih berisi form di bawah.
// Tinggi lembar mengikuti isi form, sisanya untuk rak. Saat keyboard terbuka, rak yang mengecil.
@Composable
fun LayarMasuk(
    judul: String,
    subjudul: String,
    diDaftar: Boolean,
    onPindah: () -> Unit,
    isi: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().background(TealMuda).statusBarsPadding()) {
        Image(
            painter = painterResource(R.drawable.rak_bahan),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color.White)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                judul,
                color = Ink,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.8).sp,
            )
            Text(subjudul, color = Abu, fontSize = 15.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            PilihanMasuk(diDaftar, onPindah)
            Spacer(Modifier.height(16.dp))
            isi()
        }
    }
}

@Composable
private fun PilihanMasuk(diDaftar: Boolean, onPindah: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clip(CircleShape).background(TealMuda).padding(4.dp)) {
        listOf("Masuk" to false, "Daftar" to true).forEach { (label, untukDaftar) ->
            val terpilih = untukDaftar == diDaftar
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(if (terpilih) Color.White else Color.Transparent)
                    .selectable(
                        selected = terpilih,
                        role = Role.Tab,
                        onClick = {
                            if (!terpilih) {
                                onPindah()
                            }
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = if (terpilih) Teal else Abu,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

// Kolom isian di layar Masuk dan Daftar akun
@Composable
fun KolomIsian(
    label: String,
    contoh: String,
    ikon: ImageVector,
    nilai: String,
    onUbah: (String) -> Unit,
    jenis: KeyboardType = KeyboardType.Text,
) {
    val untukPassword = jenis == KeyboardType.Password
    var terlihat by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            label,
            color = Ink,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        TextField(
            value = nilai,
            onValueChange = onUbah,
            placeholder = { Text(contoh, color = Abu) },
            leadingIcon = { Icon(ikon, contentDescription = null, tint = Abu) },
            trailingIcon = if (untukPassword) {
                {
                    IconButton(onClick = { terlihat = !terlihat }) {
                        Icon(
                            if (terlihat) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (terlihat) "Sembunyikan password" else "Lihat password",
                            tint = Abu,
                        )
                    }
                }
            } else {
                null
            },
            singleLine = true,
            visualTransformation = if (untukPassword && !terlihat) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(keyboardType = jenis),
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = TealMuda,
                unfocusedContainerColor = TealMuda,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
        )
    }
}
