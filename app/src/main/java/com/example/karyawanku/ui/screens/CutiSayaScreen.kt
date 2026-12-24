package com.example.karyawanku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun CutiSayaScreen(
    uiState: CutiUiState,
    onFilterChange: (String, String?) -> Unit,
    onDetail: (Int) -> Unit,
    onAjukanCuti: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    var search by rememberSaveable {
        mutableStateOf("")
    }

    var status by rememberSaveable {
        mutableStateOf("semua")
    }

    val filters = listOf(
        "semua" to "Semua",
        "menunggu" to "Menunggu",
        "disetujui" to "Disetujui",
        "ditolak" to "Ditolak"
    )

    // Mengambil data ketika pencarian atau filter berubah
    LaunchedEffect(status, search) {
        delay(350)

        onFilterChange(
            status,
            search.trim().takeIf {
                it.isNotEmpty()
            }
        )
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
                    text = "Cuti Saya",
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

            // Pencarian cuti
            OutlinedTextField(
                value = search,
                onValueChange = {
                    search = it
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Cari jenis cuti atau alasan",
                        fontSize = 13.sp
                    )
                },
                singleLine = true,
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BackgroundWhite,
                    unfocusedContainerColor = BackgroundWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = BorderBlue
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Filter status cuti
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement =
                    Arrangement.spacedBy(6.dp)
            ) {

                filters.forEach { filter ->

                    FilterChip(
                        selected = status == filter.first,
                        onClick = {
                            status = filter.first
                        },
                        enabled = !uiState.isLoading,
                        label = {
                            Text(
                                text = filter.second,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = BackgroundWhite,
                            selectedContainerColor = LightBlue,
                            selectedLabelColor = PrimaryBlue
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Daftar cuti
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {

                when {

                    uiState.isLoading -> {

                        CircularProgressIndicator(
                            modifier = Modifier.align(
                                Alignment.Center
                            )
                        )
                    }

                    uiState.message != null &&
                            !uiState.actionSuccess -> {

                        Column(
                            modifier = Modifier.align(
                                Alignment.Center
                            ),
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
                                    onFilterChange(
                                        status,
                                        search.trim().takeIf {
                                            it.isNotEmpty()
                                        }
                                    )
                                }
                            ) {
                                Text("Muat Ulang")
                            }
                        }
                    }

                    uiState.daftarCuti.isEmpty() -> {

                        Text(
                            text = "Belum ada pengajuan cuti",
                            modifier = Modifier.align(
                                Alignment.Center
                            ),
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }

                    else -> {

                        LazyColumn(
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            items(uiState.daftarCuti) { cuti ->

                                CutiSayaCard(
                                    cuti = cuti,
                                    onDetail = {
                                        onDetail(cuti.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tombol ajukan cuti
            Button(
                onClick = onAjukanCuti,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("+ Ajukan Cuti")
            }
        }

        // Navigasi bawah
        KaryawanBottomBar(
            selectedIndex = 2,
            onNavigate = onNavigate
        )
    }
}

// Kartu pengajuan cuti
@Composable
private fun CutiSayaCard(
    cuti: CutiData,
    onDetail: () -> Unit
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
                text = cuti.namaJenis ?: "Pengajuan Cuti",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${formatTanggalCuti(cuti.tanggalMulai)}" +
                        " - ${formatTanggalCuti(cuti.tanggalSelesai)}" +
                        " | ${cuti.jumlahHari} hari",
                fontSize = 12.sp,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                StatusCuti(cuti.status)

                TextButton(onClick = onDetail) {
                    Text("Lihat")
                }
            }
        }
    }
}

// Komponen status cuti
@Composable
fun StatusCuti(status: String) {

    val (label, background, textColor) = when (status) {

        "menunggu" -> Triple(
            "Menunggu",
            PendingBackground,
            PendingOrange
        )

        "disetujui" -> Triple(
            "Disetujui",
            SuccessBackground,
            SuccessGreen
        )

        "ditolak" -> Triple(
            "Ditolak",
            ErrorBackground,
            ErrorRed
        )

        else -> Triple(
            status,
            LightBlue,
            TextSecondary
        )
    }

    Box(
        modifier = Modifier
            .background(
                background,
                RoundedCornerShape(20.dp)
            )
            .padding(
                horizontal = 10.dp,
                vertical = 5.dp
            )
    ) {

        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// Mengubah format tanggal cuti
fun formatTanggalCuti(tanggal: String): String {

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
            "d MMM yyyy",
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
fun CutiSayaScreenPreview() {
    KaryawankuTheme {
        CutiSayaScreen(
            uiState = CutiUiState(),
            onFilterChange = { _, _ -> },
            onDetail = {},
            onAjukanCuti = {},
            onBack = {},
            onNavigate = {}
        )
    }
}