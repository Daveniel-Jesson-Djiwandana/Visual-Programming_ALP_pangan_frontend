package com.davenieljessondjiwandana.vp_alp_android.repository

import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatDetailDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatRingkasanDto
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiClient
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiService
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import com.davenieljessondjiwandana.vp_alp_android.util.safeCall

// Riwayat hanya bisa dibaca. Riwayat baru dibuat lewat Selesai belanja di layar Keranjang.
class RiwayatRepository(
    private val api: ApiService = ApiClient.api,
) {

    suspend fun getDaftar(): ApiResult<List<RiwayatRingkasanDto>> {
        return safeCall { api.getRiwayat() }
    }

    suspend fun getDetail(id: String): ApiResult<RiwayatDetailDto> {
        return safeCall { api.getRiwayatDetail(id) }
    }
}
