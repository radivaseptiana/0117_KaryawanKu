package com.example.karyawanku.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.karyawanku.ui.screens.*
import com.example.karyawanku.ui.viewmodel.AuthViewModel
import com.example.karyawanku.ui.viewmodel.AbsensiViewModel
import com.example.karyawanku.ui.viewmodel.CutiViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel = viewModel()
) {

    val uiState by authViewModel.uiState
        .collectAsStateWithLifecycle()

    // Memeriksa sesi pengguna
    LaunchedEffect(Unit) {
        if (!uiState.sessionChecked) {
            authViewModel.checkSession()
        }
    }

    if (!uiState.sessionChecked) {
        SplashScreen()
        return
    }

    val user = uiState.user

    val tanggalHariIni = SimpleDateFormat(
        "EEEE, d MMMM yyyy",
        Locale.forLanguageTag("id-ID")
    ).apply {
        timeZone = TimeZone.getTimeZone("Asia/Jakarta")
    }.format(Date())

    val halamanAwal = when (user?.role) {
        "admin" -> "dashboard_admin"
        "karyawan" -> "dashboard_karyawan"
        else -> "login"
    }

    key(user?.id, user?.role) {

        val navController = rememberNavController()

        val snackbarHostState = remember {
            SnackbarHostState()
        }

        val scope = rememberCoroutineScope()

        fun tampilkanPesan(
            pesan: String = "Fitur ini sedang disiapkan"
        ) {
            scope.launch {
                snackbarHostState.showSnackbar(pesan)
            }
        }

        // Navigasi bawah Karyawan
        fun pindahMenuKaryawan(index: Int) {

            val tujuan = when (index) {
                0 -> "dashboard_karyawan"
                1 -> "riwayat_absensi"
                2 -> "cuti_saya"
                else -> return
            }

            if (
                navController.currentDestination?.route == tujuan
            ) return

            if (
                navController.popBackStack(
                    tujuan,
                    false
                )
            ) return

            navController.navigate(tujuan) {
                popUpTo("dashboard_karyawan") {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }

        LaunchedEffect(uiState.message) {
            if (user != null && uiState.message != null) {
                snackbarHostState.showSnackbar(
                    uiState.message.orEmpty()
                )
            }
        }

        Scaffold(
            snackbarHost = {
                SnackbarHost(snackbarHostState)
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { paddingValues ->

            NavHost(
                navController = navController,
                startDestination = halamanAwal,
                modifier = Modifier.padding(paddingValues)
            ) {

                // ==========================
                // NAVIGASI ADMIN
                // ==========================

                if (user?.role == "admin") {

                    composable("dashboard_admin") {

                        DashboardAdminScreen(
                            nama = user.nama,
                            tanggal = tanggalHariIni,
                            totalKaryawan = null,
                            totalAbsensi = null,
                            totalCutiMenunggu = null,
                            onNavigate = {
                                tampilkanPesan()
                            },
                            onLogout = {
                                authViewModel.logout()
                            }
                        )
                    }

                    // ==========================
                    // NAVIGASI KARYAWAN
                    // ==========================

                } else if (user?.role == "karyawan") {

                    // Dashboard Karyawan
                    composable("dashboard_karyawan") {

                        val absensiViewModel: AbsensiViewModel =
                            viewModel()

                        val absensiState by absensiViewModel.uiState
                            .collectAsStateWithLifecycle()

                        LaunchedEffect(Unit) {
                            absensiViewModel.loadStatusHariIni()
                        }

                        val absensi = absensiState.statusHariIni

                        DashboardKaryawanScreen(
                            nama = user.nama,
                            jabatan = "Karyawan",
                            tanggal = tanggalHariIni,
                            status = absensi?.status
                                ?: "belum_dimuat",
                            jamMasuk = absensi?.jamMasuk,
                            jamPulang = absensi?.jamPulang,

                            onAbsenMasuk = {
                                absensiViewModel.absenMasuk()
                            },

                            onAbsenPulang = {
                                absensiViewModel.absenPulang()
                            },

                            onIzinSakit = {
                                absensiViewModel.clearMessage()
                                navController.navigate("izin_sakit")
                            },

                            onRiwayat = {
                                pindahMenuKaryawan(1)
                            },

                            onCuti = {
                                pindahMenuKaryawan(2)
                            },

                            onLogout = {
                                authViewModel.logout()
                            },

                            isLoading = uiState.isLoading ||
                                    absensiState.isLoading,

                            message = absensiState.message,

                            actionSuccess =
                                absensiState.actionSuccess,

                            onRetry = {
                                absensiViewModel.loadStatusHariIni()
                            }
                        )
                    }

                    // Halaman Izin atau Sakit
                    composable("izin_sakit") { entry ->

                        val dashboardEntry = remember(entry) {
                            navController.getBackStackEntry(
                                "dashboard_karyawan"
                            )
                        }

                        val absensiViewModel: AbsensiViewModel =
                            viewModel(
                                viewModelStoreOwner = dashboardEntry
                            )

                        val absensiState by absensiViewModel.uiState
                            .collectAsStateWithLifecycle()

                        IzinSakitScreen(
                            tanggal = tanggalHariIni,
                            uiState = absensiState,

                            onSubmit = { status, keterangan ->
                                absensiViewModel.absenIzin(
                                    status,
                                    keterangan
                                )
                            },

                            onBack = {
                                absensiViewModel.clearMessage()
                                navController.popBackStack()
                            },

                            onSaved = {
                                val pesan = absensiState.message
                                    ?: "Absensi berhasil disimpan"

                                absensiViewModel.clearMessage()
                                navController.popBackStack()
                                tampilkanPesan(pesan)
                            },

                            onNavigate = {
                                pindahMenuKaryawan(it)
                            }
                        )
                    }

                    // Riwayat Absensi
                    composable("riwayat_absensi") {

                        val absensiViewModel: AbsensiViewModel =
                            viewModel()

                        val absensiState by absensiViewModel.uiState
                            .collectAsStateWithLifecycle()

                        RiwayatAbsensiScreen(
                            uiState = absensiState,

                            onFilterChange = { bulan, tahun ->
                                absensiViewModel.loadRiwayatAbsensi(
                                    bulan,
                                    tahun
                                )
                            },

                            onBack = {
                                navController.popBackStack()
                            },

                            onNavigate = {
                                pindahMenuKaryawan(it)
                            }
                        )
                    }

                    // ==========================
                    // CUTI KARYAWAN
                    // ==========================

                    // Daftar Cuti Saya
                    composable("cuti_saya") {

                        val cutiViewModel: CutiViewModel =
                            viewModel()

                        val cutiState by cutiViewModel.uiState
                            .collectAsStateWithLifecycle()

                        CutiSayaScreen(
                            uiState = cutiState,

                            onFilterChange = { status, search ->
                                cutiViewModel.loadDaftarCuti(
                                    status = status,
                                    search = search
                                )
                            },

                            onDetail = { id ->
                                navController.navigate(
                                    "detail_cuti/$id"
                                )
                            },

                            onAjukanCuti = {
                                navController.navigate(
                                    "form_cuti/0"
                                )
                            },

                            onBack = {
                                navController.popBackStack()
                            },

                            onNavigate = {
                                pindahMenuKaryawan(it)
                            }
                        )
                    }

                    // Form Ajukan dan Ubah Cuti
                    composable(
                        route = "form_cuti/{id}",
                        arguments = listOf(
                            navArgument("id") {
                                type = NavType.IntType
                            }
                        )
                    ) { entry ->

                        val id = entry.arguments
                            ?.getInt("id")
                            ?.takeIf { it > 0 }

                        val cutiViewModel: CutiViewModel =
                            viewModel()

                        val cutiState by cutiViewModel.uiState
                            .collectAsStateWithLifecycle()

                        FormCutiScreen(
                            id = id,
                            uiState = cutiState,

                            onLoad = {
                                cutiViewModel.loadFormCuti(it)
                            },

                            onSave = {
                                    cutiId,
                                    jenisCutiId,
                                    tanggalMulai,
                                    tanggalSelesai,
                                    alasan ->

                                cutiViewModel.saveCuti(
                                    id = cutiId,
                                    jenisCutiId = jenisCutiId,
                                    tanggalMulai = tanggalMulai,
                                    tanggalSelesai = tanggalSelesai,
                                    alasan = alasan
                                )
                            },

                            onBack = {
                                navController.popBackStack()
                            },

                            onSaved = {

                                val pesan = cutiState.message
                                    ?: "Pengajuan berhasil disimpan"

                                cutiViewModel.clearMessage()

                                pindahMenuKaryawan(2)

                                tampilkanPesan(pesan)
                            },

                            onNavigate = {
                                pindahMenuKaryawan(it)
                            }
                        )
                    }

                    // Detail Pengajuan Cuti
                    composable(
                        route = "detail_cuti/{id}",
                        arguments = listOf(
                            navArgument("id") {
                                type = NavType.IntType
                            }
                        )
                    ) { entry ->

                        val id = entry.arguments
                            ?.getInt("id") ?: 0

                        val cutiViewModel: CutiViewModel =
                            viewModel()

                        val cutiState by cutiViewModel.uiState
                            .collectAsStateWithLifecycle()

                        DetailCutiScreen(
                            id = id,
                            uiState = cutiState,

                            onLoad = {
                                cutiViewModel.loadDetailCuti(it)
                            },

                            onEdit = { cutiId ->
                                navController.navigate(
                                    "form_cuti/$cutiId"
                                )
                            },

                            onCancel = { cutiId ->
                                cutiViewModel.deleteCuti(cutiId)
                            },

                            onCancelled = {

                                val pesan = cutiState.message
                                    ?: "Pengajuan berhasil dibatalkan"

                                cutiViewModel.clearMessage()

                                pindahMenuKaryawan(2)

                                tampilkanPesan(pesan)
                            },

                            onBack = {
                                navController.popBackStack()
                            },

                            onNavigate = {
                                pindahMenuKaryawan(it)
                            }
                        )
                    }

                    // ==========================
                    // NAVIGASI AUTENTIKASI
                    // ==========================

                } else {

                    // Login
                    composable("login") {

                        val loginState = if (
                            uiState.logoutSuccess &&
                            uiState.message == "Logout berhasil"
                        ) {
                            uiState.copy(message = null)
                        } else {
                            uiState
                        }

                        LoginScreen(
                            uiState = loginState,

                            onLogin = { email, password ->
                                authViewModel.login(
                                    email,
                                    password
                                )
                            },

                            onRegisterClick = {
                                authViewModel.clearMessage()
                                navController.navigate("register")
                            }
                        )
                    }

                    // Registrasi
                    composable("register") {

                        RegisterScreen(
                            uiState = uiState,

                            onRegister = {
                                    nik,
                                    email,
                                    password,
                                    confirmPassword ->

                                authViewModel.register(
                                    nik,
                                    email,
                                    password,
                                    confirmPassword
                                )
                            },

                            onBackToLogin = {
                                authViewModel.clearMessage()
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}