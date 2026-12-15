package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KabkotaDropdown
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.AuthViewModel

private val HijauTua = Color(0xFF1E3A2B)
private val HijauGelap = Color(0xFF0F2117)
private val Aksen = Color(0xFFB9DB9F)
private val Merah = Color(0xFFFFB4AB)

@Composable
fun RegisterScreen(
    onBerhasil: () -> Unit,
    onKeLogin: () -> Unit,
    viewModel: AuthViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var kabkota by remember { mutableStateOf<KabkotaDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.muatKabkota()
    }

    LaunchedEffect(state.berhasil) {
        if (state.berhasil) {
            onBerhasil()
        }
    }

    val warnaField = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Aksen,
        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
        focusedLabelColor = Aksen,
        unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
        cursorColor = Aksen,
        focusedContainerColor = Color.White.copy(alpha = 0.06f),
        unfocusedContainerColor = Color.White.copy(alpha = 0.06f),
    )
    val warnaIkon = Color.White.copy(alpha = 0.7f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(HijauTua, HijauGelap))),
    ) {
        // Daun besar samar sebagai hiasan latar
        Icon(
            imageVector = Icons.Filled.Eco,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.06f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 90.dp, y = (-40).dp)
                .size(320.dp)
                .rotate(-25f),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Eco,
                    contentDescription = null,
                    tint = Aksen,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Pangan Jatim", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(32.dp))
            Text(
                text = buildAnnotatedString {
                    append("Buat Akun\n")
                    withStyle(SpanStyle(color = Aksen)) {
                        append("Pangan Jatim")
                    }
                },
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 36.sp,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Buat akun untuk menyimpan keranjang dan riwayat belanja",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 15.sp,
            )
            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = nama,
                onValueChange = {
                    nama = it
                    viewModel.hapusError()
                },
                label = { Text("Nama") },
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = warnaIkon) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = warnaField,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    viewModel.hapusError()
                },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = warnaIkon) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = warnaField,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    viewModel.hapusError()
                },
                label = { Text("Password (minimal 8 karakter)") },
                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = warnaIkon) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = warnaField,
            )

            // Daerah default dipakai saat membuat keranjang. Kalau daftar gagal dimuat, bagian ini disembunyikan.
            if (state.daftarKabkota.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("Daerah belanja", color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                KabkotaDropdown(
                    daftar = state.daftarKabkota,
                    terpilih = kabkota ?: state.daftarKabkota.first(),
                    onPilih = { kabkota = it },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            val pesanError = state.errorMessage
            if (pesanError != null) {
                Spacer(Modifier.height(8.dp))
                Text(pesanError, color = Merah, fontSize = 13.sp)
            }

            Spacer(Modifier.height(28.dp))
            Button(
                onClick = {
                    val daerah = kabkota ?: state.daftarKabkota.firstOrNull()
                    viewModel.register(nama, email, password, daerah)
                },
                enabled = !state.isLoading,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Aksen, contentColor = HijauTua),
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = HijauTua, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Text("Daftar", color = HijauTua, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onKeLogin,
                shape = CircleShape,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                Text("Sudah punya akun? Masuk", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }
}
