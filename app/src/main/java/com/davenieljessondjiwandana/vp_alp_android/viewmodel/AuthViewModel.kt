package com.davenieljessondjiwandana.vp_alp_android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RegisterRequest
import com.davenieljessondjiwandana.vp_alp_android.repository.AuthRepository
import com.davenieljessondjiwandana.vp_alp_android.repository.HargaRepository
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    // Untuk pilihan daerah default di layar Register
    val daftarKabkota: List<KabkotaDto> = emptyList(),
    // true setelah login berhasil, layar lalu pindah ke Beranda
    val berhasil: Boolean = false,
)

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val hargaRepository: HargaRepository = HargaRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email dan password wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            prosesLogin(email.trim(), password)
        }
    }

    // Setelah register berhasil, langsung login supaya user tidak mengetik ulang.
    fun register(nama: String, email: String, password: String, kabkota: KabkotaDto?) {
        if (nama.isBlank() || email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama dan email wajib diisi") }
            return
        }
        if (password.length < 8 || password.length > 72) {
            _uiState.update { it.copy(errorMessage = "Password harus 8 sampai 72 karakter") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val request = RegisterRequest(
                nama = nama.trim(),
                email = email.trim(),
                password = password,
                kabkotaDefault = kabkota?.kode,
            )
            when (val hasil = authRepository.register(request)) {
                is ApiResult.Success -> prosesLogin(email.trim(), password)
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = pesanRegister(hasil)) }
                }
            }
        }
    }

    // Daftar daerah hanya dibutuhkan di Register. Kalau gagal, register tetap bisa tanpa daerah default.
    fun muatKabkota() {
        if (_uiState.value.daftarKabkota.isNotEmpty()) {
            return
        }
        viewModelScope.launch {
            val hasil = hargaRepository.getKabkota()
            if (hasil is ApiResult.Success) {
                _uiState.update { it.copy(daftarKabkota = hasil.data) }
            }
        }
    }

    fun hapusError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private suspend fun prosesLogin(email: String, password: String) {
        when (val hasil = authRepository.login(email, password)) {
            is ApiResult.Success -> {
                _uiState.update { it.copy(isLoading = false, berhasil = true) }
            }
            is ApiResult.Error -> {
                _uiState.update { it.copy(isLoading = false, errorMessage = pesanLogin(hasil)) }
            }
        }
    }

    private fun pesanLogin(error: ApiResult.Error): String {
        return when (error.code) {
            401 -> "Email atau password salah"
            400 -> "Format email tidak valid"
            else -> error.message
        }
    }

    private fun pesanRegister(error: ApiResult.Error): String {
        return when (error.code) {
            409 -> "Email sudah terdaftar, silakan masuk"
            400 -> "Data belum valid. Cek format email dan panjang password."
            else -> error.message
        }
    }
}
