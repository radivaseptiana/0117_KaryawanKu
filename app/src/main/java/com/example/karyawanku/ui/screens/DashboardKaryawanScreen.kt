package com.example.karyawanku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.karyawanku.ui.theme.*

@Composable
fun DashboardKaryawanScreen(
    nama: String,
    jabatan: String,
    tanggal: String,
    status: String,
    jamMasuk: String?,
    jamPulang: String?,
    onAbsenMasuk: () -> Unit,
    onAbsenPulang: () -> Unit,
    onIzinSakit: () -> Unit,
    onRiwayat: () -> Unit,
    onCuti: () -> Unit,
    onLogout: () -> Unit,
    isLoading: Boolean = false,
    message: String? = null,
    actionSuccess: Boolean = false,
    onRetry: () -> Unit = {}
) {

    val bisaAbsenMasuk = status == "belum_absen"

    val bisaAbsenPulang =
        status in listOf("hadir", "terlambat") &&
                jamMasuk != null &&
                jamPulang == null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBlue)
            .safeDrawingPadding()
    ) {

        // Header
        Surface(color = BackgroundWhite) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "KaryawanKu",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                TextButton(
                    onClick = onLogout,
                    enabled = !isLoading
                ) {
                    Text("Keluar")
                }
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

            // Informasi karyawan
            Text(
                text = "Halo, $nama",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            Text(
                text = jabatan,
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "Absensi Hari Ini",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = tanggal,
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Kartu absensi
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = BackgroundWhite
                ),
                border = BorderStroke(1.dp, BorderBlue)
            ) {

                Box(
                    modifier = Modifier.padding(14.dp)
                ) {
                    StatusAbsensi(status)
                }

                HorizontalDivider(color = BorderBlue)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Jam Masuk",
                            fontSize = 12.sp
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = jamMasuk?.take(5) ?: "-",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    VerticalDivider(color = BorderBlue)

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Jam Pulang",
                            fontSize = 12.sp
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = jamPulang?.take(5) ?: "-",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Tombol absen masuk
            Button(
                onClick = onAbsenMasuk,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = bisaAbsenMasuk && !isLoading,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Absen Masuk")
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tombol absen pulang
            Button(
                onClick = onAbsenPulang,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = bisaAbsenPulang && !isLoading,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Absen Pulang")
            }

            // Izin dan sakit
            if (bisaAbsenMasuk) {
                TextButton(
                    onClick = onIzinSakit,
                    enabled = !isLoading,
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    )
                ) {
                    Text("Izin atau Sakit")
                }
            }

            // Pesan hasil absensi
            if (message != null) {

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (actionSuccess)
                            SuccessBackground
                        else
                            ErrorBackground
                    )
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(14.dp),
                        color = if (actionSuccess)
                            SuccessGreen
                        else
                            ErrorRed,
                        fontSize = 13.sp
                    )
                }
            }

            // Tombol muat ulang jika data belum tersedia
            if (status == "belum_dimuat" && !isLoading) {
                TextButton(
                    onClick = onRetry,
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    )
                ) {
                    Text("Muat Ulang")
                }
            }

            // Indikator loading
            if (isLoading) {

                Spacer(modifier = Modifier.height(16.dp))

                CircularProgressIndicator(
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }
        }

        // Navigasi bawah
        KaryawanBottomBar(
            selectedIndex = 0,
            onNavigate = { index ->
                when (index) {
                    1 -> onRiwayat()
                    2 -> onCuti()
                }
            }
        )
    }
}

// Komponen status absensi
@Composable
fun StatusAbsensi(status: String) {

    val (label, background, textColor) = when (status) {

        "hadir" -> Triple(
            "Hadir", SuccessBackground, SuccessGreen
        )

        "terlambat" -> Triple(
            "Terlambat", PendingBackground, PendingOrange
        )

        "izin" -> Triple(
            "Izin", LightBlue, InfoBlue
        )

        "sakit" -> Triple(
            "Sakit", ErrorBackground, ErrorRed
        )

        "belum_absen" -> Triple(
            "Belum Absen", PendingBackground, PendingOrange
        )

        else -> Triple(
            "Belum dimuat", LightBlue, TextSecondary
        )
    }

    Box(
        modifier = Modifier
            .background(
                background,
                RoundedCornerShape(20.dp)
            )
            .padding(
                horizontal = 12.dp,
                vertical = 6.dp
            )
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// Navigasi bawah Karyawan
@Composable
fun KaryawanBottomBar(
    selectedIndex: Int,
    onNavigate: (Int) -> Unit
) {
    val menus = listOf(
        "Beranda",
        "Riwayat",
        "Cuti Saya"
    )

    val icons = listOf("⌂", "◷", "▣")

    NavigationBar(
        containerColor = BackgroundWhite,
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        menus.forEachIndexed { index, menu ->

            NavigationBarItem(
                selected = selectedIndex == index,
                onClick = { onNavigate(index) },
                icon = {
                    Text(
                        text = icons[index],
                        fontSize = 24.sp
                    )
                },
                label = {
                    Text(
                        text = menu,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryBlue,
                    selectedTextColor = PrimaryBlue,
                    indicatorColor = LightBlue,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardKaryawanPreview() {
    KaryawankuTheme {
        DashboardKaryawanScreen(
            nama = "Alya Putri",
            jabatan = "Staf Administrasi",
            tanggal = "Jumat, 4 Desember 2026",
            status = "belum_absen",
            jamMasuk = null,
            jamPulang = null,
            onAbsenMasuk = {},
            onAbsenPulang = {},
            onIzinSakit = {},
            onRiwayat = {},
            onCuti = {},
            onLogout = {}
        )
    }
}