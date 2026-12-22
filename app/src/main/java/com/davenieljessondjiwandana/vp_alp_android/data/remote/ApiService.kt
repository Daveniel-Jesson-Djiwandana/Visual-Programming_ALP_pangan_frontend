package com.davenieljessondjiwandana.vp_alp_android.data.remote

import com.davenieljessondjiwandana.vp_alp_android.data.dto.EstimasiAktualResponseDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaResponseDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaSeriesDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KeranjangDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.LoginRequest
import com.davenieljessondjiwandana.vp_alp_android.data.dto.LoginResponse
import com.davenieljessondjiwandana.vp_alp_android.data.dto.PerBahanResponseDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.PrediksiDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RegisterRequest
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatDetailDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.RiwayatRingkasanDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SelesaiRequest
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanHarianDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.SorotanResponseDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.TambahItemRequest
import com.davenieljessondjiwandana.vp_alp_android.data.dto.UbahJumlahRequest
import com.davenieljessondjiwandana.vp_alp_android.data.dto.UbahKabkotaRequest
import com.davenieljessondjiwandana.vp_alp_android.data.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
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

    @GET("api/sorotan")
    suspend fun getSorotan(
        @Query("kabkota") kabkota: String,
    ): SorotanResponseDto

    @GET("api/sorotan/harian")
    suspend fun getSorotanHarian(
        @Query("kabkota") kabkota: String,
    ): SorotanHarianDto

    @GET("api/prediksi")
    suspend fun getPrediksi(
        @Query("kabkota") kabkota: String,
        @Query("bahan_id") bahanId: String,
        @Query("hari") hari: Int,
    ): PrediksiDto

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): UserDto

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    // Header Authorization ditambahkan otomatis oleh interceptor di ApiClient.
    @GET("api/auth/me")
    suspend fun getMe(): UserDto

    // Semua endpoint keranjang wajib login (Bearer).
    @GET("api/keranjang")
    suspend fun getKeranjang(): KeranjangDto

    @PATCH("api/keranjang")
    suspend fun ubahKabkota(@Body body: UbahKabkotaRequest): KeranjangDto

    // Server membalas 204 tanpa body
    @DELETE("api/keranjang")
    suspend fun hapusKeranjang()

    @POST("api/keranjang/items")
    suspend fun tambahItem(@Body body: TambahItemRequest): KeranjangDto

    @PATCH("api/keranjang/items/{itemId}")
    suspend fun ubahJumlah(
        @Path("itemId") itemId: String,
        @Body body: UbahJumlahRequest,
    ): KeranjangDto

    @DELETE("api/keranjang/items/{itemId}")
    suspend fun hapusItem(@Path("itemId") itemId: String): KeranjangDto

    @POST("api/keranjang/selesai")
    suspend fun selesaiBelanja(@Body body: SelesaiRequest): RiwayatDetailDto

    // Mengisi keranjang kosong dengan bahan dari belanja terakhir
    @POST("api/keranjang/ulangi")
    suspend fun ulangiKeranjang(): KeranjangDto

    // Riwayat dan statistik juga wajib login (Bearer).
    @GET("api/riwayat")
    suspend fun getRiwayat(): List<RiwayatRingkasanDto>

    @GET("api/riwayat/{id}")
    suspend fun getRiwayatDetail(@Path("id") id: String): RiwayatDetailDto

    @GET("api/statistik/estimasi-vs-aktual")
    suspend fun getEstimasiVsAktual(): EstimasiAktualResponseDto

    @GET("api/statistik/per-bahan")
    suspend fun getPerBahan(@Query("periode") periode: String): PerBahanResponseDto
}
