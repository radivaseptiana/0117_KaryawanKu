package com.example.karyawanku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.karyawanku.data.local.PdfReportManager
import com.example.karyawanku.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LaporanTersimpanScreen(
    onOpen: (File) -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    val context = LocalContext.current

    val manager = remember(context) {
        PdfReportManager(context)
    }

    val scope = rememberCoroutineScope()

    var daftarLaporan by remember {
        mutableStateOf<List<File>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var message by remember {
        mutableStateOf<String?>(null)
    }

    var laporanHapus by remember {
        mutableStateOf<File?>(null)
    }

    // Memuat daftar laporan dari penyimpanan
    LaunchedEffect(Unit) {

        try {

            daftarLaporan = withContext(Dispatchers.IO) {
                manager.getReports()
            }

        } catch (error: CancellationException) {
            throw error

        } catch (error: Exception) {
            message = "Gagal memuat laporan"

        } finally {
            isLoading = false
        }
    }

    AdminFormLayout(
        title = "Laporan Tersimpan",
        isLoading = isLoading,
        onBack = onBack,
        onNavigate = onNavigate,
        selectedIndex = 3
    ) {

        if (message != null) {

            Text(
                text = message.orEmpty(),
                color = ErrorRed
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (isLoading) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )

        } else if (daftarLaporan.isEmpty()) {

            Text(
                text = "Belum ada laporan tersimpan.",
                color = TextSecondary
            )
        }

        daftarLaporan.forEach { file ->

            val tanggal = SimpleDateFormat(
                "dd MMM yyyy, HH:mm",
                Locale.forLanguageTag("id-ID")
            ).format(
                Date(file.lastModified())
            )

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
                        text = file.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDark
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = tanggal,
                        color = TextSecondary
                    )

                    Text(
                        text = "Dokumen PDF",
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Button(
                            onClick = {
                                onOpen(file)
                            },

                            enabled = !isLoading,

                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Buka")
                        }

                        OutlinedButton(
                            onClick = {
                                laporanHapus = file
                            },

                            enabled = !isLoading,

                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Hapus",
                                color = ErrorRed
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // Konfirmasi penghapusan laporan
    laporanHapus?.let { file ->

        AlertDialog(
            onDismissRequest = {
                laporanHapus = null
            },

            title = {
                Text("Hapus Laporan?")
            },

            text = {
                Text(
                    "Apakah Anda yakin ingin menghapus " +
                            "${file.name}?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        laporanHapus = null
                        isLoading = true
                        message = null

                        scope.launch {

                            try {

                                val berhasil = withContext(
                                    Dispatchers.IO
                                ) {
                                    manager.deleteReport(file.name)
                                }

                                if (berhasil) {

                                    daftarLaporan =
                                        withContext(Dispatchers.IO) {
                                            manager.getReports()
                                        }

                                } else {

                                    message =
                                        "Laporan gagal dihapus"
                                }

                            } catch (error: CancellationException) {
                                throw error

                            } catch (error: Exception) {

                                message =
                                    "Laporan gagal dihapus"

                            } finally {
                                isLoading = false
                            }
                        }
                    }
                ) {
                    Text(
                        text = "Hapus",
                        color = ErrorRed
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        laporanHapus = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}