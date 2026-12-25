package com.example.karyawanku.ui.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.karyawanku.data.local.PdfReportManager
import com.example.karyawanku.ui.screens.*
import com.example.karyawanku.ui.viewmodel.RekapViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

fun NavGraphBuilder.laporanGraph(
    navController: NavHostController,
    onNavigate: (Int) -> Unit,
    onMessage: (String) -> Unit
) {

    // Halaman rekap seluruh karyawan
    composable("rekap_absensi") {

        val context = LocalContext.current

        val manager = remember(context) {
            PdfReportManager(context)
        }

        val vm: RekapViewModel = viewModel()

        val state by vm.uiState
            .collectAsStateWithLifecycle()

        PdfExportHost(
            manager = manager,
            onMessage = onMessage
        ) { isExporting, export ->

            RekapAbsensiScreen(
                uiState = state,

                onFilterChange = { bulan, tahun, search ->
                    vm.loadRekapAbsensi(
                        bulan,
                        tahun,
                        search
                    )
                },

                onDetail = { id, bulan, tahun ->
                    navController.navigate(
                        "detail_rekap/$id/$bulan/$tahun"
                    )
                },

                onExport = { bulan, tahun, daftar ->

                    export(
                        PdfExportRequest(
                            namaFile = manager.namaFileRekap(
                                bulan,
                                tahun
                            ),

                            save = { overwrite ->
                                manager.exportRekap(
                                    bulan,
                                    tahun,
                                    daftar,
                                    overwrite
                                )
                            }
                        )
                    )
                },

                onLaporanTersimpan = {
                    navController.navigate("laporan_tersimpan")
                },

                onBack = {
                    navController.popBackStack()
                },

                onNavigate = onNavigate,
                isExporting = isExporting
            )
        }
    }

    // Detail rekap seorang karyawan
    composable(
        route = "detail_rekap/{id}/{bulan}/{tahun}",

        arguments = listOf(
            navArgument("id") {
                type = NavType.IntType
            },
            navArgument("bulan") {
                type = NavType.IntType
            },
            navArgument("tahun") {
                type = NavType.IntType
            }
        )
    ) { entry ->

        val id = entry.arguments?.getInt("id") ?: 0

        val bulan = requireNotNull(
            entry.arguments
        ).getInt("bulan")

        val tahun = requireNotNull(
            entry.arguments
        ).getInt("tahun")

        val context = LocalContext.current

        val manager = remember(context) {
            PdfReportManager(context)
        }

        val vm: RekapViewModel = viewModel()

        val state by vm.uiState
            .collectAsStateWithLifecycle()

        PdfExportHost(
            manager = manager,
            onMessage = onMessage
        ) { isExporting, export ->

            DetailRekapAbsensiScreen(
                karyawanId = id,
                bulan = bulan,
                tahun = tahun,
                uiState = state,

                onLoad = { karyawanId, b, t ->
                    vm.loadDetailRekap(karyawanId, b, t)
                },

                onExport = { b, t, detail ->

                    export(
                        PdfExportRequest(
                            namaFile = manager.namaFileDetail(
                                detail.karyawan.nik,
                                b,
                                t
                            ),

                            save = { overwrite ->
                                manager.exportDetail(
                                    b,
                                    t,
                                    detail,
                                    overwrite
                                )
                            }
                        )
                    )
                },

                onBack = {
                    navController.popBackStack()
                },

                onNavigate = onNavigate,
                isExporting = isExporting
            )
        }
    }

    // Halaman laporan PDF tersimpan
    composable("laporan_tersimpan") {

        val context = LocalContext.current

        val manager = remember(context) {
            PdfReportManager(context)
        }

        LaporanTersimpanScreen(

            onOpen = { file ->

                if (!manager.openReport(file)) {
                    onMessage(
                        "PDF gagal dibuka. " +
                                "Pastikan aplikasi pembaca PDF tersedia."
                    )
                }
            },

            onBack = {
                navController.popBackStack()
            },

            onNavigate = onNavigate
        )
    }
}

// Data permintaan ekspor PDF
private data class PdfExportRequest(
    val namaFile: String,
    val save: (Boolean) -> File
)

// Mengatur proses ekspor dan konfirmasi penggantian file
@Composable
private fun PdfExportHost(
    manager: PdfReportManager,
    onMessage: (String) -> Unit,
    content: @Composable (
        Boolean,
        (PdfExportRequest) -> Unit
    ) -> Unit
) {

    val scope = rememberCoroutineScope()

    var isExporting by remember {
        mutableStateOf(false)
    }

    var pendingRequest by remember {
        mutableStateOf<PdfExportRequest?>(null)
    }

    fun exportPdf(
        request: PdfExportRequest,
        overwrite: Boolean
    ) {

        if (isExporting) return

        isExporting = true

        scope.launch {

            try {

                val file = withContext(Dispatchers.IO) {
                    request.save(overwrite)
                }

                onMessage(
                    "Laporan berhasil disimpan: ${file.name}"
                )

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                onMessage("Gagal membuat laporan PDF")

            } finally {
                isExporting = false
            }
        }
    }

    content(
        isExporting,
        { request ->

            if (!isExporting) {

                if (manager.exists(request.namaFile)) {

                    pendingRequest = request

                } else {

                    exportPdf(
                        request,
                        overwrite = false
                    )
                }
            }
        }
    )

    // Konfirmasi jika nama file sudah tersedia
    pendingRequest?.let { request ->

        AlertDialog(
            onDismissRequest = {
                pendingRequest = null
            },

            title = {
                Text("Laporan Sudah Tersedia")
            },

            text = {
                Text(
                    "File ${request.namaFile} sudah tersedia. " +
                            "Apakah Anda ingin mengganti laporan tersebut?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        pendingRequest = null

                        exportPdf(
                            request,
                            overwrite = true
                        )
                    }
                ) {
                    Text("Ganti")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        pendingRequest = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}