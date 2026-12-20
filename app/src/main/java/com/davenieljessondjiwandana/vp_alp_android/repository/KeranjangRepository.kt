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

class KeranjangRepository(
    private val api: ApiService = ApiClient.api,
) {

    // Server membalas 404 kalau user belum punya keranjang draft. Itu bukan error, artinya keranjang kosong.
    suspend fun getKeranjang(): ApiResult<KeranjangDto?> {
        val hasil = safeCall { api.getKeranjang() }
        if (hasil is ApiResult.Error && hasil.code == 404) {
            return ApiResult.Success(null)
        }
        return hasil
    }

    suspend fun tambahItem(bahanId: String, jumlah: Double, kabkota: String?): ApiResult<KeranjangDto> {
        return safeCall { api.tambahItem(TambahItemRequest(bahanId, jumlah, kabkota)) }
    }

    // Server membalas 404 kalau user belum pernah selesai belanja.
    suspend fun ulangiTerakhir(): ApiResult<KeranjangDto> {
        val hasil = safeCall { api.ulangiKeranjang() }
        if (hasil is ApiResult.Error && hasil.code == 404) {
            return ApiResult.Error("Belum ada riwayat belanja")
        }
        return hasil
    }

    suspend fun ubahJumlah(itemId: String, jumlah: Double): ApiResult<KeranjangDto> {
        return safeCall { api.ubahJumlah(itemId, UbahJumlahRequest(jumlah)) }
    }

    suspend fun hapusItem(itemId: String): ApiResult<KeranjangDto> {
        return safeCall { api.hapusItem(itemId) }
    }

    suspend fun ubahKabkota(kabkota: String): ApiResult<KeranjangDto> {
        return safeCall { api.ubahKabkota(UbahKabkotaRequest(kabkota)) }
    }

    suspend fun kosongkan(): ApiResult<Unit> {
        return safeCall { api.hapusKeranjang() }
    }

    // hargaPerBahan: bahanId -> harga satuan yang benar-benar dibayar. tidakDibeli: bahanId yang batal dibeli.
    suspend fun selesai(hargaPerBahan: Map<String, Int>, tidakDibeli: List<String>): ApiResult<RiwayatDetailDto> {
        val items = hargaPerBahan.map { (bahanId, harga) -> SelesaiItemRequest(bahanId, harga) }
        return safeCall { api.selesaiBelanja(SelesaiRequest(items, tidakDibeli)) }
    }
}
