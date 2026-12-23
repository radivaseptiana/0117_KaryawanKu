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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()

    val uiState by authViewModel.uiState
        .collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    val tanggalHariIni = SimpleDateFormat(
        "EEEE, d MMMM yyyy",
        Locale.forLanguageTag("id-ID")
    ).apply {
        timeZone = TimeZone.getTimeZone("Asia/Jakarta")
    }.format(Date())

    fun tampilkanPesan() {
        scope.launch {
            snackbarHostState.showSnackbar(
                "Fitur ini sedang disiapkan"
            )
        }
    }

    LaunchedEffect(uiState.message, uiState.user?.id) {
        if (uiState.user != null && uiState.message != null) {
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
            startDestination = "splash",
            modifier = Modifier.padding(paddingValues)
        ) {

            // Splash Screen
            composable("splash") {

                SplashScreen()

                LaunchedEffect(Unit) {
                    delay(1000)

                    navController.navigate("login") {
                        popUpTo("splash") {
                            inclusive = true
                        }
                    }
                }
            }

            // Login
            composable("login") {

                LaunchedEffect(uiState.user) {
                    val user = uiState.user

                    if (user != null) {

                        val tujuan = when (user.role) {
                            "admin" -> "dashboard_admin"
                            "karyawan" -> "dashboard_karyawan"
                            else -> null
                        }

                        if (tujuan != null) {
                            navController.navigate(tujuan) {
                                popUpTo("login") {
                                    inclusive = true
                                }
                            }

                            authViewModel.clearMessage()
                        }
                    }
                }

                LoginScreen(
                    uiState = uiState,
                    onLogin = { email, password ->
                        authViewModel.login(email, password)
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
                            nik, email, password, confirmPassword ->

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

            // Dashboard Karyawan
            composable("dashboard_karyawan") {

                LaunchedEffect(uiState.logoutSuccess) {
                    if (uiState.logoutSuccess) {

                        navController.navigate("login") {
                            popUpTo("dashboard_karyawan") {
                                inclusive = true
                            }
                        }

                        authViewModel.clearMessage()
                    }
                }

                uiState.user?.let { user ->

                    DashboardKaryawanScreen(
                        nama = user.nama,
                        jabatan = "Karyawan",
                        tanggal = tanggalHariIni,
                        status = "belum_dimuat",
                        jamMasuk = null,
                        jamPulang = null,
                        onAbsenMasuk = { tampilkanPesan() },
                        onAbsenPulang = { tampilkanPesan() },
                        onIzinSakit = { tampilkanPesan() },
                        onRiwayat = { tampilkanPesan() },
                        onCuti = { tampilkanPesan() },
                        onLogout = {
                            authViewModel.logout()
                        },
                        isLoading = uiState.isLoading
                    )
                }
            }

            // Dashboard Admin
            composable("dashboard_admin") {

                LaunchedEffect(uiState.logoutSuccess) {
                    if (uiState.logoutSuccess) {

                        navController.navigate("login") {
                            popUpTo("dashboard_admin") {
                                inclusive = true
                            }
                        }

                        authViewModel.clearMessage()
                    }
                }

                uiState.user?.let { user ->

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
                            if (!uiState.isLoading) {
                                authViewModel.logout()
                            }
                        }
                    )
                }
            }
        }
    }
}