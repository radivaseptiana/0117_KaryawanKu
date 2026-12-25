package com.example.karyawanku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.karyawanku.data.model.RekapDetailData
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.RekapUiState
import java.text.DateFormatSymbols
import java.util.Locale

@Composable
fun DetailRekapAbsensiScreen(
    karyawanId: Int,
    bulan: Int,
    tahun: Int,
    uiState: RekapUiState,
    onLoad: (Int, Int, Int) -> Unit,
    onExport: (Int, Int, RekapDetailData) -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit,
    isExporting: Boolean = false
) {

    val detail = uiState.detailRekap?.takeIf {
        it.karyawan.id == karyawanId
    }

    val namaBulan = DateFormatSymbols(
        Locale.forLanguageTag("id-ID")
    ).months.getOrElse(bulan - 1) { "-" }

    // Memuat detail rekap berdasarkan periode
    LaunchedEffect(karyawanId, bulan, tahun) {
        onLoad(karyawanId, bulan, tahun)
    }

    AdminFormLayout(
        title = "Detail Rekap Absensi",
        isLoading = uiState.isLoading,
        onBack = onBack,
        onNavigate = onNavigate,
        selectedIndex = 3
    ) {

        if (uiState.isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (uiState.message != null) {

            Text(
                text = uiState.message.orEmpty(),
                color = ErrorRed
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    onLoad(karyawanId, bulan, tahun)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Muat Ulang")
            }
        }

        if (detail != null) {

            // Identitas dan ringkasan karyawan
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
                        text = detail.karyawan.nama,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextDark
                    )

                    Text(
                        text = "NIK: ${detail.karyawan.nik}",
                        color = TextSecondary
                    )

                    Text(
                        text = "Periode: $namaBulan $tahun",
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        RingkasanAngka(
                            label = "Hadir",
                            jumlah = detail.ringkasan.hadir,
                            warna = SuccessGreen,
                            modifier = Modifier.weight(1f)
                        )

                        RingkasanAngka(
                            label = "Terlambat",
                            jumlah = detail.ringkasan.terlambat,
                            warna = PendingOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        RingkasanAngka(
                            label = "Izin",
                            jumlah = detail.ringkasan.izin,
                            warna = PrimaryBlue,
                            modifier = Modifier.weight(1f)
                        )

                        RingkasanAngka(
                            label = "Sakit",
                            jumlah = detail.ringkasan.sakit,
                            warna = ErrorRed,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Total Absensi: " +
                                "${detail.ringkasan.totalAbsensi} hari",

                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Ekspor laporan seorang karyawan
            Button(
                onClick = {
                    onExport(bulan, tahun, detail)
                },

                enabled = !uiState.isLoading &&
                        !isExporting &&
                        uiState.message == null &&
                        uiState.bulan == bulan &&
                        uiState.tahun == tahun,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    if (isExporting) {
                        "Membuat PDF..."
                    } else {
                        "Ekspor PDF"
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Riwayat Absensi",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (detail.riwayat.isEmpty()) {

                Text(
                    text = "Tidak ada riwayat absensi.",
                    color = TextSecondary
                )
            }

            // Daftar riwayat absensi
            detail.riwayat.forEach { absensi ->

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
                            text = formatTanggalCuti(absensi.tanggal),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextDark
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        StatusAbsensi(absensi.status)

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

                        if (!absensi.keterangan.isNullOrBlank()) {

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Keterangan: ${absensi.keterangan}",
                                color = TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}