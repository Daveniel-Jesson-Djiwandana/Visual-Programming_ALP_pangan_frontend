package com.davenieljessondjiwandana.vp_alp_android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class EstimasiAktualDto(
    val riwayatId: String,
    // ISO, contoh 2026-12-04T15:30:00.000Z
    val tanggalSelesai: String,
    val namaKabkota: String,
    val totalEstimasi: Int,
    val totalSebenarnya: Int,
    val selisih: Int,
)

// Respons GET /api/statistik/estimasi-vs-aktual (terlama dulu)
@Serializable
data class EstimasiAktualResponseDto(
    val data: List<EstimasiAktualDto>,
)

@Serializable
data class KontribusiBahanDto(
    val bahanId: String,
    val namaBahan: String,
    val satuan: String,
    // Positif = membuat total lebih mahal dari estimasi
    val kontribusi: Int,
    val jumlahBelanja: Int,
)

// Respons GET /api/statistik/per-bahan
@Serializable
data class PerBahanResponseDto(
    val periode: String,
    val data: List<KontribusiBahanDto>,
)
