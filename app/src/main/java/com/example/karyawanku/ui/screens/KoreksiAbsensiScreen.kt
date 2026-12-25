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

@Composable
fun KoreksiAbsensiScreen(
    absensi: AbsensiData?,
    uiState: AbsensiUiState,
    onSave: (Int, String, String?) -> Unit,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    var status by rememberSaveable(absensi?.id) {
        mutableStateOf(absensi?.status.orEmpty())
    }

    var keterangan by rememberSaveable(absensi?.id) {
        mutableStateOf(absensi?.keterangan.orEmpty())
    }

    val pilihanStatus = listOf(
        "hadir" to "Hadir",
        "terlambat" to "Terlambat",
        "izin" to "Izin",
        "sakit" to "Sakit"
    )

    // Kembali setelah koreksi berhasil disimpan
    LaunchedEffect(uiState.actionSuccess) {
        if (uiState.actionSuccess && absensi != null) {
            onSaved()
        }
    }

    val formValid =
        status in pilihanStatus.map { it.first } &&
                keterangan.length <= 255 &&
                (
                        status !in listOf("izin", "sakit") ||
                                keterangan.isNotBlank()
                        )

    AdminFormLayout(
        title = "Koreksi Absensi",
        isLoading = uiState.isLoading,
        onBack = onBack,
        onNavigate = onNavigate,
        selectedIndex = 2
    ) {

        if (absensi == null) {

            Text(
                text = "Data absensi tidak ditemukan.",
                color = ErrorRed
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Kembali")
            }

        } else {

            // Informasi absensi karyawan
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

                    Text("Tanggal Absensi")
                    Text(formatTanggalCuti(absensi.tanggal))

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "Jam Masuk",
                                color = TextSecondary
                            )
                            Text(
                                absensi.jamMasuk?.take(5) ?: "-"
                            )
                        }

                        Column {
                            Text(
                                "Jam Pulang",
                                color = TextSecondary
                            )
                            Text(
                                absensi.jamPulang?.take(5) ?: "-"
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Pilihan status absensi
            AdminDropdownField(
                label = "Status Absensi",
                placeholder = "Pilih status absensi",
                selected = status,
                options = pilihanStatus,
                onSelect = { status = it },
                enabled = !uiState.isLoading
            )

            // Keterangan koreksi
            AdminFormField(
                label = "Keterangan",
                value = keterangan,

                onValueChange = {
                    if (it.length <= 255) {
                        keterangan = it
                    }
                },

                placeholder = "Masukkan keterangan koreksi",
                singleLine = false,
                enabled = !uiState.isLoading
            )

            if (status == "izin" || status == "sakit") {
                Text(
                    text = "Keterangan wajib diisi untuk izin atau sakit.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.message != null &&
                !uiState.actionSuccess
            ) {
                Text(
                    text = uiState.message.orEmpty(),
                    color = ErrorRed
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = {
                    absensi.id?.let { id ->
                        onSave(
                            id,
                            status,
                            keterangan.trim().ifBlank { null }
                        )
                    }
                },

                enabled = formValid &&
                        absensi.id != null &&
                        !uiState.isLoading,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    if (uiState.isLoading) {
                        "Menyimpan..."
                    } else {
                        "Simpan Koreksi"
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
}