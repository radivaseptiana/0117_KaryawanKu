package com.example.karyawanku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.karyawanku.data.model.CutiData
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.CutiUiState

@Composable
fun DetailCutiScreen(
    id: Int,
    uiState: CutiUiState,
    onLoad: (Int) -> Unit,
    onEdit: (Int) -> Unit,
    onCancel: (Int) -> Unit,
    onCancelled: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    var showDialog by rememberSaveable {
        mutableStateOf(false)
    }

    // Mengambil detail pengajuan
    LaunchedEffect(id) {
        onLoad(id)
    }

    // Kembali jika pembatalan berhasil
    LaunchedEffect(uiState.actionSuccess) {
        if (uiState.actionSuccess) {
            onCancelled()
        }
    }

    val cuti = uiState.detailCuti

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBlue)
            .safeDrawingPadding()
    ) {

        // Header
        Surface(color = BackgroundWhite) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = onBack,
                    enabled = !uiState.isLoading
                ) {
                    Text(
                        text = "‹",
                        fontSize = 30.sp
                    )
                }

                Text(
                    text = "Detail Pengajuan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        HorizontalDivider(color = BorderBlue)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            // Indikator loading
            if (uiState.isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier
                        .size(28.dp)
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Detail pengajuan
            if (cuti != null) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderBlue),
                    colors = CardDefaults.cardColors(
                        containerColor = BackgroundWhite
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {

                        Text(
                            text = cuti.namaJenis
                                ?: "Pengajuan Cuti",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        StatusCuti(cuti.status)

                        Spacer(
                            modifier = Modifier.height(20.dp)
                        )

                        // Periode cuti
                        DetailCutiItem(
                            label = "Periode",
                            value = "${formatTanggalCuti(cuti.tanggalMulai)}" +
                                    " - ${formatTanggalCuti(cuti.tanggalSelesai)}"
                        )

                        // Jumlah hari
                        DetailCutiItem(
                            label = "Jumlah hari",
                            value = "${cuti.jumlahHari} hari"
                        )

                        // Alasan cuti
                        DetailCutiItem(
                            label = "Alasan",
                            value = cuti.alasan
                        )

                        // Catatan dari Admin
                        if (!cuti.catatanAdmin.isNullOrBlank()) {

                            DetailCutiItem(
                                label = "Catatan Admin",
                                value = cuti.catatanAdmin.orEmpty()
                            )
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                // Hanya bisa diubah atau dibatalkan
                // jika status masih menunggu
                if (cuti.status == "menunggu") {

                    Button(
                        onClick = {
                            onEdit(cuti.id)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Ubah Pengajuan")
                    }

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    OutlinedButton(
                        onClick = {
                            showDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            ErrorRed
                        ),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = BackgroundWhite,
                                contentColor = ErrorRed
                            )
                    ) {
                        Text("Batalkan Pengajuan")
                    }
                }
            }

            // Pesan kesalahan
            if (
                uiState.message != null &&
                !uiState.actionSuccess
            ) {

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = uiState.message.orEmpty(),
                    color = ErrorRed,
                    fontSize = 13.sp
                )

                if (cuti == null) {

                    TextButton(
                        onClick = {
                            onLoad(id)
                        }
                    ) {
                        Text("Muat Ulang")
                    }
                }
            }
        }

        // Navigasi bawah
        KaryawanBottomBar(
            selectedIndex = 2,
            onNavigate = { index ->
                if (!uiState.isLoading) {
                    onNavigate(index)
                }
            }
        )
    }

    // Dialog konfirmasi pembatalan
    if (showDialog && cuti != null) {

        AlertDialog(
            onDismissRequest = {
                showDialog = false
            },
            containerColor = BackgroundWhite,

            title = {
                Text(
                    text = "Batalkan pengajuan?",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Text(
                    text = "Pengajuan cuti " +
                            "${formatTanggalCuti(cuti.tanggalMulai)}" +
                            " - ${formatTanggalCuti(cuti.tanggalSelesai)}" +
                            " akan dihapus dari Cuti Saya.",
                    color = TextSecondary
                )
            },

            confirmButton = {

                Button(
                    onClick = {
                        showDialog = false
                        onCancel(cuti.id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorRed,
                        contentColor = BackgroundWhite
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Ya, batalkan")
                }
            },

            dismissButton = {

                OutlinedButton(
                    onClick = {
                        showDialog = false
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Kembali")
                }
            }
        )
    }
}

// Komponen informasi detail cuti
@Composable
fun DetailCutiItem(
    label: String,
    value: String
) {

    Text(
        text = label,
        fontSize = 12.sp,
        color = TextSecondary
    )

    Spacer(modifier = Modifier.height(4.dp))

    Text(
        text = value,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = TextDark
    )

    Spacer(modifier = Modifier.height(16.dp))
}

@Preview(showBackground = true)
@Composable
fun DetailCutiScreenPreview() {

    KaryawankuTheme {

        DetailCutiScreen(
            id = 1,
            uiState = CutiUiState(
                detailCuti = CutiData(
                    id = 1,
                    karyawanId = 1,
                    jenisCutiId = 1,
                    tanggalMulai = "2026-12-07",
                    tanggalSelesai = "2026-12-08",
                    jumlahHari = 2,
                    alasan = "Keperluan keluarga di luar kota.",
                    status = "menunggu",
                    namaJenis = "Cuti Tahunan"
                )
            ),
            onLoad = {},
            onEdit = {},
            onCancel = {},
            onCancelled = {},
            onBack = {},
            onNavigate = {}
        )
    }
}