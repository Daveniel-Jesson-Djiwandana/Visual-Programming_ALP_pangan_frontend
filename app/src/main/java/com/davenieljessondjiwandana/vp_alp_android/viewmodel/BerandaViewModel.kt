package com.davenieljessondjiwandana.vp_alp_android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaPointDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanHarianDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanItemDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanResponseDto
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import com.davenieljessondjiwandana.vp_alp_android.repository.AnalisisRepository
import com.davenieljessondjiwandana.vp_alp_android.repository.HargaRepository
import com.davenieljessondjiwandana.vp_alp_android.repository.KeranjangRepository
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

private const val KABKOTA_DEFAULT = "surabayakota"

// Isi kartu utama Beranda
data class BeritaUtama(
    val item: SorotanItemDto,
    val tanggal: String,
    val tanggalPembanding: String,
    // false = perubahan seminggu, dipakai kalau perubahan harian tidak tersedia
    val harian: Boolean,
)

data class BerandaUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val daftarKabkota: List<KabkotaDto> = emptyList(),
    val kabkotaTerpilih: KabkotaDto? = null,
    val sorotan: SorotanResponseDto? = null,
    val berita: BeritaUtama? = null,
    // Naik dan turun seminggu digabung, perubahan terbesar dulu
    val perubahan: List<SorotanItemDto> = emptyList(),
    // Harga seminggu untuk bahan di kartu utama. Kosong kalau gagal dimuat, grafiknya tidak ditampilkan.
    val grafikUtama: List<HargaPointDto> = emptyList(),
    val pesanKeranjang: String? = null,
    // true kalau token tidak berlaku lagi (401), layar lalu kembali ke Login
    val perluLogin: Boolean = false,
)

fun urutkanPerubahan(sorotan: SorotanResponseDto): List<SorotanItemDto> {
    return (sorotan.naik + sorotan.turun).sortedByDescending { abs(it.persen) }
}

fun pilihBerita(
    harian: SorotanHarianDto?,
    mingguan: SorotanResponseDto,
    perubahanMingguan: List<SorotanItemDto>,
): BeritaUtama? {
    if (harian?.item != null && harian.tanggal != null && harian.tanggalPembanding != null) {
        return BeritaUtama(harian.item, harian.tanggal, harian.tanggalPembanding, harian = true)
    }
    val item = perubahanMingguan.firstOrNull() ?: return null
    val tanggal = mingguan.tanggalTerbaru ?: return null
    val pembanding = mingguan.tanggalPembanding ?: return null
    return BeritaUtama(item, tanggal, pembanding, harian = false)
}

class BerandaViewModel(
    private val hargaRepository: HargaRepository = HargaRepository(),
    private val analisisRepository: AnalisisRepository = AnalisisRepository(),
    private val keranjangRepository: KeranjangRepository = KeranjangRepository(),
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
                    val perubahan = urutkanPerubahan(hasil.data)
                    val berita = pilihBerita(ambilHarian(kabkota.kode), hasil.data, perubahan)
                    val grafik = berita?.let { ambilGrafik(kabkota.kode, it) }.orEmpty()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sorotan = hasil.data,
                            berita = berita,
                            // Berita mingguan sudah tampil di kartu utama
                            perubahan = if (berita?.harian == false) perubahan.drop(1) else perubahan,
                            grafikUtama = grafik,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = hasil.message) }
                }
            }
        }
    }

    fun pilihKabkota(kabkota: KabkotaDto) {
        _uiState.update {
            it.copy(
                kabkotaTerpilih = kabkota,
                sorotan = null,
                berita = null,
                perubahan = emptyList(),
                grafikUtama = emptyList(),
            )
        }
        muat()
    }

    // Mengisi angka di tab Keranjang. Kalau gagal, angkanya dibiarkan.
    fun muatJumlahKeranjang() {
        viewModelScope.launch { keranjangRepository.getKeranjang() }
    }

    fun tambahKeKeranjang(item: SorotanItemDto, jumlah: Double) {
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

    // null kalau gagal, Beranda lalu memakai perubahan mingguan
    private suspend fun ambilHarian(kabkota: String): SorotanHarianDto? {
        return when (val hasil = analisisRepository.getSorotanHarian(kabkota)) {
            is ApiResult.Success -> hasil.data
            is ApiResult.Error -> null
        }
    }

    // Harga seminggu sampai tanggal berita
    private suspend fun ambilGrafik(kabkota: String, berita: BeritaUtama): List<HargaPointDto> {
        return when (val hasil = hargaRepository.getHargaSeries(kabkota, berita.item.bahanId)) {
            is ApiResult.Success -> hasil.data.data.filter { it.tanggal <= berita.tanggal }.takeLast(8)
            is ApiResult.Error -> emptyList()
        }
    }
}
