package com.davenieljessondjiwandana.vp_alp_android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import com.davenieljessondjiwandana.vp_alp_android.repository.HargaRepository
import com.davenieljessondjiwandana.vp_alp_android.repository.KeranjangRepository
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
    // true kalau daftar harga berasal dari data tersimpan (tidak ada koneksi)
    val isOffline: Boolean = false,
    val query: String = "",
    // Pesan singkat setelah menambah ke keranjang (berhasil atau gagal), tampil sebagai Toast
    val pesanKeranjang: String? = null,
    // true kalau token tidak berlaku lagi (401), layar lalu kembali ke Login
    val perluLogin: Boolean = false,
)

class DaftarHargaViewModel(
    private val repository: HargaRepository = HargaRepository(),
    private val keranjangRepository: KeranjangRepository = KeranjangRepository(),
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

    // Daerah yang sedang dipilih ikut dikirim. Server memakainya kalau keranjang belum ada.
    fun tambahKeKeranjang(item: HargaItemDto, jumlah: Double) {
        val kabkota = _uiState.value.kabkotaTerpilih ?: return
        viewModelScope.launch {
            when (val hasil = keranjangRepository.tambahItem(item.bahanId, jumlah, kabkota.kode)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(pesanKeranjang = "${item.nama} masuk ke keranjang") }
                }
                is ApiResult.Error -> {
                    if (hasil.code == 401) {
                        TokenStore.hapus()
                        _uiState.update { it.copy(perluLogin = true) }
                    } else {
                        _uiState.update { it.copy(pesanKeranjang = pesanGagalTambah(hasil)) }
                    }
                }
            }
        }
    }

    fun pesanKeranjangSudahTampil() {
        _uiState.update { it.copy(pesanKeranjang = null) }
    }

    fun cobaLagi() {
        val terpilih = _uiState.value.kabkotaTerpilih
        if (terpilih == null) {
            muatAwal()
        } else {
            muatHarga(terpilih.kode)
        }
    }

    // Ambil daftar daerah dulu, lalu harga untuk daerah default user (atau daerah pertama).
    private fun muatAwal() {
        hargaJob?.cancel()
        hargaJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val hasil = repository.getKabkota()) {
                is ApiResult.Success -> {
                    val awal = hasil.data.firstOrNull { it.kode == TokenStore.kabkota }
                        ?: hasil.data.firstOrNull()
                    _uiState.update {
                        it.copy(daftarKabkota = hasil.data, kabkotaTerpilih = awal)
                    }
                    if (awal == null) {
                        _uiState.update { it.copy(isLoading = false) }
                    } else {
                        ambilHarga(awal.kode)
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
                        isOffline = repository.hargaOffline,
                    )
                }
            }
            is ApiResult.Error -> {
                _uiState.update { it.copy(isLoading = false, errorMessage = hasil.message) }
            }
        }
    }
}

// Dipakai juga oleh BerandaViewModel
internal fun pesanGagalTambah(error: ApiResult.Error): String {
    // Satu keranjang hanya untuk satu daerah (aturan backend)
    if (error.code == 400 && error.message.contains("kabkota differs")) {
        return "Keranjang kamu untuk daerah lain. Ganti daerahnya dulu di tab Keranjang."
    }
    return "Gagal menambah ke keranjang: ${error.message}"
}
