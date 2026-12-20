package com.davenieljessondjiwandana.vp_alp_android.repository

import android.database.SQLException
import android.util.Log
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaPointDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaResponseDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaSeriesDto
import com.davenieljessondjiwandana.vp_alp_android.data.dto.KabkotaDto
import com.davenieljessondjiwandana.vp_alp_android.data.local.AppDatabase
import com.davenieljessondjiwandana.vp_alp_android.data.local.HargaDao
import com.davenieljessondjiwandana.vp_alp_android.data.local.HargaEntity
import com.davenieljessondjiwandana.vp_alp_android.data.local.HargaSeriesEntity
import com.davenieljessondjiwandana.vp_alp_android.data.local.KabkotaEntity
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiClient
import com.davenieljessondjiwandana.vp_alp_android.data.remote.ApiService
import com.davenieljessondjiwandana.vp_alp_android.util.ApiResult
import com.davenieljessondjiwandana.vp_alp_android.util.safeCall

// Data dari server disimpan ke Room. Kalau tidak ada koneksi (code null), pakai data tersimpan.
class HargaRepository(
    private val api: ApiService = ApiClient.api,
    private val dao: HargaDao = AppDatabase.hargaDao,
) {

    // true kalau hasil getHarga terakhir berasal dari data tersimpan
    var hargaOffline = false
        private set

    suspend fun getKabkota(): ApiResult<List<KabkotaDto>> {
        val hasil = safeCall { api.getKabkota() }
        if (hasil is ApiResult.Success) {
            simpan { dao.gantiKabkota(hasil.data.map { KabkotaEntity(it.kode, it.nama) }) }
        } else if (hasil is ApiResult.Error && hasil.code == null) {
            val tersimpan = baca { dao.getKabkota() }
            if (tersimpan.isNotEmpty()) {
                return ApiResult.Success(tersimpan.map { KabkotaDto(it.kode, it.nama) })
            }
        }
        return hasil
    }

    suspend fun getHarga(kabkota: String): ApiResult<HargaResponseDto> {
        hargaOffline = false
        val hasil = safeCall { api.getHarga(kabkota) }
        if (hasil is ApiResult.Success) {
            val respons = hasil.data
            simpan {
                dao.gantiHarga(
                    kabkota,
                    respons.data.map {
                        HargaEntity(
                            kabkota = kabkota,
                            bahanId = it.bahanId,
                            nama = it.nama,
                            satuan = it.satuan,
                            kategori = it.kategori,
                            harga = it.harga,
                            tanggal = respons.tanggal,
                            sumber = respons.sumber,
                        )
                    },
                )
            }
        } else if (hasil is ApiResult.Error && hasil.code == null) {
            val tersimpan = baca { dao.getHarga(kabkota) }
            if (tersimpan.isNotEmpty()) {
                hargaOffline = true
                return ApiResult.Success(
                    HargaResponseDto(
                        kabkota = kabkota,
                        tanggal = tersimpan.first().tanggal,
                        sumber = tersimpan.first().sumber,
                        data = tersimpan.map {
                            HargaItemDto(
                                bahanId = it.bahanId,
                                nama = it.nama,
                                satuan = it.satuan,
                                kategori = it.kategori,
                                harga = it.harga,
                            )
                        },
                    ),
                )
            }
        }
        return hasil
    }

    suspend fun getHargaSeries(kabkota: String, bahanId: String): ApiResult<HargaSeriesDto> {
        val hasil = safeCall { api.getHargaSeries(kabkota, bahanId) }
        if (hasil is ApiResult.Success) {
            val respons = hasil.data
            simpan {
                dao.gantiSeries(
                    kabkota,
                    bahanId,
                    respons.data.map { HargaSeriesEntity(kabkota, bahanId, it.tanggal, it.harga, respons.sumber) },
                )
            }
        } else if (hasil is ApiResult.Error && hasil.code == null) {
            val tersimpan = baca { dao.getSeries(kabkota, bahanId) }
            if (tersimpan.isNotEmpty()) {
                return ApiResult.Success(
                    HargaSeriesDto(
                        kabkota = kabkota,
                        bahanId = bahanId,
                        sumber = tersimpan.first().sumber,
                        data = tersimpan.map { HargaPointDto(it.tanggal, it.harga) },
                    ),
                )
            }
        }
        return hasil
    }

    // Gagal menyimpan cache (misalnya memori HP penuh) tidak boleh menggagalkan data dari server.
    private suspend fun simpan(aksi: suspend () -> Unit) {
        try {
            aksi()
        } catch (e: SQLException) {
            Log.w("HargaRepository", "Gagal menyimpan cache", e)
        }
    }

    private suspend fun <T> baca(aksi: suspend () -> List<T>): List<T> {
        return try {
            aksi()
        } catch (e: SQLException) {
            Log.w("HargaRepository", "Gagal membaca cache", e)
            emptyList()
        }
    }
}
