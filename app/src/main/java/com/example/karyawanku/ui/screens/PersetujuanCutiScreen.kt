package com.example.karyawanku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.karyawanku.data.model.CutiData
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.CutiUiState
import kotlinx.coroutines.delay

@Composable
fun PersetujuanCutiScreen(
    uiState: CutiUiState,
    onFilterChange: (String?, String?) -> Unit,
    onDetail: (Int) -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    var status by rememberSaveable {
        mutableStateOf("menunggu")
    }

    var search by rememberSaveable {
        mutableStateOf("")
    }

    val pilihanStatus = listOf(
        "semua" to "Semua",
        "menunggu" to "Menunggu",
        "disetujui" to "Disetujui",
        "ditolak" to "Ditolak"
    )

    // Memuat pengajuan berdasarkan filter
    LaunchedEffect(status, search) {
        delay(350)

        onFilterChange(
            status.takeUnless { it == "semua" },
            search.trim().ifBlank { null }
        )
    }

    AdminFormLayout(
        title = "Persetujuan Cuti",
        isLoading = uiState.isLoading,
        onBack = onBack,
        onNavigate = onNavigate,
        selectedIndex = 0
    ) {

        // Pencarian nama karyawan
        OutlinedTextField(
            value = search,
            onValueChange = {
                if (it.length <= 100) {
                    search = it
                }
            },
            placeholder = {
                Text("Cari nama karyawan")
            },
            singleLine = true,
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filter status pengajuan cuti
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {
            pilihanStatus.forEach { (value, label) ->

                FilterChip(
                    selected = status == value,
                    onClick = {
                        status = value
                    },
                    enabled = !uiState.isLoading,
                    label = {
                        Text(label)
                    }
                )
            }
        }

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

        } else if (uiState.daftarCuti.isEmpty()) {

            Text(
                text = "Tidak ada pengajuan cuti.",
                color = TextSecondary
            )
        }

        // Menampilkan daftar pengajuan cuti
        uiState.daftarCuti.forEach { cuti ->

            CardPersetujuanCuti(
                cuti = cuti,
                onDetail = {
                    onDetail(cuti.id)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CardPersetujuanCuti(
    cuti: CutiData,
    onDetail: () -> Unit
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
                text = cuti.nama ?: "Karyawan",
                style = MaterialTheme.typography.titleMedium,
                color = TextDark
            )

            Text(
                text = "NIK: ${cuti.nik ?: "-"}",
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = cuti.namaJenis ?: "Jenis Cuti",
                color = TextDark
            )

            Text(
                text = "${formatTanggalCuti(cuti.tanggalMulai)} - " +
                        formatTanggalCuti(cuti.tanggalSelesai),
                color = TextSecondary
            )

            Text(
                text = "${cuti.jumlahHari} hari",
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            StatusCuti(cuti.status)

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onDetail,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Lihat Detail")
            }
        }
    }
}