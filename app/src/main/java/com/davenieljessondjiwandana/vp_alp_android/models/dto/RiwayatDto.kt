package com.davenieljessondjiwandana.vp_alp_android.data.dto

import kotlinx.serialization.Serializable

// Respons GET /api/riwayat/{id} dan POST /api/keranjang/selesai
@Serializable
data class ItemRiwayatDto(
    val id: String,
    val bahanId: String,
    val namaBahan: String,
    val satuan: String,
    val jumlah: Double,
    val hargaEstimasi: Int,
    val hargaSebenarnya: Int,
)

@Serializable
data class RiwayatDetailDto(
    val id: String,
    // ISO, contoh 2026-12-04T15:30:00.000Z
    val tanggalSelesai: String,
    val kabkota: String,
    val namaKabkota: String,
    val totalEstimasi: Int,
    val totalSebenarnya: Int,
    // totalSebenarnya - totalEstimasi
    val selisih: Int,
    val items: List<ItemRiwayatDto>,
)

// Satu baris di GET /api/riwayat (terbaru dulu)
@Serializable
data class RiwayatRingkasanDto(
    val id: String,
    val tanggalSelesai: String,
    val kabkota: String,
    val namaKabkota: String,
    val totalEstimasi: Int,
    val totalSebenarnya: Int,
    val selisih: Int,
    val jumlahItem: Int,
)
