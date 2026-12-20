package com.davenieljessondjiwandana.vp_alp_android.data.dto

import kotlinx.serialization.Serializable

// Bentuk respons sama dengan toDetail di pangan-api/src/services/keranjang.service.ts
@Serializable
data class ItemKeranjangDto(
    val id: String,
    val bahanId: String,
    val namaBahan: String,
    val satuan: String,
    val jumlah: Double,
    // 0 = harga belum tersedia di daerah keranjang
    val hargaEstimasi: Int,
    // jumlah x hargaEstimasi, dibulatkan oleh server
    val subtotal: Int,
)

@Serializable
data class KeranjangDto(
    val id: String,
    val kabkota: String,
    val namaKabkota: String,
    val status: String,
    val tanggalRencana: String,
    val totalEstimasi: Int,
    val items: List<ItemKeranjangDto>,
)

// Body POST /api/keranjang/items. kabkota hanya dipakai saat keranjang belum ada.
// Nilai null tidak ikut dikirim (kotlinx.serialization tidak mengirim nilai default).
@Serializable
data class TambahItemRequest(
    val bahanId: String,
    val jumlah: Double,
    val kabkota: String? = null,
)

// Body PATCH /api/keranjang/items/{itemId}
@Serializable
data class UbahJumlahRequest(
    val jumlah: Double,
)

// Body PATCH /api/keranjang
@Serializable
data class UbahKabkotaRequest(
    val kabkota: String,
)

// Body POST /api/keranjang/selesai. Setiap bahan di keranjang wajib ada tepat sekali,
// di items (dibeli) atau di tidakDibeli.
@Serializable
data class SelesaiItemRequest(
    val bahanId: String,
    val hargaSebenarnya: Int,
)

@Serializable
data class SelesaiRequest(
    val items: List<SelesaiItemRequest>,
    val tidakDibeli: List<String> = emptyList(),
)
