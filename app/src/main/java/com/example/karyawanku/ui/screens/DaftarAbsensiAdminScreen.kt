package com.example.karyawanku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.karyawanku.data.model.AbsensiData
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.AbsensiUiState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun DaftarAbsensiAdminScreen(
    uiState: AbsensiUiState,
    onFilterChange: (String, String?) -> Unit,
    onKoreksi: (Int) -> Unit,
    onHapus: (Int) -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    var tanggal by rememberSaveable {
        mutableStateOf(
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            ).apply {
                timeZone = TimeZone.getTimeZone("Asia/Jakarta")
            }.format(Date())
        )
    }

    var search by rememberSaveable {
        mutableStateOf("")
    }

    var dataHapus by remember {
        mutableStateOf<AbsensiData?>(null)
    }

    // Memuat data berdasarkan tanggal dan pencarian
    LaunchedEffect(tanggal, search) {
        delay(350)

        onFilterChange(
            tanggal,
            search.trim().ifBlank { null }
        )
    }

    AdminFormLayout(
        title = "Absensi Karyawan",
        isLoading = uiState.isLoading,
        onBack = onBack,
        onNavigate = onNavigate,
        selectedIndex = 2
    ) {

        TanggalPickerField(
            label = "Tanggal Absensi",
            value = tanggal,
            onDateSelected = { tanggal = it },
            enabled = !uiState.isLoading
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = search,
            onValueChange = {
                if (it.length <= 100) {
                    search = it
                }
            },
            placeholder = {
                Text("Cari nama atau NIK")
            },
            singleLine = true,
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.message != null) {
            Text(
                text = uiState.message.orEmpty(),
                color = if (uiState.actionSuccess) {
                    SuccessGreen
                } else {
                    ErrorRed
                }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (uiState.isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        } else if (uiState.daftarAbsensi.isEmpty()) {
            Text(
                text = "Tidak ada data absensi pada tanggal ini.",
                color = TextSecondary
            )
        }

        uiState.daftarAbsensi.forEach { absensi ->

            CardAbsensiAdmin(
                absensi = absensi,
                isLoading = uiState.isLoading,

                onKoreksi = {
                    absensi.id?.let { onKoreksi(it) }
                },

                onHapus = {
                    dataHapus = absensi
                }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // Konfirmasi penghapusan absensi
    dataHapus?.let { absensi ->

        AlertDialog(
            onDismissRequest = {
                dataHapus = null
            },

            title = {
                Text("Hapus Absensi?")
            },

            text = {
                Text(
                    "Apakah Anda yakin ingin menghapus " +
                            "absensi ${absensi.nama ?: "karyawan"}?"
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        absensi.id?.let { onHapus(it) }
                        dataHapus = null
                    }
                ) {
                    Text("Hapus", color = ErrorRed)
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        dataHapus = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

// Kartu data absensi karyawan
@Composable
private fun CardAbsensiAdmin(
    absensi: AbsensiData,
    isLoading: Boolean,
    onKoreksi: () -> Unit,
    onHapus: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(
            containerColor = BackgroundWhite
        ),

        border = BorderStroke(1.dp, BorderBlue)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = absensi.nama ?: "Karyawan",
                style = MaterialTheme.typography.titleMedium,
                color = TextDark
            )

            Text(
                text = "NIK: ${absensi.nik ?: "-"}",
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            StatusAbsensi(absensi.status)

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Jam Masuk", color = TextSecondary)
                    Text(absensi.jamMasuk?.take(5) ?: "-")
                }

                Column {
                    Text("Jam Pulang", color = TextSecondary)
                    Text(absensi.jamPulang?.take(5) ?: "-")
                }
            }

            if (!absensi.keterangan.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Keterangan: ${absensi.keterangan}",
                    color = TextSecondary
                )
            }

            if (absensi.id != null) {
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Button(
                        onClick = onKoreksi,
                        enabled = !isLoading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Koreksi")
                    }

                    OutlinedButton(
                        onClick = onHapus,
                        enabled = !isLoading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Hapus", color = ErrorRed)
                    }
                }
            }
        }
    }
}