package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KabkotaDropdown
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.AuthViewModel

private val Hijau = Color(0xFF2E7D32)
private val Ink = Color(0xFF1B1F1B)
private val Abu = Color(0xFF5F6B5F)
private val Merah = Color(0xFFC62828)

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
        focusedBorderColor = Hijau,
        focusedLabelColor = Hijau,
        cursorColor = Hijau,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Daftar", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Buat akun untuk menyimpan keranjang dan riwayat belanja", color = Abu, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = nama,
            onValueChange = {
                nama = it
                viewModel.hapusError()
            },
            label = { Text("Nama") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = warnaField,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                viewModel.hapusError()
            },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            colors = warnaField,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                viewModel.hapusError()
            },
            label = { Text("Password (minimal 8 karakter)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            colors = warnaField,
        )

        // Daerah default dipakai saat membuat keranjang. Kalau daftar gagal dimuat, bagian ini disembunyikan.
        if (state.daftarKabkota.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text("Daerah belanja", color = Abu, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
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

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                val daerah = kabkota ?: state.daftarKabkota.firstOrNull()
                viewModel.register(nama, email, password, daerah)
            },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Hijau),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            } else {
                Text("Daftar")
            }
        }
        TextButton(
            onClick = onKeLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text("Sudah punya akun? Masuk", color = Hijau)
        }
    }
}
