package com.davenieljessondjiwandana.vp_alp_android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatRingkasanDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.UserDto
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import com.davenieljessondjiwandana.vp_alp_android.repository.AuthRepository
import com.davenieljessondjiwandana.vp_alp_android.repository.HargaRepository
import com.davenieljessondjiwandana.vp_alp_android.repository.RiwayatRepository
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Statistik dihitung di aplikasi dari daftar riwayat, tanpa endpoint tambahan.
data class StatistikBelanja(
    val jumlahBelanja: Int,
    // Long karena jumlah banyak belanja bisa melewati batas Int
    val totalDibelanjakan: Long,
    val rataRataBelanja: Long,
    // Jumlah semua selisih (positif = lebih mahal dari estimasi)
    val totalSelisih: Long,
    val jumlahLebihHemat: Int,
)

data class ProfilUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val user: UserDto? = null,
    val statistik: StatistikBelanja? = null,
    // Paling banyak 6, yang terbaru di akhir
    val belanjaTerakhir: List<RiwayatRingkasanDto> = emptyList(),
    // Nama kabupaten/kota default akun, null kalau belum dipilih atau gagal dimuat
    val namaDaerah: String? = null,
    val perluLogin: Boolean = false,
)

class ProfilViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val riwayatRepository: RiwayatRepository = RiwayatRepository(),
    private val hargaRepository: HargaRepository = HargaRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.user == null, errorMessage = null) }

            when (val hasilUser = authRepository.getMe()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(user = hasilUser.data) }
                    muatNamaDaerah(hasilUser.data.kabkotaDefault)
                }
                is ApiResult.Error -> {
                    if (hasilUser.code == 401) {
                        TokenStore.hapus()
                        _uiState.update { it.copy(isLoading = false, perluLogin = true) }
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = hasilUser.message) }
                    }
                    return@launch
                }
            }

            when (val hasilRiwayat = riwayatRepository.getDaftar()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statistik = hitungStatistik(hasilRiwayat.data),
                            belanjaTerakhir = hasilRiwayat.data.sortedBy { r -> r.tanggalSelesai }.takeLast(6),
                        )
                    }
                }
                is ApiResult.Error -> {
                    if (hasilRiwayat.code == 401) {
                        TokenStore.hapus()
                        _uiState.update { it.copy(isLoading = false, perluLogin = true) }
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = hasilRiwayat.message) }
                    }
                }
            }
        }
    }

    private fun muatNamaDaerah(kode: String?) {
        if (kode == null) {
            return
        }
        viewModelScope.launch {
            val hasil = hargaRepository.getKabkota()
            if (hasil is ApiResult.Success) {
                _uiState.update { it.copy(namaDaerah = hasil.data.firstOrNull { k -> k.kode == kode }?.nama) }
            }
        }
    }

    fun keluar() {
        authRepository.logout()
    }

    private fun hitungStatistik(daftar: List<RiwayatRingkasanDto>): StatistikBelanja {
        val total = daftar.sumOf { it.totalSebenarnya.toLong() }
        val rataRata = if (daftar.isEmpty()) 0L else total / daftar.size
        return StatistikBelanja(
            jumlahBelanja = daftar.size,
            totalDibelanjakan = total,
            rataRataBelanja = rataRata,
            totalSelisih = daftar.sumOf { it.selisih.toLong() },
            jumlahLebihHemat = daftar.count { it.selisih < 0 },
        )
    }
}
