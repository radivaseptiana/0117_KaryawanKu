package com.example.karyawanku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.karyawanku.data.model.RekapData
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.RekapUiState
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

@Composable
fun RekapAbsensiScreen(
    uiState: RekapUiState,
    onFilterChange: (Int, Int, String?) -> Unit,
    onDetail: (Int, Int, Int) -> Unit,
    onExport: (Int, Int, List<RekapData>) -> Unit,
    onLaporanTersimpan: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit,
    isExporting: Boolean = false
) {

    val kalender = remember {
        Calendar.getInstance(
            TimeZone.getTimeZone("Asia/Jakarta")
        )
    }

    val tahunSekarang = kalender.get(Calendar.YEAR)

    var bulan by rememberSaveable {
        mutableIntStateOf(
            kalender.get(Calendar.MONTH) + 1
        )
    }

    var tahun by rememberSaveable {
        mutableIntStateOf(tahunSekarang)
    }

    var search by rememberSaveable {
        mutableStateOf("")
    }

    val daftarBulan = listOf(
        "Januari", "Februari", "Maret", "April",
        "Mei", "Juni", "Juli", "Agustus",
        "September", "Oktober", "November", "Desember"
    ).mapIndexed { index, nama ->
        (index + 1) to nama
    }

    val daftarTahun =
        ((tahunSekarang - 5)..tahunSekarang)
            .reversed()
            .map {
                it to it.toString()
            }

    // Memuat rekap berdasarkan filter
    LaunchedEffect(bulan, tahun, search) {
        delay(350)

        onFilterChange(
            bulan,
            tahun,
            search.trim().ifBlank { null }
        )
    }

    val dataSiap =
        !uiState.isLoading &&
                !isExporting &&
                uiState.message == null &&
                uiState.bulan == bulan &&
                uiState.tahun == tahun

    AdminFormLayout(
        title = "Rekap Absensi",
        isLoading = uiState.isLoading,
        onBack = onBack,
        onNavigate = onNavigate,
        selectedIndex = 3
    ) {

        // Filter periode laporan
        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            FilterPeriode(
                label = "Bulan",
                selected = bulan,
                options = daftarBulan,
                onSelect = { bulan = it },
                modifier = Modifier.weight(1f),
                enabled = !isExporting
            )

            FilterPeriode(
                label = "Tahun",
                selected = tahun,
                options = daftarTahun,
                onSelect = { tahun = it },
                modifier = Modifier.weight(1f),
                enabled = !isExporting
            )
        }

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
            enabled = !isExporting,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tombol ekspor PDF
        Button(
            onClick = {
                onExport(
                    bulan,
                    tahun,
                    uiState.daftarRekap
                )
            },

            enabled = dataSiap &&
                    uiState.daftarRekap.isNotEmpty(),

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

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onLaporanTersimpan,

            enabled = !isExporting,

            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Laporan Tersimpan")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (uiState.message != null) {

            Text(
                text = uiState.message.orEmpty(),
                color = ErrorRed
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (uiState.isLoading) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )

        } else if (uiState.daftarRekap.isEmpty()) {

            Text(
                text = "Tidak ada data rekap absensi.",
                color = TextSecondary
            )
        }

        // Daftar rekap karyawan
        uiState.daftarRekap.forEach { rekap ->

            CardRekapAbsensi(
                rekap = rekap,
                enabled = dataSiap,

                onDetail = {
                    onDetail(
                        rekap.karyawanId,
                        bulan,
                        tahun
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

// Kartu ringkasan absensi karyawan
@Composable
private fun CardRekapAbsensi(
    rekap: RekapData,
    enabled: Boolean,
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
                text = rekap.nama,
                style = MaterialTheme.typography.titleMedium,
                color = TextDark
            )

            Text(
                text = "NIK: ${rekap.nik}",
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                RingkasanAngka(
                    label = "Hadir",
                    jumlah = rekap.hadir,
                    warna = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )

                RingkasanAngka(
                    label = "Terlambat",
                    jumlah = rekap.terlambat,
                    warna = PendingOrange,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                RingkasanAngka(
                    label = "Izin",
                    jumlah = rekap.izin,
                    warna = PrimaryBlue,
                    modifier = Modifier.weight(1f)
                )

                RingkasanAngka(
                    label = "Sakit",
                    jumlah = rekap.sakit,
                    warna = ErrorRed,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider()

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Total Absensi: ${rekap.totalAbsensi} hari",
                style = MaterialTheme.typography.titleSmall
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onDetail,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Lihat Detail")
            }
        }
    }
}

// Komponen jumlah absensi
@Composable
fun RingkasanAngka(
    label: String,
    jumlah: Int,
    warna: Color,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,

        colors = CardDefaults.cardColors(
            containerColor = LightBlue
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Text(
                text = label,
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = jumlah.toString(),
                color = warna,
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}