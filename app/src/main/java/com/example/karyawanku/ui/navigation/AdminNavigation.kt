package com.example.karyawanku.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.karyawanku.ui.screens.*
import com.example.karyawanku.ui.viewmodel.AbsensiViewModel
import com.example.karyawanku.ui.viewmodel.CutiViewModel
import com.example.karyawanku.ui.viewmodel.MasterDataViewModel
import com.example.karyawanku.ui.viewmodel.DashboardAdminViewModel

fun NavGraphBuilder.adminGraph(
    navController: NavHostController,
    nama: String,
    tanggal: String,
    onLogout: () -> Unit,
    onMessage: (String) -> Unit
) {

    // Navigasi menu bawah Admin
    fun pindahMenuAdmin(index: Int) {
        val tujuan = when (index) {
            0 -> "dashboard_admin"
            1 -> "karyawan"
            2 -> "absensi_admin"
            3 -> "rekap_absensi"

            else -> {
                onMessage("Fitur ini sedang disiapkan")
                return
            }
        }

        if (navController.currentDestination?.route == tujuan) {
            return
        }

        if (navController.popBackStack(tujuan, false)) {
            return
        }

        navController.navigate(tujuan) {
            popUpTo("dashboard_admin") {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    // Dashboard Admin
    composable("dashboard_admin") {

        val vm: DashboardAdminViewModel = viewModel()

        val state by vm.uiState
            .collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.loadRingkasan()
        }

        LaunchedEffect(state.message) {
            state.message?.let {
                onMessage(it)
            }
        }

        DashboardAdminScreen(
            nama = nama,
            tanggal = tanggal,
            totalKaryawan = state.totalKaryawan,
            totalAbsensi = state.totalAbsensi,
            totalCutiMenunggu = state.totalCutiMenunggu,

            onNavigate = { menu ->
                when (menu) {

                    "karyawan", "data_karyawan",
                    "kelola_karyawan", "daftar_karyawan" ->
                        navController.navigate("karyawan")

                    "jabatan", "data_jabatan",
                    "kelola_jabatan", "daftar_jabatan" ->
                        navController.navigate("jabatan")

                    "jenis_cuti", "kelola_jenis_cuti",
                    "daftar_jenis_cuti" ->
                        navController.navigate("jenis_cuti")

                    "absensi", "absensi_admin",
                    "data_absensi", "kelola_absensi" ->
                        navController.navigate("absensi_admin")

                    "persetujuan_cuti", "cuti_admin",
                    "pengajuan_cuti", "kelola_cuti" ->
                        navController.navigate("persetujuan_cuti")

                    "rekap_absensi", "rekap",
                    "laporan", "laporan_absensi" ->
                        navController.navigate("rekap_absensi")

                    "laporan_tersimpan" ->
                        navController.navigate("laporan_tersimpan")

                    else ->
                        onMessage("Fitur ini sedang disiapkan")
                }
            },

            onLogout = onLogout
        )
    }

    // Daftar Karyawan
    composable("karyawan") {

        val vm: MasterDataViewModel = viewModel()
        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.loadKaryawan()
        }

        DaftarKaryawanScreen(
            uiState = state,

            onSearch = {
                vm.loadKaryawan(it)
            },

            onTambah = {
                navController.navigate("form_karyawan/0")
            },

            onUbah = {
                navController.navigate("form_karyawan/$it")
            },

            onHapus = {
                vm.deleteKaryawan(it)
            },

            onBack = {
                navController.popBackStack()
            },

            onNavigate = {
                pindahMenuAdmin(it)
            }
        )
    }

    // Form Tambah dan Ubah Karyawan
    composable(
        route = "form_karyawan/{id}",

        arguments = listOf(
            navArgument("id") {
                type = NavType.IntType
            }
        )
    ) { entry ->

        val id = entry.arguments
            ?.getInt("id")
            ?.takeIf { it > 0 }

        val vm: MasterDataViewModel = viewModel()
        val state by vm.uiState.collectAsStateWithLifecycle()

        FormKaryawanScreen(
            id = id,
            uiState = state,

            onLoad = {
                vm.loadFormKaryawan(it)
            },

            onSave = { dataId, request ->
                vm.saveKaryawan(dataId, request)
            },

            onBack = {
                navController.popBackStack()
            },

            onSaved = {
                vm.clearMessage()
                navController.popBackStack()
                onMessage("Data karyawan berhasil disimpan")
            },

            onNavigate = {
                pindahMenuAdmin(it)
            }
        )
    }

    // Daftar Jabatan
    composable("jabatan") {

        val vm: MasterDataViewModel = viewModel()
        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.loadJabatan()
        }

        DaftarJabatanScreen(
            uiState = state,

            onSearch = {
                vm.loadJabatan(it)
            },

            onTambah = {
                navController.navigate("form_jabatan/0")
            },

            onUbah = {
                navController.navigate("form_jabatan/$it")
            },

            onHapus = {
                vm.deleteJabatan(it)
            },

            onBack = {
                navController.popBackStack()
            },

            onNavigate = {
                pindahMenuAdmin(it)
            }
        )
    }

    // Form Tambah dan Ubah Jabatan
    composable(
        route = "form_jabatan/{id}",

        arguments = listOf(
            navArgument("id") {
                type = NavType.IntType
            }
        )
    ) { entry ->

        val id = entry.arguments
            ?.getInt("id")
            ?.takeIf { it > 0 }

        val vm: MasterDataViewModel = viewModel()
        val state by vm.uiState.collectAsStateWithLifecycle()

        FormJabatanScreen(
            id = id,
            uiState = state,

            onLoad = {
                vm.loadDetailJabatan(it)
            },

            onSave = { dataId, namaJabatan, deskripsi ->
                vm.saveJabatan(
                    dataId,
                    namaJabatan,
                    deskripsi
                )
            },

            onBack = {
                navController.popBackStack()
            },

            onSaved = {
                vm.clearMessage()
                navController.popBackStack()
                onMessage("Data jabatan berhasil disimpan")
            },

            onNavigate = {
                pindahMenuAdmin(it)
            }
        )
    }

    // Daftar Jenis Cuti
    composable("jenis_cuti") {

        val vm: CutiViewModel = viewModel()
        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.loadJenisCuti()
        }

        DaftarJenisCutiScreen(
            uiState = state,

            onSearch = {
                vm.loadJenisCuti(it)
            },

            onTambah = {
                navController.navigate("form_jenis_cuti/0")
            },

            onUbah = {
                navController.navigate("form_jenis_cuti/$it")
            },

            onHapus = {
                vm.deleteJenisCuti(it)
            },

            onBack = {
                navController.popBackStack()
            },

            onNavigate = {
                pindahMenuAdmin(it)
            }
        )
    }

    // Form Tambah dan Ubah Jenis Cuti
    composable(
        route = "form_jenis_cuti/{id}",

        arguments = listOf(
            navArgument("id") {
                type = NavType.IntType
            }
        )
    ) { entry ->

        val id = entry.arguments
            ?.getInt("id")
            ?.takeIf { it > 0 }

        val vm: CutiViewModel = viewModel()
        val state by vm.uiState.collectAsStateWithLifecycle()

        FormJenisCutiScreen(
            id = id,
            uiState = state,

            onLoad = {
                vm.loadDetailJenisCuti(it)
            },

            onSave = { dataId, namaJenis, maksHari ->
                vm.saveJenisCuti(
                    dataId,
                    namaJenis,
                    maksHari
                )
            },

            onBack = {
                navController.popBackStack()
            },

            onSaved = {
                vm.clearMessage()
                navController.popBackStack()
                onMessage("Jenis cuti berhasil disimpan")
            },

            onNavigate = {
                pindahMenuAdmin(it)
            }
        )
    }

    // Daftar Absensi Admin
    composable("absensi_admin") {

        val vm: AbsensiViewModel = viewModel()

        val state by vm.uiState
            .collectAsStateWithLifecycle()

        DaftarAbsensiAdminScreen(
            uiState = state,

            onFilterChange = { tanggal, search ->
                vm.loadAllAbsensi(tanggal, search)
            },

            onKoreksi = { id ->
                vm.clearMessage()
                navController.navigate("koreksi_absensi/$id")
            },

            onHapus = { id ->
                vm.deleteAbsensi(id)
            },

            onBack = {
                navController.popBackStack()
            },

            onNavigate = {
                pindahMenuAdmin(it)
            }
        )
    }

    // Koreksi Absensi Admin
    composable(
        route = "koreksi_absensi/{id}",

        arguments = listOf(
            navArgument("id") {
                type = NavType.IntType
            }
        )
    ) { entry ->

        val id = entry.arguments?.getInt("id") ?: 0

        val parentEntry = remember(entry) {
            navController.getBackStackEntry("absensi_admin")
        }

        val vm: AbsensiViewModel = viewModel(
            viewModelStoreOwner = parentEntry
        )

        val state by vm.uiState
            .collectAsStateWithLifecycle()

        val absensi = state.daftarAbsensi.find {
            it.id == id
        }

        KoreksiAbsensiScreen(
            absensi = absensi,
            uiState = state,

            onSave = { dataId, status, keterangan ->
                vm.updateAbsensi(
                    dataId,
                    status,
                    keterangan
                )
            },

            onBack = {
                navController.popBackStack()
            },

            onSaved = {
                vm.clearMessage()
                navController.popBackStack()
                onMessage("Absensi berhasil dikoreksi")
            },

            onNavigate = {
                pindahMenuAdmin(it)
            }
        )
    }

    // Daftar Persetujuan Cuti Admin
    composable("persetujuan_cuti") {

        val vm: CutiViewModel = viewModel()

        val state by vm.uiState
            .collectAsStateWithLifecycle()

        PersetujuanCutiScreen(
            uiState = state,

            onFilterChange = { status, search ->
                vm.loadDaftarCuti(
                    status = status,
                    search = search,
                    isAdmin = true
                )
            },

            onDetail = { id ->
                navController.navigate(
                    "detail_persetujuan_cuti/$id"
                )
            },

            onBack = {
                navController.popBackStack()
            },

            onNavigate = {
                pindahMenuAdmin(it)
            }
        )
    }

    // Detail Persetujuan Cuti Admin
    composable(
        route = "detail_persetujuan_cuti/{id}",

        arguments = listOf(
            navArgument("id") {
                type = NavType.IntType
            }
        )
    ) { entry ->

        val id = entry.arguments?.getInt("id") ?: 0

        val vm: CutiViewModel = viewModel()

        val state by vm.uiState
            .collectAsStateWithLifecycle()

        DetailPersetujuanCutiScreen(
            id = id,
            uiState = state,

            onLoad = {
                vm.loadDetailCuti(
                    id = it,
                    isAdmin = true
                )
            },

            onStatusChange = { dataId, status, catatan ->
                vm.updateStatusCuti(
                    dataId,
                    status,
                    catatan
                )
            },

            onBack = {
                navController.popBackStack()
            },

            onSaved = {
                vm.clearMessage()
                navController.popBackStack()
                onMessage("Pengajuan cuti berhasil diproses")
            },

            onNavigate = {
                pindahMenuAdmin(it)
            }
        )
    }

    // Navigasi modul laporan Admin
    laporanGraph(
        navController = navController,

        onNavigate = {
            pindahMenuAdmin(it)
        },

        onMessage = onMessage
    )
}