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
fun DashboardAdminScreen(
    nama: String,
    tanggal: String,
    totalKaryawan: Int?,
    totalAbsensi: Int?,
    totalCutiMenunggu: Int?,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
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

                TextButton(onClick = onLogout) {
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

            // Informasi Admin
            Text(
                text = "Halo, $nama",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            Text(
                text = "Admin",
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Ringkasan Hari Ini",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = tanggal,
                fontSize = 12.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Ringkasan data
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RingkasanAdmin(
                    jumlah = totalKaryawan,
                    label = "Karyawan",
                    modifier = Modifier.weight(1f)
                )

                RingkasanAdmin(
                    jumlah = totalAbsensi,
                    label = "Sudah absen",
                    modifier = Modifier.weight(1f)
                )

                RingkasanAdmin(
                    jumlah = totalCutiMenunggu,
                    label = "Cuti menunggu",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Menu Admin",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            val menus = listOf(
                Triple("Karyawan", "♙", "karyawan"),
                Triple("Jabatan", "▣", "jabatan"),
                Triple("Jenis Cuti", "▤", "jenis_cuti"),
                Triple("Absensi", "◷", "absensi_admin"),
                Triple("Persetujuan Cuti", "✓", "persetujuan_cuti"),
                Triple("Rekap Absensi", "▥", "rekap_absensi"),
                Triple("Laporan Tersimpan", "▱", "laporan_tersimpan")
            )

            // Menu dua kolom
            menus.chunked(2).forEach { rowMenus ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    rowMenus.forEach { menu ->

                        MenuAdmin(
                            judul = menu.first,
                            ikon = menu.second,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onNavigate(menu.third)
                            }
                        )
                    }

                    if (rowMenus.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // Navigasi bawah
        AdminBottomBar(
            selectedIndex = 0,
            onNavigate = { index ->
                when (index) {
                    1 -> onNavigate("karyawan")
                    2 -> onNavigate("absensi_admin")
                    3 -> onNavigate("rekap_absensi")
                }
            }
        )
    }
}

// Kartu ringkasan
@Composable
private fun RingkasanAdmin(
    jumlah: Int?,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(86.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = BackgroundWhite
        ),
        border = BorderStroke(1.dp, BorderBlue)
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            Text(
                text = jumlah?.toString() ?: "-",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )

            Text(
                text = label,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}

// Kartu menu Admin
@Composable
private fun MenuAdmin(
    judul: String,
    ikon: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(70.dp),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = BackgroundWhite
        ),
        border = BorderStroke(1.dp, BorderBlue)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        LightBlue,
                        RoundedCornerShape(9.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ikon,
                    fontSize = 21.sp,
                    color = PrimaryBlue
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = judul,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextDark
            )
        }
    }
}

// Navigasi bawah Admin
@Composable
fun AdminBottomBar(
    selectedIndex: Int,
    onNavigate: (Int) -> Unit
) {
    val menus = listOf("Beranda", "Data", "Absensi", "Laporan")
    val icons = listOf("⌂", "♙", "▤", "▱")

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
fun DashboardAdminPreview() {
    KaryawankuTheme {
        DashboardAdminScreen(
            nama = "Nadia Pratama",
            tanggal = "Jumat, 4 Desember 2026",
            totalKaryawan = 24,
            totalAbsensi = 17,
            totalCutiMenunggu = 4,
            onNavigate = {},
            onLogout = {}
        )
    }
}