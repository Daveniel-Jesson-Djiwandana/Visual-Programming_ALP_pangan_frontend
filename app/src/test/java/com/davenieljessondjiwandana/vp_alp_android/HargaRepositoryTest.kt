package com.davenieljessondjiwandana.vp_alp_android

import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaResponseDto
import com.davenieljessondjiwandana.vp_alp_android.data.local.HargaDao
import com.davenieljessondjiwandana.vp_alp_android.data.local.HargaEntity
import com.davenieljessondjiwandana.vp_alp_android.data.local.HargaSeriesEntity
import com.davenieljessondjiwandana.vp_alp_android.data.local.KabkotaEntity
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiClient
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiService
import com.davenieljessondjiwandana.vp_alp_android.repository.HargaRepository
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

private class ApiPalsu : ApiService by ApiClient.api {
    var gagal: Exception? = null
    val respons = HargaResponseDto(
        kabkota = "3578",
        tanggal = "2026-11-28",
        sumber = "Siskaperbapo",
        data = listOf(HargaItemDto("beras", "Beras", "kg", null, 14000)),
    )

    override suspend fun getHarga(kabkota: String): HargaResponseDto {
        gagal?.let { throw it }
        return respons
    }
}

private class DaoPalsu : HargaDao {
    private val harga = mutableListOf<HargaEntity>()

    override suspend fun getHarga(kabkota: String) = harga.filter { it.kabkota == kabkota }
    override suspend fun simpanHarga(daftar: List<HargaEntity>) { harga.addAll(daftar) }
    override suspend fun hapusHarga(kabkota: String) { harga.removeAll { it.kabkota == kabkota } }

    override suspend fun getKabkota() = emptyList<KabkotaEntity>()
    override suspend fun getSeries(kabkota: String, bahanId: String) = emptyList<HargaSeriesEntity>()
    override suspend fun simpanKabkota(daftar: List<KabkotaEntity>) {}
    override suspend fun simpanSeries(daftar: List<HargaSeriesEntity>) {}
    override suspend fun hapusKabkota() {}
    override suspend fun hapusSeries(kabkota: String, bahanId: String) {}
}

class HargaRepositoryTest {

    @Test
    fun cacheHanyaDipakaiSaatTidakAdaKoneksi() = runBlocking {
        val api = ApiPalsu()
        val repository = HargaRepository(api, DaoPalsu())
        // Error tanpa kode HTTP (IOException memanggil Log Android, tidak tersedia di unit test)
        val tanpaKode = SerializationException("gagal")

        // Cache masih kosong
        api.gagal = tanpaKode
        assertTrue(repository.getHarga("3578") is ApiResult.Error)

        api.gagal = null
        assertEquals(ApiResult.Success(api.respons), repository.getHarga("3578"))
        assertFalse(repository.hargaOffline)

        api.gagal = tanpaKode
        assertEquals(ApiResult.Success(api.respons), repository.getHarga("3578"))
        assertTrue(repository.hargaOffline)
        assertTrue(repository.getHarga("3573") is ApiResult.Error)

        // Error dari server tidak boleh ditutupi data lama
        api.gagal = HttpException(Response.error<Any>(500, "".toResponseBody()))
        assertEquals(500, (repository.getHarga("3578") as ApiResult.Error).code)
        assertFalse(repository.hargaOffline)
    }
}
