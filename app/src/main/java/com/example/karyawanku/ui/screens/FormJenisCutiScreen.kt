package com.example.karyawanku.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.karyawanku.ui.theme.KaryawankuTheme
import com.example.karyawanku.ui.viewmodel.CutiUiState

@Composable
fun FormJenisCutiScreen(
    id: Int? = null,
    uiState: CutiUiState,
    onLoad: (Int) -> Unit,
    onSave: (Int?, String, Int) -> Unit,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onNavigate: (Int) -> Unit
) {
    val isEdit = id != null

    var namaJenis by rememberSaveable(id) {
        mutableStateOf("")
    }

    var maksHari by rememberSaveable(id) {
        mutableStateOf("")
    }

    var initialized by rememberSaveable(id) {
        mutableStateOf(!isEdit)
    }

    // Memuat data ketika mengubah jenis cuti
    LaunchedEffect(id) {
        if (id != null) {
            onLoad(id)
        }
    }

    LaunchedEffect(uiState.detailJenisCuti) {
        val detail = uiState.detailJenisCuti

        if (isEdit && !initialized && detail?.id == id) {
            if (detail != null) {
                namaJenis = detail.namaJenis
                maksHari = detail.maksHari.toString()
                initialized = true
            }
        }
    }

    // Kembali ke daftar setelah berhasil menyimpan
    LaunchedEffect(uiState.actionSuccess) {
        if (uiState.actionSuccess) {
            onSaved()
        }
    }

    val jumlahHari = maksHari.toIntOrNull()

    val formValid =
        namaJenis.isNotBlank() &&
                namaJenis.trim().length <= 50 &&
                jumlahHari != null &&
                jumlahHari in 1..30

    AdminFormLayout(
        title = if (isEdit) {
            "Ubah Jenis Cuti"
        } else {
            "Tambah Jenis Cuti"
        },
        isLoading = uiState.isLoading,
        onBack = onBack,
        onNavigate = onNavigate
    ) {
        AdminFormField(
            label = "Nama Jenis Cuti",
            value = namaJenis,
            onValueChange = {
                if (it.length <= 50) {
                    namaJenis = it
                }
            },
            placeholder = "Masukkan nama jenis cuti",
            enabled = !uiState.isLoading && initialized
        )

        AdminFormField(
            label = "Maksimal Hari",
            value = maksHari,
            onValueChange = {
                if (it.all { char -> char.isDigit() } &&
                    it.length <= 2
                ) {
                    maksHari = it
                }
            },
            placeholder = "Masukkan maksimal hari cuti",
            keyboardType = KeyboardType.Number,
            enabled = !uiState.isLoading && initialized
        )

        Text(
            text = "Maksimal hari cuti antara 1 sampai 30 hari.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (uiState.message != null &&
            !uiState.actionSuccess
        ) {
            Text(
                text = uiState.message.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (isEdit && !initialized && !uiState.isLoading) {
            OutlinedButton(
                onClick = {
                    id?.let { onLoad(it) }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Muat Ulang Data")
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        Button(
            onClick = {
                onSave(
                    id,
                    namaJenis.trim(),
                    maksHari.toIntOrNull() ?: 0
                )
            },
            enabled = formValid &&
                    initialized &&
                    !uiState.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                if (uiState.isLoading) {
                    "Menyimpan..."
                } else {
                    "Simpan"
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBack,
            enabled = !uiState.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Batal")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FormJenisCutiPreview() {
    KaryawankuTheme {
        FormJenisCutiScreen(
            uiState = CutiUiState(),
            onLoad = {},
            onSave = { _, _, _ -> },
            onBack = {},
            onSaved = {},
            onNavigate = {}
        )
    }
}