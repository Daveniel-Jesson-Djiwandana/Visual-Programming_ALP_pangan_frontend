package com.davenieljessondjiwandana.vp_alp_android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatRingkasanDto
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import com.davenieljessondjiwandana.vp_alp_android.repository.RiwayatRepository
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RiwayatUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val daftar: List<RiwayatRingkasanDto> = emptyList(),
    // Membedakan "belum pernah dimuat" dengan "dimuat dan memang kosong"
    val sudahDimuat: Boolean = false,
    val perluLogin: Boolean = false,
)

class RiwayatViewModel(
    private val repository: RiwayatRepository = RiwayatRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(RiwayatUiState())
    val uiState: StateFlow<RiwayatUiState> = _uiState.asStateFlow()

    // Dipanggil setiap kali tab Riwayat dibuka, supaya hasil Selesai belanja langsung muncul.
    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = !it.sudahDimuat, errorMessage = null) }
            when (val hasil = repository.getDaftar()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, daftar = hasil.data, sudahDimuat = true) }
                }
                is ApiResult.Error -> {
                    if (hasil.code == 401) {
                        TokenStore.hapus()
                        _uiState.update { it.copy(isLoading = false, perluLogin = true) }
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = hasil.message) }
                    }
                }
            }
        }
    }
}
