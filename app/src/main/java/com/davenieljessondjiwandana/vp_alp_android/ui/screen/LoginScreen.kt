package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KolomIsian
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.LayarMasuk
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.TombolUtama
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.AuthViewModel

private val Merah = Color(0xFFB3261E)

@Composable
fun LoginScreen(
    onBerhasil: () -> Unit,
    onKeRegister: () -> Unit,
    viewModel: AuthViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // Pindah layar sekali saja saat login berhasil
    LaunchedEffect(state.berhasil) {
        if (state.berhasil) {
            onBerhasil()
        }
    }

    LayarMasuk(
        judul = "Pangan Jatim",
        subjudul = "Harga bahan pokok Jawa Timur, setiap hari",
        diDaftar = false,
        onPindah = onKeRegister,
    ) {
        KolomIsian(
            label = "Email",
            contoh = "nama@email.com",
            ikon = Icons.Outlined.Email,
            nilai = email,
            onUbah = {
                email = it
                viewModel.hapusError()
            },
            jenis = KeyboardType.Email,
        )
        Spacer(Modifier.height(12.dp))
        KolomIsian(
            label = "Password",
            contoh = "Password akunmu",
            ikon = Icons.Outlined.Lock,
            nilai = password,
            onUbah = {
                password = it
                viewModel.hapusError()
            },
            jenis = KeyboardType.Password,
        )
        val pesanError = state.errorMessage
        if (pesanError != null) {
            Spacer(Modifier.height(10.dp))
            Text(pesanError, color = Merah, fontSize = 14.sp, modifier = Modifier.fillMaxWidth().padding(start = 4.dp))
        }
        Spacer(Modifier.height(18.dp))
        TombolUtama(
            "Masuk",
            onClick = { viewModel.login(email, password) },
            modifier = Modifier.fillMaxWidth(),
            sedangProses = state.isLoading,
        )
    }
}
