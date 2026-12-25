package com.example.karyawanku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.CutiUiState

@Composable
fun DetailPersetujuanCutiScreen(
    id: Int,
    uiState: CutiUiState,
    onLoad: (Int) -> Unit,
    onStatusChange: (Int, String, String?) -> Unit,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    var konfirmasi by rememberSaveable(id) {
        mutableStateOf<String?>(null)
    }

    var catatanAdmin by rememberSaveable(id) {
        mutableStateOf("")
    }

    val cuti = uiState.detailCuti?.takeIf {
        it.id == id
    }

    // Memuat detail pengajuan cuti
    LaunchedEffect(id) {
        onLoad(id)
    }

    // Kembali setelah pengajuan berhasil diproses
    LaunchedEffect(uiState.actionSuccess) {
        if (uiState.actionSuccess) {
            onSaved()
        }
    }

    AdminFormLayout(
        title = "Detail Pengajuan Cuti",
        isLoading = uiState.isLoading,
        onBack = onBack,
        onNavigate = onNavigate,
        selectedIndex = 0
    ) {

        if (uiState.message != null &&
            !uiState.actionSuccess
        ) {
            Text(
                text = uiState.message.orEmpty(),
                color = ErrorRed
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (cuti != null) {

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

                    DetailCutiItem(
                        "Nama Karyawan",
                        cuti.nama ?: "-"
                    )

                    DetailCutiItem(
                        "NIK",
                        cuti.nik ?: "-"
                    )

                    DetailCutiItem(
                        "Jenis Cuti",
                        cuti.namaJenis ?: "-"
                    )

                    DetailCutiItem(
                        "Tanggal Mulai",
                        formatTanggalCuti(cuti.tanggalMulai)
                    )

                    DetailCutiItem(
                        "Tanggal Selesai",
                        formatTanggalCuti(cuti.tanggalSelesai)
                    )

                    DetailCutiItem(
                        "Jumlah Hari",
                        "${cuti.jumlahHari} hari"
                    )

                    DetailCutiItem(
                        "Alasan Pengajuan",
                        cuti.alasan
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Status Pengajuan",
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    StatusCuti(cuti.status)

                    if (!cuti.catatanAdmin.isNullOrBlank()) {

                        Spacer(modifier = Modifier.height(16.dp))

                        DetailCutiItem(
                            "Catatan Admin",
                            cuti.catatanAdmin.orEmpty()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Tombol hanya muncul jika status masih menunggu
            if (cuti.status == "menunggu") {

                Button(
                    onClick = {
                        konfirmasi = "disetujui"
                    },

                    enabled = !uiState.isLoading,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = SuccessGreen
                    ),

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Setujui Cuti")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        catatanAdmin = ""
                        konfirmasi = "ditolak"
                    },

                    enabled = !uiState.isLoading,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorRed
                    ),

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Tolak Cuti")
                }

            } else {

                Text(
                    text = "Pengajuan cuti sudah diproses.",
                    color = TextSecondary
                )
            }

        } else if (!uiState.isLoading) {

            Text("Data pengajuan cuti tidak ditemukan.")

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    onLoad(id)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Muat Ulang Data")
            }
        }
    }

    // Konfirmasi setujui atau tolak cuti
    konfirmasi?.let { keputusan ->

        val isTolak = keputusan == "ditolak"

        AlertDialog(
            onDismissRequest = {
                konfirmasi = null
            },

            title = {
                Text(
                    if (isTolak) {
                        "Tolak Pengajuan Cuti?"
                    } else {
                        "Setujui Pengajuan Cuti?"
                    }
                )
            },

            text = {
                Column {

                    if (isTolak) {

                        Text("Masukkan alasan penolakan cuti.")

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = catatanAdmin,

                            onValueChange = {
                                if (it.length <= 255) {
                                    catatanAdmin = it
                                }
                            },

                            label = {
                                Text("Alasan penolakan")
                            },

                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )

                    } else {

                        Text(
                            "Apakah Anda yakin ingin " +
                                    "menyetujui pengajuan cuti ini?"
                        )
                    }
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {

                        onStatusChange(
                            id,
                            keputusan,
                            if (isTolak) {
                                catatanAdmin.trim()
                            } else {
                                null
                            }
                        )

                        konfirmasi = null
                    },

                    enabled = !uiState.isLoading &&
                            (!isTolak || catatanAdmin.isNotBlank())
                ) {
                    Text(
                        text = if (isTolak) "Tolak" else "Setujui",
                        color = if (isTolak) {
                            ErrorRed
                        } else {
                            SuccessGreen
                        }
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        konfirmasi = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}