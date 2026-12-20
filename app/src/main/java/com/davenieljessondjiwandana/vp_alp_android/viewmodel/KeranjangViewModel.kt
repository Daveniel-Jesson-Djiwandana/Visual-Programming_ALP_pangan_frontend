package com.davenieljessondjiwandana.vp_alp_android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davenieljessondjiwandana.vp_alp_android.data.dto.ItemKeranjangDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KeranjangDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatDetailDto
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
import kotlin.math.roundToLong

data class KeranjangUiState(
    // Memuat keranjang pertama kali (layar menampilkan loading penuh)
    val isLoading: Boolean = false,
    // Sedang mengirim perubahan (tombol dimatikan supaya tidak diklik dua kali)
    val isMenyimpan: Boolean = false,
    val errorMessage: String? = null,
    // null = belum punya keranjang draft (keranjang kosong)
    val keranjang: KeranjangDto? = null,
    val daftarKabkota: List<KabkotaDto> = emptyList(),
    // Terisi setelah Selesai belanja berhasil, dipakai layar untuk pesan sukses
    val riwayatBaru: RiwayatDetailDto? = null,
    // true kalau token tidak berlaku lagi (401), layar lalu kembali ke Login
    val perluLogin: Boolean = false,
)

class KeranjangViewModel(
    private val repository: KeranjangRepository = KeranjangRepository(),
    private val hargaRepository: HargaRepository = HargaRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(KeranjangUiState())
    val uiState: StateFlow<KeranjangUiState> = _uiState.asStateFlow()

    private var muatJob: Job? = null

    // Dipanggil setiap kali layar Keranjang dibuka, karena isi keranjang bisa berubah dari layar Harga.
    fun muat() {
        muatJob?.cancel()
        muatJob = viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = it.keranjang == null, errorMessage = null, riwayatBaru = null)
            }
            muatKabkotaSekali()
            when (val hasil = repository.getKeranjang()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, keranjang = hasil.data) }
                }
                is ApiResult.Error -> tanganiError(hasil)
            }
        }
    }

    // Jumlah 0 atau kurang berarti item dihapus, karena server menolak jumlah <= 0.
    fun ubahJumlah(item: ItemKeranjangDto, jumlahBaru: Double) {
        // Dibulatkan 3 desimal, karena 1.1 - 1.0 di Double menjadi 0.10000000000000009.
        val jumlah = (jumlahBaru * 1000).roundToLong() / 1000.0
        if (jumlah <= 0.0) {
            hapusItem(item)
            return
        }
        kirim { repository.ubahJumlah(item.id, jumlah) }
    }

    fun hapusItem(item: ItemKeranjangDto) {
        // Item terakhir: hapus keranjangnya sekalian, supaya daerahnya tidak terkunci di keranjang kosong.
        if (_uiState.value.keranjang?.items?.size == 1) {
            kosongkan()
            return
        }
        kirim { repository.hapusItem(item.id) }
    }

    fun pakaiKeranjangTerakhir() {
        kirim { repository.ulangiTerakhir() }
    }

    // Server menghitung ulang harga estimasi semua item untuk daerah baru.
    fun ubahKabkota(kabkota: KabkotaDto) {
        if (kabkota.kode == _uiState.value.keranjang?.kabkota) {
            return
        }
        kirim { repository.ubahKabkota(kabkota.kode) }
    }

    fun kosongkan() {
        if (_uiState.value.isMenyimpan) {
            return
        }
        // Jawaban muat() yang terlambat tidak boleh menimpa hasil aksi ini.
        muatJob?.cancel()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = false, isMenyimpan = true, errorMessage = null) }
            when (val hasil = repository.kosongkan()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isMenyimpan = false, keranjang = null) }
                }
                is ApiResult.Error -> tanganiError(hasil)
            }
        }
    }

    // hargaPerBahan: bahanId -> harga satuan sebenarnya (harus > 0 untuk setiap bahan yang dibeli)
    // tidakDibeli: bahanId yang tidak jadi dibeli. Minimal satu bahan harus dibeli.
    fun selesai(hargaPerBahan: Map<String, Int>, tidakDibeli: List<String>) {
        if (_uiState.value.isMenyimpan) {
            return
        }
        val keranjang = _uiState.value.keranjang ?: return
        val lengkap = hargaPerBahan.isNotEmpty() && keranjang.items.all {
            it.bahanId in tidakDibeli || (hargaPerBahan[it.bahanId] ?: 0) > 0
        }
        if (!lengkap) {
            _uiState.update { it.copy(errorMessage = "Isi harga sebenarnya untuk semua bahan yang dibeli") }
            return
        }
        // Jawaban muat() yang terlambat tidak boleh menimpa hasil aksi ini.
        muatJob?.cancel()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = false, isMenyimpan = true, errorMessage = null) }
            when (val hasil = repository.selesai(hargaPerBahan, tidakDibeli)) {
                is ApiResult.Success -> {
                    // Keranjang di server sudah berstatus selesai, jadi di layar menjadi kosong.
                    _uiState.update {
                        it.copy(isMenyimpan = false, keranjang = null, riwayatBaru = hasil.data)
                    }
                }
                is ApiResult.Error -> tanganiError(hasil)
            }
        }
    }

    fun tutupPesanSukses() {
        _uiState.update { it.copy(riwayatBaru = null) }
    }

    fun hapusError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // Pola umum untuk aksi yang membalas keranjang terbaru dari server.
    private fun kirim(aksi: suspend () -> ApiResult<KeranjangDto>) {
        if (_uiState.value.isMenyimpan) {
            return
        }
        // Jawaban muat() yang terlambat tidak boleh menimpa hasil aksi ini.
        muatJob?.cancel()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = false, isMenyimpan = true, errorMessage = null) }
            when (val hasil = aksi()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isMenyimpan = false, keranjang = hasil.data) }
                }
                is ApiResult.Error -> tanganiError(hasil)
            }
        }
    }

    private suspend fun muatKabkotaSekali() {
        if (_uiState.value.daftarKabkota.isNotEmpty()) {
            return
        }
        val hasil = hargaRepository.getKabkota()
        if (hasil is ApiResult.Success) {
            _uiState.update { it.copy(daftarKabkota = hasil.data) }
        }
    }

    private fun tanganiError(error: ApiResult.Error) {
        if (error.code == 401) {
            TokenStore.hapus()
            _uiState.update { it.copy(isLoading = false, isMenyimpan = false, perluLogin = true) }
            return
        }
        val pesan = when (error.code) {
            // Keranjang atau item sudah tidak ada di server (misalnya diubah dari HP lain)
            404 -> "Keranjang sudah berubah. Tarik ulang dengan membuka tab Keranjang lagi."
            400 -> when (error.message) {
                "items must match keranjang items", "Keranjang is not empty" -> "Isi keranjang sudah berubah. Buka tab Keranjang lagi."
                "Total is too large" -> "Total belanja terlalu besar"
                else -> "Permintaan ditolak server: ${error.message}"
            }
            else -> error.message
        }
        _uiState.update { it.copy(isLoading = false, isMenyimpan = false, errorMessage = pesan) }
    }
}
