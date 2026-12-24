package com.example.karyawanku.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.karyawanku.data.local.SessionManager
import com.example.karyawanku.data.model.*
import com.example.karyawanku.data.repository.AuthResult
import com.example.karyawanku.data.repository.CutiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Kondisi halaman cuti
data class CutiUiState(
    val isLoading: Boolean = false,
    val jenisCuti: List<JenisCutiData> = emptyList(),
    val daftarCuti: List<CutiData> = emptyList(),
    val detailCuti: CutiData? = null,
    val detailJenisCuti: JenisCutiData? = null,
    val message: String? = null,
    val actionSuccess: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap()
)

class CutiViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)
    private val repository = CutiRepository(sessionManager)

    private val _uiState = MutableStateFlow(CutiUiState())

    val uiState: StateFlow<CutiUiState> =
        _uiState.asStateFlow()


    // ==========================
    // JENIS CUTI
    // ==========================

    fun loadJenisCuti(search: String? = null) {

        runRequest(
            request = {
                repository.getJenisCuti(search)
            },
            onSuccess = { state, data ->
                state.copy(jenisCuti = data)
            }
        )
    }

    fun loadDetailJenisCuti(id: Int) {

        runRequest(
            request = {
                repository.getDetailJenisCuti(id)
            },
            onSuccess = { state, data ->
                state.copy(detailJenisCuti = data)
            }
        )
    }

    // Tambah atau ubah jenis cuti
    fun saveJenisCuti(
        id: Int? = null,
        namaJenis: String,
        maksHari: Int
    ) {
        if (_uiState.value.isLoading) return

        if (namaJenis.isBlank()) {
            showValidation("Nama jenis cuti wajib diisi")
            return
        }

        if (maksHari !in 1..30) {
            showValidation(
                "Maksimal hari cuti harus antara 1 sampai 30 hari"
            )
            return
        }

        runRequest(
            showMessage = true,
            request = {

                if (id == null) {
                    repository.tambahJenisCuti(
                        namaJenis.trim(),
                        maksHari
                    )
                } else {
                    repository.updateJenisCuti(
                        id,
                        namaJenis.trim(),
                        maksHari
                    )
                }
            },
            onSuccess = { state, data ->
                state.copy(detailJenisCuti = data)
            }
        )
    }

    // Menghapus jenis cuti
    fun deleteJenisCuti(id: Int) {

        runRequest(
            showMessage = true,
            request = {
                repository.deleteJenisCuti(id)
            },
            onSuccess = { state, _ ->
                state.copy(
                    jenisCuti = state.jenisCuti.filterNot {
                        it.id == id
                    },
                    detailJenisCuti = null
                )
            }
        )
    }


    // ==========================
    // DAFTAR DAN DETAIL CUTI
    // ==========================

    fun loadDaftarCuti(
        status: String? = null,
        search: String? = null,
        isAdmin: Boolean = false
    ) {

        runRequest(
            request = {

                if (isAdmin) {
                    repository.getAllCuti(status, search)
                } else {
                    repository.getDaftarCuti(status, search)
                }
            },
            onSuccess = { state, data ->
                state.copy(daftarCuti = data)
            }
        )
    }

    fun loadDetailCuti(
        id: Int,
        isAdmin: Boolean = false
    ) {

        runRequest(
            request = {
                if (isAdmin) {
                    repository.getDetailCutiAdmin(id)
                } else {
                    repository.getDetailCuti(id)
                }
            },
            onSuccess = { state, data ->
                state.copy(detailCuti = data)
            }
        )
    }


    // ==========================
    // FORMULIR CUTI
    // ==========================

    // Mengambil jenis cuti dan data pengajuan jika akan diubah
    fun loadFormCuti(id: Int? = null) {

        runRequest<Pair<List<JenisCutiData>, CutiData?>>(
            request = {

                when (
                    val jenisResult = repository.getJenisCuti()
                ) {

                    is AuthResult.Error -> jenisResult

                    is AuthResult.Success -> {

                        if (id == null) {

                            AuthResult.Success(
                                Pair(jenisResult.data, null),
                                jenisResult.message
                            )

                        } else {

                            when (
                                val detailResult =
                                    repository.getDetailCuti(id)
                            ) {

                                is AuthResult.Error ->
                                    detailResult

                                is AuthResult.Success ->
                                    AuthResult.Success(
                                        Pair(
                                            jenisResult.data,
                                            detailResult.data
                                        ),
                                        detailResult.message
                                    )
                            }
                        }
                    }
                }
            },
            onSuccess = { state, data ->
                state.copy(
                    jenisCuti = data.first,
                    detailCuti = data.second
                )
            }
        )
    }

    // Mengajukan atau mengubah cuti
    fun saveCuti(
        id: Int? = null,
        jenisCutiId: Int,
        tanggalMulai: String,
        tanggalSelesai: String,
        alasan: String
    ) {
        if (_uiState.value.isLoading) return

        if (jenisCutiId <= 0) {
            showValidation("Jenis cuti wajib dipilih")
            return
        }

        val formatTanggal = Regex(
            "\\d{4}-\\d{2}-\\d{2}"
        )

        if (
            !formatTanggal.matches(tanggalMulai) ||
            !formatTanggal.matches(tanggalSelesai)
        ) {
            showValidation("Tanggal cuti wajib diisi")
            return
        }

        if (tanggalSelesai < tanggalMulai) {
            showValidation(
                "Tanggal selesai tidak boleh sebelum tanggal mulai"
            )
            return
        }

        if (alasan.isBlank()) {
            showValidation("Alasan cuti wajib diisi")
            return
        }

        val data = CutiRequest(
            jenisCutiId = jenisCutiId,
            tanggalMulai = tanggalMulai,
            tanggalSelesai = tanggalSelesai,
            alasan = alasan.trim()
        )

        runRequest(
            showMessage = true,
            request = {

                if (id == null) {
                    repository.ajukanCuti(data)
                } else {
                    repository.updateCuti(id, data)
                }
            },
            onSuccess = { state, result ->
                state.copy(detailCuti = result)
            }
        )
    }

    // Membatalkan pengajuan cuti
    fun deleteCuti(id: Int) {

        runRequest(
            showMessage = true,
            request = {
                repository.deleteCuti(id)
            },
            onSuccess = { state, _ ->
                state.copy(
                    daftarCuti = state.daftarCuti.filterNot {
                        it.id == id
                    },
                    detailCuti = null
                )
            }
        )
    }


    // ==========================
    // PERSETUJUAN CUTI ADMIN
    // ==========================

    fun updateStatusCuti(
        id: Int,
        status: String,
        catatanAdmin: String? = null
    ) {
        if (_uiState.value.isLoading) return

        if (status !in listOf("disetujui", "ditolak")) {
            showValidation("Status cuti tidak valid")
            return
        }

        if (
            status == "ditolak" &&
            catatanAdmin.isNullOrBlank()
        ) {
            showValidation("Alasan penolakan wajib diisi")
            return
        }

        runRequest(
            showMessage = true,
            request = {
                repository.updateStatusCuti(
                    id,
                    status,
                    catatanAdmin?.trim()
                )
            },
            onSuccess = { state, data ->
                state.copy(detailCuti = data)
            }
        )
    }


    // ==========================
    // PENANGANAN STATE
    // ==========================

    private fun <T> runRequest(
        showMessage: Boolean = false,
        request: suspend () -> AuthResult<T>,
        onSuccess: (CutiUiState, T) -> CutiUiState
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

    private fun showValidation(message: String) {
        _uiState.value = _uiState.value.copy(
            message = message,
            actionSuccess = false,
            fieldErrors = emptyMap()
        )
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            message = null,
            actionSuccess = false,
            fieldErrors = emptyMap()
        )
    }
}