package com.davenieljessondjiwandana.vp_alp_android.repository

import com.davenieljessondjiwandana.vp_alp_android.data.dto.KeranjangDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatDetailDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SelesaiItemRequest
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SelesaiRequest
import com.davenieljessondjiwandana.vp_alp_android.data.dto.TambahItemRequest
import com.davenieljessondjiwandana.vp_alp_android.data.dto.UbahJumlahRequest
import com.davenieljessondjiwandana.vp_alp_android.data.dto.UbahKabkotaRequest
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiClient
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiService
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import com.davenieljessondjiwandana.vp_alp_android.util.safeCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KeranjangRepository(
    private val api: ApiService = ApiClient.api,
) {

    // Server membalas 404 kalau user belum punya keranjang draft. Itu bukan error, artinya keranjang kosong.
    suspend fun getKeranjang(): ApiResult<KeranjangDto?> {
        val hasil = catat(safeCall { api.getKeranjang() })
        if (hasil is ApiResult.Error && hasil.code == 404) {
            _jumlahItem.value = 0
            return ApiResult.Success(null)
        }
        return hasil
    }

    suspend fun tambahItem(bahanId: String, jumlah: Double, kabkota: String?): ApiResult<KeranjangDto> {
        return catat(safeCall { api.tambahItem(TambahItemRequest(bahanId, jumlah, kabkota)) })
    }

    // Server membalas 404 kalau user belum pernah selesai belanja.
    suspend fun ulangiTerakhir(): ApiResult<KeranjangDto> {
        val hasil = catat(safeCall { api.ulangiKeranjang() })
        if (hasil is ApiResult.Error && hasil.code == 404) {
            return ApiResult.Error("Belum ada riwayat belanja")
        }
        return hasil
    }

    suspend fun ubahJumlah(itemId: String, jumlah: Double): ApiResult<KeranjangDto> {
        return catat(safeCall { api.ubahJumlah(itemId, UbahJumlahRequest(jumlah)) })
    }

    suspend fun hapusItem(itemId: String): ApiResult<KeranjangDto> {
        return catat(safeCall { api.hapusItem(itemId) })
    }

    suspend fun ubahKabkota(kabkota: String): ApiResult<KeranjangDto> {
        return catat(safeCall { api.ubahKabkota(UbahKabkotaRequest(kabkota)) })
    }

    suspend fun kosongkan(): ApiResult<Unit> {
        val hasil = safeCall { api.hapusKeranjang() }
        if (hasil is ApiResult.Success) {
            _jumlahItem.value = 0
        }
        return hasil
    }

    // hargaPerBahan: bahanId -> harga satuan yang benar-benar dibayar. tidakDibeli: bahanId yang batal dibeli.
    suspend fun selesai(hargaPerBahan: Map<String, Int>, tidakDibeli: List<String>): ApiResult<RiwayatDetailDto> {
        val items = hargaPerBahan.map { (bahanId, harga) -> SelesaiItemRequest(bahanId, harga) }
        val hasil = safeCall { api.selesaiBelanja(SelesaiRequest(items, tidakDibeli)) }
        if (hasil is ApiResult.Success) {
            _jumlahItem.value = 0
        }
        return hasil
    }

    private fun catat(hasil: ApiResult<KeranjangDto>): ApiResult<KeranjangDto> {
        if (hasil is ApiResult.Success) {
            _jumlahItem.value = hasil.data.items.size
        }
        return hasil
    }

    companion object {
        // Dipakai bersama semua layar, supaya angka di bottom nav ikut berubah dari mana pun keranjang diubah.
        private val _jumlahItem = MutableStateFlow(0)
        val jumlahItem: StateFlow<Int> = _jumlahItem.asStateFlow()

        // Dipanggil saat keluar, supaya user berikutnya tidak melihat jumlah milik user ini.
        fun resetJumlah() {
            _jumlahItem.value = 0
        }
    }
}
