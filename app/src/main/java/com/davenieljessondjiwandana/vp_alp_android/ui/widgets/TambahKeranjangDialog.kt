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

private val Teal = Color(0xFF0E7C86)
private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)
private val Merah = Color(0xFFB3261E)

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
        shape = RoundedCornerShape(26.dp),
        title = {
            Text("Tambah ke keranjang", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(item.nama, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                val harga = item.harga
                val keteranganHarga = if (harga == null) {
                    "Harga belum tersedia di $namaDaerah"
                } else {
                    "Estimasi ${formatRupiah(harga)} / ${item.satuan} di $namaDaerah"
                }
                Text(keteranganHarga, color = Abu, fontSize = 15.sp)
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
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Teal,
                        focusedLabelColor = Teal,
                        cursorColor = Teal,
                    ),
                )
                if (!valid) {
                    Text("Jumlah harus lebih dari 0", color = Merah, fontSize = 14.sp)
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
                colors = ButtonDefaults.buttonColors(containerColor = Teal),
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
