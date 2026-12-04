package com.davenieljessondjiwandana.vp_alp_android.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatDetailDto
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import com.davenieljessondjiwandana.vp_alp_android.repository.RiwayatRepository
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RiwayatDetailUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val detail: RiwayatDetailDto? = null,
    val perluLogin: Boolean = false,
)

// id riwayat diambil dari argumen route lewat SavedStateHandle (pola sama dengan DetailBahanViewModel).
class RiwayatDetailViewModel(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val repository = RiwayatRepository()
    private val id: String = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow(RiwayatDetailUiState())
    val uiState: StateFlow<RiwayatDetailUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    fun cobaLagi() {
        muat()
    }

    private fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val hasil = repository.getDetail(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, detail = hasil.data) }
                }
                is ApiResult.Error -> {
                    if (hasil.code == 401) {
                        TokenStore.hapus()
                        _uiState.update { it.copy(isLoading = false, perluLogin = true) }
                    } else {
                        // 404 = riwayat tidak ada atau milik orang lain
                        val pesan = if (hasil.code == 404) "Riwayat tidak ditemukan" else hasil.message
                        _uiState.update { it.copy(isLoading = false, errorMessage = pesan) }
                    }
                }
            }
        }
    }
}
