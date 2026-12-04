package com.davenieljessondjiwandana.vp_alp_android.repository

import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaResponseDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaSeriesDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiClient
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiService
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import com.davenieljessondjiwandana.vp_alp_android.util.safeCall

class HargaRepository(
    private val api: ApiService = ApiClient.api,
) {

    suspend fun getKabkota(): ApiResult<List<KabkotaDto>> {
        return safeCall { api.getKabkota() }
    }

    suspend fun getHarga(kabkota: String): ApiResult<HargaResponseDto> {
        return safeCall { api.getHarga(kabkota) }
    }

    suspend fun getHargaSeries(kabkota: String, bahanId: String): ApiResult<HargaSeriesDto> {
        return safeCall { api.getHargaSeries(kabkota, bahanId) }
    }
}
