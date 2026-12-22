package com.davenieljessondjiwandana.vp_alp_android.repository

import com.davenieljessondjiwandana.vp_alp_android.data.dto.EstimasiAktualDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KontribusiBahanDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.PrediksiDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanHarianDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanResponseDto
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiClient
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiService
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import com.davenieljessondjiwandana.vp_alp_android.util.safeCall

class AnalisisRepository(
    private val api: ApiService = ApiClient.api,
) {

    suspend fun getSorotan(kabkota: String): ApiResult<SorotanResponseDto> {
        return safeCall { api.getSorotan(kabkota) }
    }

    suspend fun getSorotanHarian(kabkota: String): ApiResult<SorotanHarianDto> {
        return safeCall { api.getSorotanHarian(kabkota) }
    }

    suspend fun getPrediksi(kabkota: String, bahanId: String): ApiResult<PrediksiDto> {
        return safeCall { api.getPrediksi(kabkota, bahanId, hari = 7) }
    }

    suspend fun getEstimasiVsAktual(): ApiResult<List<EstimasiAktualDto>> {
        return safeCall { api.getEstimasiVsAktual().data }
    }

    // periode: "30", "90", atau "semua"
    suspend fun getPerBahan(periode: String): ApiResult<List<KontribusiBahanDto>> {
        return safeCall { api.getPerBahan(periode).data }
    }
}
