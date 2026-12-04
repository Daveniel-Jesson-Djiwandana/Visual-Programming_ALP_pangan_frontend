package com.davenieljessondjiwandana.vp_alp_android.repository

import com.davenieljessondjiwandana.vp_alp_android.models.dto.SorotanItemDto
import com.davenieljessondjiwandana.vp_alp_android.models.dto.SorotanResponseDto


object SorotanDummy {
    val data = SorotanResponseDto(
        kabkota = "surabayakota",
        tanggalTerbaru = "2026-11-28",
        tanggalPembanding = "2026-11-21",
        naik = listOf(
            SorotanItemDto("dummy-1", "Cabe Rawit Merah", "kg", 45000, 40000, 12.5),
            SorotanItemDto("dummy-2", "Bawang Merah", "kg", 38000, 35000, 8.57),
            SorotanItemDto("dummy-3", "Telur Ayam Ras", "kg", 29500, 28000, 5.36),
        ),
        turun = listOf(
            SorotanItemDto("dummy-4", "Bawang Putih", "kg", 31000, 34000, -8.82),
            SorotanItemDto("dummy-5", "Cabe Merah Besar", "kg", 52000, 56000, -7.14),
        ),
    )
}