package com.davenieljessondjiwandana.vp_alp_android.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

// ORDER BY rowid = urutan simpan, jadi sama dengan urutan dari server.
@Dao
interface HargaDao {

    @Query("SELECT * FROM kabkota ORDER BY rowid")
    suspend fun getKabkota(): List<KabkotaEntity>

    @Query("SELECT * FROM harga WHERE kabkota = :kabkota ORDER BY rowid")
    suspend fun getHarga(kabkota: String): List<HargaEntity>

    @Query("SELECT * FROM harga_series WHERE kabkota = :kabkota AND bahanId = :bahanId ORDER BY tanggal")
    suspend fun getSeries(kabkota: String, bahanId: String): List<HargaSeriesEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun simpanKabkota(daftar: List<KabkotaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun simpanHarga(daftar: List<HargaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun simpanSeries(daftar: List<HargaSeriesEntity>)

    @Query("DELETE FROM kabkota")
    suspend fun hapusKabkota()

    @Query("DELETE FROM harga WHERE kabkota = :kabkota")
    suspend fun hapusHarga(kabkota: String)

    @Query("DELETE FROM harga_series WHERE kabkota = :kabkota AND bahanId = :bahanId")
    suspend fun hapusSeries(kabkota: String, bahanId: String)

    // Data lama dihapus dulu, karena yang disimpan hanya data terbaru.
    @Transaction
    suspend fun gantiKabkota(daftar: List<KabkotaEntity>) {
        hapusKabkota()
        simpanKabkota(daftar)
    }

    @Transaction
    suspend fun gantiHarga(kabkota: String, daftar: List<HargaEntity>) {
        hapusHarga(kabkota)
        simpanHarga(daftar)
    }

    @Transaction
    suspend fun gantiSeries(kabkota: String, bahanId: String, daftar: List<HargaSeriesEntity>) {
        hapusSeries(kabkota, bahanId)
        simpanSeries(daftar)
    }
}
