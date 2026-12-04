package com.davenieljessondjiwandana.vp_alp_android.models.dto

data class SorotanItemDto(
    val bahanId: String,
    val nama: String,
    val satuan: String,
    val hargaTerbaru: Int,
    val hargaPembanding: Int,
    val persen: Double,
)

data class SorotanResponseDto(
    val kabkota: String,
    val tanggalTerbaru: String,
    val tanggalPembanding: String,
    val naik: List<SorotanItemDto>,
    val turun: List<SorotanItemDto>,
)