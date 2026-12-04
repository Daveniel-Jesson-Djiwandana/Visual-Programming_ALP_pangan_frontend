package com.davenieljessondjiwandana.vp_alp_android.repository

import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatDetailDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatRingkasanDto
import com.davenieljessondjiwandana.vp_alp_android.data.local.TokenStore
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiClient
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiService
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import com.davenieljessondjiwandana.vp_alp_android.util.safeCall

// Riwayat hanya bisa dibaca. Riwayat baru dibuat lewat Selesai belanja di layar Keranjang.
class RiwayatRepository(
    private val api: ApiService = ApiClient.api,
) {

    suspend fun getDaftar(): ApiResult<List<RiwayatRingkasanDto>> {
        val userId = TokenStore.userId ?: return belumLogin()
        return safeCall { api.getRiwayat(userId) }
    }

    suspend fun getDetail(id: String): ApiResult<RiwayatDetailDto> {
        val userId = TokenStore.userId ?: return belumLogin()
        return safeCall { api.getRiwayatDetail(userId, id) }
    }

    // Diperlakukan sama dengan balasan 401 dari server
    private fun belumLogin(): ApiResult.Error {
        return ApiResult.Error("Sesi berakhir, silakan masuk lagi", 401)
    }
}
