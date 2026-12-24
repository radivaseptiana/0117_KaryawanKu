package com.example.karyawanku.data.repository

import com.example.karyawanku.data.local.SessionManager
import com.example.karyawanku.data.model.*
import com.example.karyawanku.data.remote.RetrofitClient

class CutiRepository(
    sessionManager: SessionManager
) {

    private val api =
        RetrofitClient.createAuthenticated(sessionManager)


    // ==========================
    // JENIS CUTI
    // ==========================

    suspend fun getJenisCuti(
        search: String? = null
    ): AuthResult<List<JenisCutiData>> =
        ApiRequest.execute {
            api.getJenisCuti(search)
        }

    suspend fun getDetailJenisCuti(
        id: Int
    ): AuthResult<JenisCutiData> =
        ApiRequest.execute {
            api.getDetailJenisCuti(id)
        }

    suspend fun tambahJenisCuti(
        namaJenis: String,
        maksHari: Int
    ): AuthResult<JenisCutiData> =
        ApiRequest.execute {
            api.tambahJenisCuti(
                JenisCutiRequest(namaJenis, maksHari)
            )
        }

    suspend fun updateJenisCuti(
        id: Int,
        namaJenis: String,
        maksHari: Int
    ): AuthResult<JenisCutiData> =
        ApiRequest.execute {
            api.updateJenisCuti(
                id,
                JenisCutiRequest(namaJenis, maksHari)
            )
        }

    suspend fun deleteJenisCuti(
        id: Int
    ): AuthResult<Unit> =
        ApiRequest.executeUnit {
            api.deleteJenisCuti(id)
        }


    // ==========================
    // CUTI KARYAWAN
    // ==========================

    // Menampilkan daftar cuti sendiri
    suspend fun getDaftarCuti(
        status: String? = null,
        search: String? = null
    ): AuthResult<List<CutiData>> =
        ApiRequest.execute {
            api.getDaftarCuti(status, search)
        }

    // Menampilkan detail pengajuan
    suspend fun getDetailCuti(
        id: Int
    ): AuthResult<CutiData> =
        ApiRequest.execute {
            api.getDetailCuti(id)
        }

    // Mengajukan cuti baru
    suspend fun ajukanCuti(
        request: CutiRequest
    ): AuthResult<CutiData> =
        ApiRequest.execute {
            api.ajukanCuti(request)
        }

    // Mengubah pengajuan cuti
    suspend fun updateCuti(
        id: Int,
        request: CutiRequest
    ): AuthResult<CutiData> =
        ApiRequest.execute {
            api.updateCuti(id, request)
        }

    // Membatalkan pengajuan cuti
    suspend fun deleteCuti(
        id: Int
    ): AuthResult<Unit> =
        ApiRequest.executeUnit {
            api.deleteCuti(id)
        }


    // ==========================
    // CUTI ADMIN
    // ==========================

    // Menampilkan cuti seluruh Karyawan
    suspend fun getAllCuti(
        status: String? = null,
        search: String? = null
    ): AuthResult<List<CutiData>> =
        ApiRequest.execute {
            api.getAllCuti(status, search)
        }

    // Menampilkan detail cuti Karyawan
    suspend fun getDetailCutiAdmin(
        id: Int
    ): AuthResult<CutiData> =
        ApiRequest.execute {
            api.getDetailCutiAdmin(id)
        }

    // Menyetujui atau menolak cuti
    suspend fun updateStatusCuti(
        id: Int,
        status: String,
        catatanAdmin: String? = null
    ): AuthResult<CutiData> =
        ApiRequest.execute {
            api.updateStatusCuti(
                id,
                StatusCutiRequest(status, catatanAdmin)
            )
        }
}