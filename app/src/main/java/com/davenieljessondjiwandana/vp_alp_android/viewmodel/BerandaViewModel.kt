package com.davenieljessondjiwandana.vp_alp_android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanResponseDto
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import com.davenieljessondjiwandana.vp_alp_android.repository.AnalisisRepository
import com.davenieljessondjiwandana.vp_alp_android.repository.HargaRepository
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KABKOTA_DEFAULT = "surabayakota"

data class BerandaUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val daftarKabkota: List<KabkotaDto> = emptyList(),
    val kabkotaTerpilih: KabkotaDto? = null,
    val sorotan: SorotanResponseDto? = null,
)

class BerandaViewModel(
    private val hargaRepository: HargaRepository = HargaRepository(),
    private val analisisRepository: AnalisisRepository = AnalisisRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(BerandaUiState())
    val uiState: StateFlow<BerandaUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    // Dipanggil setiap kali Beranda dibuka.
    fun muat() {
        // Batalkan request lama supaya hasil daerah sebelumnya tidak menimpa yang baru.
        job?.cancel()
        job = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.sorotan == null, errorMessage = null) }

            if (_uiState.value.daftarKabkota.isEmpty()) {
                when (val hasil = hargaRepository.getKabkota()) {
                    is ApiResult.Success -> {
                        val kode = TokenStore.kabkota ?: KABKOTA_DEFAULT
                        val terpilih = hasil.data.find { it.kode == kode } ?: hasil.data.firstOrNull()
                        _uiState.update { it.copy(daftarKabkota = hasil.data, kabkotaTerpilih = terpilih) }
                    }
                    is ApiResult.Error -> {
                        _uiState.update { it.copy(isLoading = false, errorMessage = hasil.message) }
                        return@launch
                    }
                }
            }

            val kabkota = _uiState.value.kabkotaTerpilih
            if (kabkota == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Daftar daerah belum tersedia") }
                return@launch
            }
            when (val hasil = analisisRepository.getSorotan(kabkota.kode)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, sorotan = hasil.data) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = hasil.message) }
                }
            }
        }
    }

    fun pilihKabkota(kabkota: KabkotaDto) {
        _uiState.update { it.copy(kabkotaTerpilih = kabkota, sorotan = null) }
        muat()
    }
}
