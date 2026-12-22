package com.davenieljessondjiwandana.vp_alp_android.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.R

// Figtree (SIL Open Font License)
private val Figtree = FontFamily(
    Font(R.font.figtree_regular, FontWeight.Normal),
    Font(R.font.figtree_medium, FontWeight.Medium),
    Font(R.font.figtree_semibold, FontWeight.SemiBold),
)

// tnum = semua angka sama lebar, supaya harga di daftar rata.
private fun TextStyle.figtree(): TextStyle {
    return copy(fontFamily = Figtree, fontFeatureSettings = "tnum", letterSpacing = 0.sp)
}

private val bawaan = Typography()

val Typography = Typography(
    headlineSmall = bawaan.headlineSmall.figtree(),
    titleMedium = bawaan.titleMedium.figtree(),
    // Gaya awal semua Text. Tinggi baris dibiarkan mengikuti ukuran huruf masing-masing.
    bodyLarge = TextStyle(fontSize = 16.sp).figtree(),
    bodyMedium = bawaan.bodyMedium.figtree(),
    bodySmall = bawaan.bodySmall.figtree(),
    labelLarge = bawaan.labelLarge.figtree(),
    labelSmall = bawaan.labelSmall.figtree(),
)
