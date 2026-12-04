package com.davenieljessondjiwandana.vp_alp_android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class HargaItemDto(
    val bahanId: String,
    val nama: String,
    val satuan: String,
    val kategori: String?,
    // null = harga belum tersedia di daerah itu
    val harga: Int?,
)

@Serializable
data class HargaResponseDto(
    val kabkota: String,
    // null kalau daerah belum punya data sama sekali
    val tanggal: String?,
    val sumber: String,
    val data: List<HargaItemDto>,
)

@Serializable
data class HargaPointDto(
    val tanggal: String,
    val harga: Int,
)

// Respons /api/harga?kabkota=...&bahan_id=... (tanggal urut naik)
@Serializable
data class HargaSeriesDto(
    val kabkota: String,
    val bahanId: String,
    val sumber: String,
    val data: List<HargaPointDto>,
)
