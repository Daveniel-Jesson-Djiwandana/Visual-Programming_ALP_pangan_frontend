package com.davenieljessondjiwandana.vp_alp_android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.repository.HargaRepository
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DaftarHargaUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val daftarKabkota: List<KabkotaDto> = emptyList(),
    val kabkotaTerpilih: KabkotaDto? = null,
    val daftarHarga: List<HargaItemDto> = emptyList(),
    val tanggal: String? = null,
    val sumber: String? = null,
    val query: String = "",
)

class DaftarHargaViewModel(
    private val repository: HargaRepository = HargaRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(DaftarHargaUiState())
    val uiState: StateFlow<DaftarHargaUiState> = _uiState.asStateFlow()

    private var hargaJob: Job? = null

    init {
        muatAwal()
    }

    fun pilihKabkota(kabkota: KabkotaDto) {
        _uiState.update { it.copy(kabkotaTerpilih = kabkota) }
        muatHarga(kabkota.kode)
    }

    fun ubahQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun cobaLagi() {
        val terpilih = _uiState.value.kabkotaTerpilih
        if (terpilih == null) {
            muatAwal()
        } else {
            muatHarga(terpilih.kode)
        }
    }

    // Ambil daftar daerah dulu, lalu harga untuk daerah pertama.
    private fun muatAwal() {
        hargaJob?.cancel()
        hargaJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val hasil = repository.getKabkota()) {
                is ApiResult.Success -> {
                    val pertama = hasil.data.firstOrNull()
                    _uiState.update {
                        it.copy(daftarKabkota = hasil.data, kabkotaTerpilih = pertama)
                    }
                    if (pertama == null) {
                        _uiState.update { it.copy(isLoading = false) }
                    } else {
                        ambilHarga(pertama.kode)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = hasil.message) }
                }
            }
        }
    }

    private fun muatHarga(kode: String) {
        // Batalkan request lama supaya hasil daerah sebelumnya tidak menimpa yang baru.
        hargaJob?.cancel()
        hargaJob = viewModelScope.launch {
            ambilHarga(kode)
        }
    }

    private suspend fun ambilHarga(kode: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        when (val hasil = repository.getHarga(kode)) {
            is ApiResult.Success -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        daftarHarga = hasil.data.data,
                        tanggal = hasil.data.tanggal,
                        sumber = hasil.data.sumber,
                    )
                }
            }
            is ApiResult.Error -> {
                _uiState.update { it.copy(isLoading = false, errorMessage = hasil.message) }
            }
        }
    }
}
