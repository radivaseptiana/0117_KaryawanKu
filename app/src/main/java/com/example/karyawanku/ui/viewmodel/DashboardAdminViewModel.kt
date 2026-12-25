package com.example.karyawanku.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.karyawanku.data.local.SessionManager
import com.example.karyawanku.data.repository.AbsensiRepository
import com.example.karyawanku.data.repository.AuthResult
import com.example.karyawanku.data.repository.CutiRepository
import com.example.karyawanku.data.repository.MasterDataRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class DashboardAdminUiState(
    val isLoading: Boolean = false,
    val totalKaryawan: Int? = null,
    val totalAbsensi: Int? = null,
    val totalCutiMenunggu: Int? = null,
    val message: String? = null
)

class DashboardAdminViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)

    private val masterRepository =
        MasterDataRepository(sessionManager)

    private val absensiRepository =
        AbsensiRepository(sessionManager)

    private val cutiRepository =
        CutiRepository(sessionManager)

    private val _uiState = MutableStateFlow(
        DashboardAdminUiState()
    )

    val uiState = _uiState.asStateFlow()

    fun loadRingkasan() {

        if (_uiState.value.isLoading) return

        viewModelScope.launch {

            _uiState.value = DashboardAdminUiState(
                isLoading = true
            )

            val tanggalHariIni = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            ).apply {
                timeZone = TimeZone.getTimeZone("Asia/Jakarta")
            }.format(Date())

            // Menghitung jumlah karyawan
            val totalKaryawan = when (
                val result = masterRepository.getKaryawan()
            ) {
                is AuthResult.Success -> result.data.size
                is AuthResult.Error -> null
            }

            // Menghitung karyawan yang sudah absen masuk
            val totalAbsensi = when (
                val result = absensiRepository.getAllAbsensi(
                    tanggalHariIni,
                    null
                )
            ) {

                is AuthResult.Success -> {

                    result.data.filter {
                        it.jamMasuk != null &&
                                it.status in listOf(
                            "hadir",
                            "terlambat"
                        )
                    }.distinctBy {
                        it.karyawanId
                    }.size
                }

                is AuthResult.Error -> null
            }

            // Menghitung pengajuan cuti yang masih menunggu
            val totalCutiMenunggu = when (
                val result = cutiRepository.getAllCuti(
                    "menunggu",
                    null
                )
            ) {
                is AuthResult.Success -> result.data.size
                is AuthResult.Error -> null
            }

            _uiState.value = DashboardAdminUiState(
                isLoading = false,
                totalKaryawan = totalKaryawan,
                totalAbsensi = totalAbsensi,
                totalCutiMenunggu = totalCutiMenunggu,

                message = if (
                    totalKaryawan == null ||
                    totalAbsensi == null ||
                    totalCutiMenunggu == null
                ) {
                    "Sebagian ringkasan gagal dimuat"
                } else {
                    null
                }
            )
        }
    }
}