package com.example.karyawanku.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.karyawanku.ui.screens.*
import com.example.karyawanku.ui.viewmodel.AuthViewModel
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

    // Memeriksa sesi ketika aplikasi dibuka
    LaunchedEffect(Unit) {
        if (!uiState.sessionChecked) {
            authViewModel.checkSession()
        }
    }

    // Menampilkan Splash Screen selama pemeriksaan sesi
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

    // Menentukan halaman berdasarkan role pengguna
    val halamanAwal = when (user?.role) {
        "admin" -> "dashboard_admin"
        "karyawan" -> "dashboard_karyawan"
        else -> "login"
    }

    // Mengatur ulang navigasi saat pengguna login atau logout
    key(user?.id, user?.role) {

        val navController = rememberNavController()

        val snackbarHostState = remember {
            SnackbarHostState()
        }

        val scope = rememberCoroutineScope()

        fun tampilkanPesan() {
            scope.launch {
                snackbarHostState.showSnackbar(
                    "Fitur ini sedang disiapkan"
                )
            }
        }

        // Menampilkan pesan dari API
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

                // Navigasi khusus Admin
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

                    // Navigasi khusus Karyawan
                } else if (user?.role == "karyawan") {

                    composable("dashboard_karyawan") {

                        DashboardKaryawanScreen(
                            nama = user.nama,
                            jabatan = "Karyawan",
                            tanggal = tanggalHariIni,
                            status = "belum_dimuat",
                            jamMasuk = null,
                            jamPulang = null,
                            onAbsenMasuk = {
                                tampilkanPesan()
                            },
                            onAbsenPulang = {
                                tampilkanPesan()
                            },
                            onIzinSakit = {
                                tampilkanPesan()
                            },
                            onRiwayat = {
                                tampilkanPesan()
                            },
                            onCuti = {
                                tampilkanPesan()
                            },
                            onLogout = {
                                authViewModel.logout()
                            },
                            isLoading = uiState.isLoading
                        )
                    }

                    // Navigasi sebelum login
                } else {

                    // Halaman Login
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

                    // Halaman Registrasi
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