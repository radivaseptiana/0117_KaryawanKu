package com.example.karyawanku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.karyawanku.data.model.AbsensiData
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.AbsensiUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
fun RiwayatAbsensiScreen(
    uiState: AbsensiUiState,
    onFilterChange: (Int, Int) -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit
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

    val namaBulan = listOf(
        "Januari", "Februari", "Maret",
        "April", "Mei", "Juni",
        "Juli", "Agustus", "September",
        "Oktober", "November", "Desember"
    )

    // Mengambil data ketika filter berubah
    LaunchedEffect(bulan, tahun) {
        onFilterChange(bulan, tahun)
    }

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
                IconButton(onClick = onBack) {
                    Text(
                        text = "‹",
                        fontSize = 30.sp
                    )
                }

                Text(
                    text = "Riwayat Absensi",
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
                .padding(20.dp)
        ) {

            // Filter bulan dan tahun
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                FilterPeriode(
                    label = "Bulan",
                    selected = bulan,
                    options = namaBulan.mapIndexed { index, nama ->
                        Pair(index + 1, nama)
                    },
                    onSelect = {
                        bulan = it
                    },
                    enabled = !uiState.isLoading,
                    modifier = Modifier.weight(1f)
                )

                FilterPeriode(
                    label = "Tahun",
                    selected = tahun,
                    options = (tahunSekarang downTo 2000)
                        .map {
                            Pair(it, it.toString())
                        },
                    onSelect = {
                        tahun = it
                    },
                    enabled = !uiState.isLoading,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "${namaBulan[bulan - 1]} $tahun",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {

                // Loading
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                // Jika terjadi kesalahan
                uiState.message != null -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.message.orEmpty(),
                            color = ErrorRed,
                            fontSize = 13.sp
                        )

                        TextButton(
                            onClick = {
                                onFilterChange(bulan, tahun)
                            }
                        ) {
                            Text("Muat Ulang")
                        }
                    }
                }

                // Jika riwayat kosong
                uiState.riwayat.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada riwayat absensi",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }

                // Daftar riwayat absensi
                else -> {
                    LazyColumn(
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.riwayat) { absensi ->
                            RiwayatAbsensiCard(absensi)
                        }
                    }
                }
            }
        }

        // Navigasi bawah
        KaryawanBottomBar(
            selectedIndex = 1,
            onNavigate = onNavigate
        )
    }
}

// Komponen dropdown bulan dan tahun
@Composable
fun FilterPeriode(
    label: String,
    selected: Int,
    options: List<Pair<Int, String>>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Column(modifier = modifier) {

        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box {
            OutlinedButton(
                onClick = {
                    expanded = true
                },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BorderBlue),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = BackgroundWhite,
                    contentColor = TextDark
                )
            ) {

                Text(
                    text = options.firstOrNull {
                        it.first == selected
                    }?.second.orEmpty(),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.weight(1f))

                Text("⌄")
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                }
            ) {
                options.forEach { option ->

                    DropdownMenuItem(
                        text = {
                            Text(option.second)
                        },
                        onClick = {
                            onSelect(option.first)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

// Kartu riwayat absensi
@Composable
private fun RiwayatAbsensiCard(
    absensi: AbsensiData
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderBlue),
        colors = CardDefaults.cardColors(
            containerColor = BackgroundWhite
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Text(
                text = formatTanggalRiwayat(absensi.tanggal),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (
                absensi.status == "izin" ||
                absensi.status == "sakit"
            ) {

                Text(
                    text = absensi.keterangan ?: "-",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

            } else {

                Text(
                    text = "Masuk " +
                            (absensi.jamMasuk?.take(5) ?: "-") +
                            "  •  Pulang " +
                            (absensi.jamPulang?.take(5) ?: "-"),
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            StatusAbsensi(absensi.status)
        }
    }
}

// Mengubah format tanggal
private fun formatTanggalRiwayat(
    tanggal: String
): String {

    return runCatching {

        val locale = Locale.forLanguageTag("id-ID")
        val zonaWaktu = TimeZone.getTimeZone("Asia/Jakarta")

        val input = SimpleDateFormat(
            "yyyy-MM-dd",
            locale
        ).apply {
            timeZone = zonaWaktu
        }

        val output = SimpleDateFormat(
            "EEEE, d MMMM",
            locale
        ).apply {
            timeZone = zonaWaktu
        }

        input.parse(tanggal)?.let {
            output.format(it)
        } ?: tanggal

    }.getOrDefault(tanggal)
}

@Preview(showBackground = true)
@Composable
fun RiwayatAbsensiPreview() {
    KaryawankuTheme {
        RiwayatAbsensiScreen(
            uiState = AbsensiUiState(),
            onFilterChange = { _, _ -> },
            onBack = {},
            onNavigate = {}
        )
    }
}