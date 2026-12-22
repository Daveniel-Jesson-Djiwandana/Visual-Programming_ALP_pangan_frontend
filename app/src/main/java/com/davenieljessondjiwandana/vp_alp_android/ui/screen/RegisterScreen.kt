package com.davenieljessondjiwandana.vp_alp_android.ui.screen

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KabkotaDropdown
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.KolomIsian
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.LayarMasuk
import com.davenieljessondjiwandana.vp_alp_android.ui.widgets.TombolUtama
import com.davenieljessondjiwandana.vp_alp_android.viewmodel.AuthViewModel

private val Ink = Color(0xFF10201F)
private val Merah = Color(0xFFB3261E)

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

    LayarMasuk(
        judul = "Buat akun",
        subjudul = "Untuk menyimpan keranjang dan riwayat belanja",
        diDaftar = true,
        onPindah = onKeLogin,
    ) {
        KolomIsian(
            label = "Nama",
            contoh = "Nama kamu",
            ikon = Icons.Outlined.Person,
            nilai = nama,
            onUbah = {
                nama = it
                viewModel.hapusError()
            },
        )
        Spacer(Modifier.height(12.dp))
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
            contoh = "Minimal 8 karakter",
            ikon = Icons.Outlined.Lock,
            nilai = password,
            onUbah = {
                password = it
                viewModel.hapusError()
            },
            jenis = KeyboardType.Password,
        )

        // Daerah default dipakai saat membuat keranjang. Kalau daftar gagal dimuat, bagian ini disembunyikan.
        if (state.daftarKabkota.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(
                "Daerah belanja",
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 6.dp),
            )
            KabkotaDropdown(
                daftar = state.daftarKabkota,
                terpilih = kabkota ?: state.daftarKabkota.first(),
                onPilih = { kabkota = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        val pesanError = state.errorMessage
        if (pesanError != null) {
            Spacer(Modifier.height(10.dp))
            Text(pesanError, color = Merah, fontSize = 14.sp, modifier = Modifier.fillMaxWidth().padding(start = 4.dp))
        }
        Spacer(Modifier.height(18.dp))
        TombolUtama(
            "Daftar",
            onClick = {
                val daerah = kabkota ?: state.daftarKabkota.firstOrNull()
                viewModel.register(nama, email, password, daerah)
            },
            modifier = Modifier.fillMaxWidth(),
            sedangProses = state.isLoading,
        )
    }
}
