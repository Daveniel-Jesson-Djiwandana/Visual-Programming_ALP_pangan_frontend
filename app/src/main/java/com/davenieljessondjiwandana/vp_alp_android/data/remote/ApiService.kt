package com.davenieljessondjiwandana.vp_alp_android.data.remote

import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaResponseDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaSeriesDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import retrofit2.http.GET
import retrofit2.http.Query

// Path tanpa "/" di depan supaya digabung dengan API_BASE_URL.
interface ApiService {

    @GET("api/kabkota")
    suspend fun getKabkota(): List<KabkotaDto>

    @GET("api/harga")
    suspend fun getHarga(
        @Query("kabkota") kabkota: String,
    ): HargaResponseDto

    @GET("api/harga")
    suspend fun getHargaSeries(
        @Query("kabkota") kabkota: String,
        @Query("bahan_id") bahanId: String,
    ): HargaSeriesDto
}
