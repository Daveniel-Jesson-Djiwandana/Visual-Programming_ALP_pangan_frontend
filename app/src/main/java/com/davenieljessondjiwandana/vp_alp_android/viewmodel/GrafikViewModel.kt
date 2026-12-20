package com.davenieljessondjiwandana.vp_alp_android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davenieljessondjiwandana.vp_alp_android.data.dto.EstimasiAktualDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KontribusiBahanDto
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import com.davenieljessondjiwandana.vp_alp_android.repository.AnalisisRepository
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MAKS_BELANJA = 12

data class GrafikUiState(
    // true dari awal supaya pesan kosong tidak sempat terlihat sebelum data datang
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val belanja: List<EstimasiAktualDto> = emptyList(),
    val periode: String = "30",
    val isLoadingBahan: Boolean = true,
    val errorBahan: String? = null,
    val perBahan: List<KontribusiBahanDto> = emptyList(),
    val perluLogin: Boolean = false,
)

class GrafikViewModel(
    private val repository: AnalisisRepository = AnalisisRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(GrafikUiState())
    val uiState: StateFlow<GrafikUiState> = _uiState.asStateFlow()

    private var jobBahan: Job? = null

    // Dipanggil setiap kali layar dibuka.
    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val hasil = repository.getEstimasiVsAktual()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, belanja = hasil.data.takeLast(MAKS_BELANJA)) }
                }
                is ApiResult.Error -> {
                    if (hasil.code == 401) {
                        keLogin()
                    } else {
                        _uiState.update { it.copy(isLoading = false, errorMessage = hasil.message) }
                    }
                }
            }
        }
        muatPerBahan()
    }

    fun pilihPeriode(periode: String) {
        _uiState.update { it.copy(periode = periode) }
        muatPerBahan()
    }

    fun muatPerBahan() {
        // Batalkan request lama supaya hasil periode sebelumnya tidak menimpa yang baru.
        jobBahan?.cancel()
        jobBahan = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingBahan = true, errorBahan = null) }
            when (val hasil = repository.getPerBahan(_uiState.value.periode)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoadingBahan = false, perBahan = hasil.data) }
                }
                is ApiResult.Error -> {
                    if (hasil.code == 401) {
                        keLogin()
                    } else {
                        _uiState.update { it.copy(isLoadingBahan = false, errorBahan = hasil.message) }
                    }
                }
            }
        }
    }

    private fun keLogin() {
        TokenStore.hapus()
        _uiState.update { it.copy(perluLogin = true) }
    }
}
