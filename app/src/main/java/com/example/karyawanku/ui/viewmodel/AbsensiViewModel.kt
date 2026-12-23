package com.example.karyawanku.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.karyawanku.data.local.SessionManager
import com.example.karyawanku.data.model.AbsensiData
import com.example.karyawanku.data.repository.AbsensiRepository
import com.example.karyawanku.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Kondisi halaman absensi
data class AbsensiUiState(
    val isLoading: Boolean = false,
    val statusHariIni: AbsensiData? = null,
    val riwayat: List<AbsensiData> = emptyList(),
    val daftarAbsensi: List<AbsensiData> = emptyList(),
    val message: String? = null,
    val actionSuccess: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap()
)

class AbsensiViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)
    private val repository = AbsensiRepository(sessionManager)

    private val _uiState = MutableStateFlow(AbsensiUiState())

    val uiState: StateFlow<AbsensiUiState> =
        _uiState.asStateFlow()


    // ==========================
    // ABSENSI KARYAWAN
    // ==========================

    // Menampilkan status absensi hari ini
    fun loadStatusHariIni() {

        runRequest(
            request = {
                repository.getStatusHariIni()
            },
            onSuccess = { state, data ->
                state.copy(statusHariIni = data)
            }
        )
    }

    // Absen masuk
    fun absenMasuk() {

        runRequest(
            showMessage = true,
            request = {
                repository.absenMasuk()
            },
            onSuccess = { state, data ->
                state.copy(statusHariIni = data)
            }
        )
    }

    // Absen pulang
    fun absenPulang() {

        runRequest(
            showMessage = true,
            request = {
                repository.absenPulang()
            },
            onSuccess = { state, data ->
                state.copy(statusHariIni = data)
            }
        )
    }

    // Izin atau sakit
    fun absenIzin(
        status: String,
        keterangan: String
    ) {
        if (_uiState.value.isLoading) return

        if (status !in listOf("izin", "sakit")) {
            _uiState.value = _uiState.value.copy(
                message = "Pilih izin atau sakit",
                actionSuccess = false
            )
            return
        }

        if (
            keterangan.isBlank() ||
            keterangan.length > 255
        ) {
            _uiState.value = _uiState.value.copy(
                message = "Keterangan wajib diisi dan maksimal 255 karakter",
                actionSuccess = false
            )
            return
        }

        runRequest(
            showMessage = true,
            request = {
                repository.absenIzin(
                    status,
                    keterangan.trim()
                )
            },
            onSuccess = { state, data ->
                state.copy(statusHariIni = data)
            }
        )
    }

    // Menampilkan riwayat absensi
    fun loadRiwayatAbsensi(
        bulan: Int? = null,
        tahun: Int? = null
    ) {

        runRequest(
            request = {
                repository.getRiwayatAbsensi(
                    bulan,
                    tahun
                )
            },
            onSuccess = { state, data ->
                state.copy(riwayat = data)
            }
        )
    }


    // ==========================
    // ABSENSI ADMIN
    // ==========================

    // Menampilkan semua absensi
    fun loadAllAbsensi(
        tanggal: String? = null,
        search: String? = null
    ) {

        runRequest(
            request = {
                repository.getAllAbsensi(
                    tanggal,
                    search
                )
            },
            onSuccess = { state, data ->
                state.copy(daftarAbsensi = data)
            }
        )
    }

    // Koreksi absensi
    fun updateAbsensi(
        id: Int,
        status: String,
        keterangan: String?
    ) {

        runRequest(
            showMessage = true,
            request = {
                repository.updateAbsensi(
                    id,
                    status,
                    keterangan
                )
            },
            onSuccess = { state, data ->

                state.copy(
                    daftarAbsensi =
                        state.daftarAbsensi.map { item ->

                            if (item.id == id) {
                                data.copy(
                                    nama = item.nama,
                                    nik = item.nik
                                )
                            } else {
                                item
                            }
                        }
                )
            }
        )
    }

    // Menghapus absensi
    fun deleteAbsensi(id: Int) {

        runRequest(
            showMessage = true,
            request = {
                repository.deleteAbsensi(id)
            },
            onSuccess = { state, _ ->

                state.copy(
                    daftarAbsensi =
                        state.daftarAbsensi.filterNot {
                            it.id == id
                        }
                )
            }
        )
    }


    // ==========================
    // PENANGANAN STATE
    // ==========================

    private fun <T> runRequest(
        showMessage: Boolean = false,
        request: suspend () -> AuthResult<T>,
        onSuccess: (AbsensiUiState, T) -> AbsensiUiState
    ) {

        if (_uiState.value.isLoading) return

        _uiState.value = _uiState.value.copy(
            isLoading = true,
            message = null,
            actionSuccess = false,
            fieldErrors = emptyMap()
        )

        viewModelScope.launch {

            when (val result = request()) {

                is AuthResult.Success -> {

                    _uiState.value = onSuccess(
                        _uiState.value,
                        result.data
                    ).copy(
                        isLoading = false,
                        message = if (showMessage)
                            result.message else null,
                        actionSuccess = showMessage
                    )
                }

                is AuthResult.Error -> {

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        message = result.message,
                        actionSuccess = false,
                        fieldErrors = result.errors.associate {
                            it.field to it.message
                        }
                    )
                }
            }
        }
    }

    // Membersihkan pesan
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            message = null,
            actionSuccess = false,
            fieldErrors = emptyMap()
        )
    }
}