package com.davenieljessondjiwandana.vp_alp_android.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davenieljessondjiwandana.vp_alp_android.data.dto.HargaItemDto
import com.davenieljessondjiwandana.vp_alp_android.util.formatRupiah

private val Hijau = Color(0xFF1E3A2B)
private val Ink = Color(0xFF1B2A20)
private val Abu = Color(0xFF66736A)
private val Merah = Color(0xFFC62828)

// Dialog untuk memilih jumlah sebelum bahan dimasukkan ke keranjang.
@Composable
fun TambahKeranjangDialog(
    item: HargaItemDto,
    namaDaerah: String,
    onTambah: (Double) -> Unit,
    onBatal: () -> Unit,
) {
    var teksJumlah by remember { mutableStateOf("1") }
    // Koma diterima juga karena keyboard Indonesia sering memakai koma desimal.
    val jumlah = teksJumlah.replace(',', '.').toDoubleOrNull()
    val valid = jumlah != null && jumlah > 0.0

    AlertDialog(
        onDismissRequest = onBatal,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text("Tambah ke keranjang", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(item.nama, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                val harga = item.harga
                val keteranganHarga = if (harga == null) {
                    "Harga belum tersedia di $namaDaerah"
                } else {
                    "Estimasi ${formatRupiah(harga)} / ${item.satuan} di $namaDaerah"
                }
                Text(keteranganHarga, color = Abu, fontSize = 13.sp)
                OutlinedTextField(
                    value = teksJumlah,
                    onValueChange = { input ->
                        teksJumlah = input.filter { it.isDigit() || it == '.' || it == ',' }
                    },
                    label = { Text("Jumlah (${item.satuan})") },
                    singleLine = true,
                    isError = !valid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Hijau,
                        focusedLabelColor = Hijau,
                        cursorColor = Hijau,
                    ),
                )
                if (!valid) {
                    Text("Jumlah harus lebih dari 0", color = Merah, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (jumlah != null && valid) {
                        onTambah(jumlah)
                    }
                },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(containerColor = Hijau),
                shape = CircleShape,
            ) {
                Text("Tambah", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) {
                Text("Batal", color = Abu)
            }
        },
    )
}
