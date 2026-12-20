package com.davenieljessondjiwandana.vp_alp_android.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaPointDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.PrediksiDto
import com.davenieljessondjiwandana.vp_alp_android.repository.AnalisisRepository
import com.davenieljessondjiwandana.vp_alp_android.repository.HargaRepository
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val JUMLAH_HARI = 30

data class RingkasanHarga(
    val terbaru: Int,
    val terendah: Int,
    val tertinggi: Int,
    val rataRata: Int,
    // null kalau harga pertama 0 (tidak bisa dibagi)
    val perubahanPersen: Double?,
)

data class DetailBahanUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val data: List<HargaPointDto> = emptyList(),
    val ringkasan: RingkasanHarga? = null,
    val sumber: String? = null,
    val isLoadingPrediksi: Boolean = false,
    // null kalau gagal dimuat. Riwayat harga tetap tampil.
    val prediksi: PrediksiDto? = null,
)

// kabkota dan bahanId diambil dari argumen route lewat SavedStateHandle.
class DetailBahanViewModel(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val repository = HargaRepository()
    private val analisisRepository = AnalisisRepository()
    private val kabkota: String = checkNotNull(savedStateHandle["kabkota"])
    private val bahanId: String = checkNotNull(savedStateHandle["bahanId"])

    private val _uiState = MutableStateFlow(DetailBahanUiState())
    val uiState: StateFlow<DetailBahanUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    fun cobaLagi() {
        muat()
    }

    private fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val hasil = repository.getHargaSeries(kabkota, bahanId)) {
                is ApiResult.Success -> {
                    val data = hasil.data.data.takeLast(JUMLAH_HARI)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            data = data,
                            ringkasan = hitungRingkasan(data),
                            sumber = hasil.data.sumber,
                        )
                    }
                    if (data.isNotEmpty()) {
                        muatPrediksi()
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = hasil.message) }
                }
            }
        }
    }

    private suspend fun muatPrediksi() {
        _uiState.update { it.copy(isLoadingPrediksi = true) }
        val prediksi = when (val hasil = analisisRepository.getPrediksi(kabkota, bahanId)) {
            is ApiResult.Success -> hasil.data
            is ApiResult.Error -> null
        }
        _uiState.update { it.copy(isLoadingPrediksi = false, prediksi = prediksi) }
    }

    private fun hitungRingkasan(data: List<HargaPointDto>): RingkasanHarga? {
        if (data.isEmpty()) {
            return null
        }
        val daftarHarga = data.map { it.harga }
        val pertama = daftarHarga.first()
        val terbaru = daftarHarga.last()
        val perubahan = if (pertama > 0) {
            (terbaru - pertama).toDouble() / pertama * 100
        } else {
            null
        }
        return RingkasanHarga(
            terbaru = terbaru,
            terendah = daftarHarga.min(),
            tertinggi = daftarHarga.max(),
            rataRata = daftarHarga.average().toInt(),
            perubahanPersen = perubahan,
        )
    }
}
