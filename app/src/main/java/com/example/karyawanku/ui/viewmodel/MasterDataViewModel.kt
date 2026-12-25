package com.example.karyawanku.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.karyawanku.data.local.SessionManager
import com.example.karyawanku.data.model.*
import com.example.karyawanku.data.repository.AuthResult
import com.example.karyawanku.data.repository.MasterDataRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MasterDataUiState(
    val isLoading: Boolean = false,
    val daftarJabatan: List<JabatanData> = emptyList(),
    val daftarKaryawan: List<KaryawanData> = emptyList(),
    val detailJabatan: JabatanData? = null,
    val detailKaryawan: KaryawanData? = null,
    val message: String? = null,
    val actionSuccess: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap()
)

class MasterDataViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)
    private val repository = MasterDataRepository(sessionManager)

    private val _uiState = MutableStateFlow(MasterDataUiState())

    val uiState: StateFlow<MasterDataUiState> =
        _uiState.asStateFlow()


    // ==========================
    // PENGELOLAAN JABATAN
    // ==========================

    fun loadJabatan(search: String? = null) {

        runRequest(
            request = {
                repository.getJabatan(search)
            },
            onSuccess = { state, data ->
                state.copy(daftarJabatan = data)
            }
        )
    }

    fun loadDetailJabatan(id: Int) {

        runRequest(
            request = {
                repository.getDetailJabatan(id)
            },
            onSuccess = { state, data ->
                state.copy(detailJabatan = data)
            }
        )
    }

    // Tambah dan ubah jabatan
    fun saveJabatan(
        id: Int? = null,
        namaJabatan: String,
        deskripsi: String?
    ) {
        if (_uiState.value.isLoading) return

        if (namaJabatan.trim().length !in 1..50) {
            showValidation(
                "Nama jabatan wajib diisi dan maksimal 50 karakter"
            )
            return
        }

        if (deskripsi.orEmpty().trim().length > 255) {
            showValidation(
                "Deskripsi maksimal 255 karakter"
            )
            return
        }

        val request = JabatanRequest(
            namaJabatan = namaJabatan.trim(),
            deskripsi = deskripsi.orEmpty().trim()
        )

        runRequest(
            showMessage = true,
            request = {

                if (id == null) {
                    repository.tambahJabatan(request)
                } else {
                    repository.updateJabatan(id, request)
                }
            },
            onSuccess = { state, data ->
                state.copy(detailJabatan = data)
            }
        )
    }

    // Hapus jabatan
    fun deleteJabatan(id: Int) {

        runRequest(
            showMessage = true,
            request = {
                repository.deleteJabatan(id)
            },
            onSuccess = { state, _ ->
                state.copy(
                    daftarJabatan =
                        state.daftarJabatan.filterNot {
                            it.id == id
                        },
                    detailJabatan = null
                )
            }
        )
    }


    // ==========================
    // PENGELOLAAN KARYAWAN
    // ==========================

    fun loadKaryawan(search: String? = null) {

        runRequest(
            request = {
                repository.getKaryawan(search)
            },
            onSuccess = { state, data ->
                state.copy(daftarKaryawan = data)
            }
        )
    }

    fun loadDetailKaryawan(id: Int) {

        runRequest(
            request = {
                repository.getDetailKaryawan(id)
            },
            onSuccess = { state, data ->
                state.copy(detailKaryawan = data)
            }
        )
    }

    // Mengambil daftar jabatan dan detail karyawan
    fun loadFormKaryawan(id: Int? = null) {

        runRequest<Pair<List<JabatanData>, KaryawanData?>>(
            request = {

                when (
                    val jabatanResult =
                        repository.getJabatan()
                ) {

                    is AuthResult.Error ->
                        jabatanResult

                    is AuthResult.Success -> {

                        if (id == null) {

                            AuthResult.Success(
                                Pair(
                                    jabatanResult.data,
                                    null
                                ),
                                jabatanResult.message
                            )

                        } else {

                            when (
                                val karyawanResult =
                                    repository.getDetailKaryawan(id)
                            ) {

                                is AuthResult.Error ->
                                    karyawanResult

                                is AuthResult.Success ->
                                    AuthResult.Success(
                                        Pair(
                                            jabatanResult.data,
                                            karyawanResult.data
                                        ),
                                        karyawanResult.message
                                    )
                            }
                        }
                    }
                }
            },
            onSuccess = { state, data ->
                state.copy(
                    daftarJabatan = data.first,
                    detailKaryawan = data.second
                )
            }
        )
    }

    // Tambah dan ubah karyawan
    fun saveKaryawan(
        id: Int? = null,
        request: KaryawanRequest
    ) {
        if (_uiState.value.isLoading) return

        val data = request.copy(
            nik = request.nik.trim(),
            nama = request.nama.trim(),
            noHp = request.noHp.orEmpty().trim(),
            alamat = request.alamat.orEmpty().trim(),
            tanggalMasuk = request.tanggalMasuk.trim()
        )

        // Validasi NIK
        if (!data.nik.matches(Regex("[0-9]{5,20}"))) {
            showValidation(
                "NIK harus terdiri dari 5 sampai 20 digit angka"
            )
            return
        }

        // Validasi nama
        if (data.nama.length !in 1..100) {
            showValidation(
                "Nama wajib diisi dan maksimal 100 karakter"
            )
            return
        }

        // Validasi jabatan
        if (data.jabatanId <= 0) {
            showValidation("Jabatan wajib dipilih")
            return
        }

        // Validasi jenis kelamin
        if (data.jenisKelamin !in listOf("L", "P")) {
            showValidation("Jenis kelamin wajib dipilih")
            return
        }

        // Validasi nomor HP
        val noHp = data.noHp.orEmpty()

        if (
            noHp.isNotEmpty() &&
            !noHp.matches(Regex("[0-9]{10,15}"))
        ) {
            showValidation(
                "Nomor HP harus terdiri dari 10 sampai 15 digit angka"
            )
            return
        }

        // Validasi tanggal masuk
        if (
            !data.tanggalMasuk.matches(
                Regex("\\d{4}-\\d{2}-\\d{2}")
            )
        ) {
            showValidation("Tanggal masuk tidak valid")
            return
        }

        runRequest(
            showMessage = true,
            request = {

                if (id == null) {
                    repository.tambahKaryawan(data)
                } else {
                    repository.updateKaryawan(id, data)
                }
            },
            onSuccess = { state, result ->
                state.copy(detailKaryawan = result)
            }
        )
    }

    // Hapus karyawan
    fun deleteKaryawan(id: Int) {

        runRequest(
            showMessage = true,
            request = {
                repository.deleteKaryawan(id)
            },
            onSuccess = { state, _ ->
                state.copy(
                    daftarKaryawan =
                        state.daftarKaryawan.filterNot {
                            it.id == id
                        },
                    detailKaryawan = null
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
        onSuccess: (MasterDataUiState, T) -> MasterDataUiState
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