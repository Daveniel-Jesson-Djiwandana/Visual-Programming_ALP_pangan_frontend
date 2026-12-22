package com.davenieljessondjiwandana.vp_alp_android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class SorotanItemDto(
    val bahanId: String,
    val nama: String,
    val satuan: String,
    val hargaTerbaru: Int,
    val hargaPembanding: Int,
    // Negatif = harga turun
    val persen: Double,
)

// Respons GET /api/sorotan
@Serializable
data class SorotanResponseDto(
    val kabkota: String,
    val tanggalTerbaru: String?,
    // null kalau belum ada tanggal lain untuk dibandingkan
    val tanggalPembanding: String?,
    val naik: List<SorotanItemDto>,
    val turun: List<SorotanItemDto>,
)

// Respons GET /api/sorotan/harian. Semua null kalau belum ada harga yang berubah.
@Serializable
data class SorotanHarianDto(
    val kabkota: String,
    val tanggal: String?,
    val tanggalPembanding: String?,
    val item: SorotanItemDto?,
)
