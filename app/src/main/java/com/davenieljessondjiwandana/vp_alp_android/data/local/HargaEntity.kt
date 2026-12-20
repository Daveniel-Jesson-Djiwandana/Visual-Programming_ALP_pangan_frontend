package com.davenieljessondjiwandana.vp_alp_android.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kabkota")
data class KabkotaEntity(
    @PrimaryKey val kode: String,
    val nama: String,
)

// Daftar harga terakhir per daerah
@Entity(tableName = "harga", primaryKeys = ["kabkota", "bahanId"])
data class HargaEntity(
    val kabkota: String,
    val bahanId: String,
    val nama: String,
    val satuan: String,
    val kategori: String?,
    val harga: Int?,
    val tanggal: String?,
    val sumber: String,
)

// Titik grafik harga per daerah dan bahan
@Entity(tableName = "harga_series", primaryKeys = ["kabkota", "bahanId", "tanggal"])
data class HargaSeriesEntity(
    val kabkota: String,
    val bahanId: String,
    val tanggal: String,
    val harga: Int,
    val sumber: String,
)
