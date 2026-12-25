package com.example.karyawanku.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.karyawanku.data.local.SessionManager
import com.example.karyawanku.data.model.RekapData
import com.example.karyawanku.data.model.RekapDetailData
import com.example.karyawanku.data.repository.AuthResult
import com.example.karyawanku.data.repository.RekapRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Kondisi halaman rekap absensi
data class RekapUiState(
    val isLoading: Boolean = false,
    val daftarRekap: List<RekapData> = emptyList(),
    val detailRekap: RekapDetailData? = null,
    val bulan: Int? = null,
    val tahun: Int? = null,
    val message: String? = null
)

class RekapViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = RekapRepository(
        SessionManager(application)
    )

    private val _uiState = MutableStateFlow(
        RekapUiState()
    )

    val uiState = _uiState.asStateFlow()

    private var requestJob: Job? = null

    // Memuat rekap seluruh karyawan
    fun loadRekapAbsensi(
        bulan: Int,
        tahun: Int,
        search: String? = null
    ) {

        requestJob?.cancel()

        requestJob = viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    message = null,
                    daftarRekap = emptyList(),
                    bulan = bulan,
                    tahun = tahun
                )
            }

            when (
                val result = repository.getRekapAbsensi(
                    bulan,
                    tahun,
                    search
                )
            ) {

                is AuthResult.Success -> {

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            daftarRekap = result.data
                        )
                    }
                }

                is AuthResult.Error -> {

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = result.message
                        )
                    }
                }
            }
        }
    }

    // Memuat detail rekap karyawan
    fun loadDetailRekap(
        karyawanId: Int,
        bulan: Int,
        tahun: Int
    ) {

        requestJob?.cancel()

        requestJob = viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    message = null,
                    detailRekap = null,
                    bulan = bulan,
                    tahun = tahun
                )
            }

            when (
                val result = repository.getDetailRekapAbsensi(
                    karyawanId,
                    bulan,
                    tahun
                )
            ) {

                is AuthResult.Success -> {

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            detailRekap = result.data
                        )
                    }
                }

                is AuthResult.Error -> {

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = result.message
                        )
                    }
                }
            }
        }
    }

    // Menghapus pesan error
    fun clearMessage() {
        _uiState.update {
            it.copy(message = null)
        }
    }
}