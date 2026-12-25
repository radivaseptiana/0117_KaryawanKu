package com.example.karyawanku.data.repository

import com.example.karyawanku.data.local.SessionManager
import com.example.karyawanku.data.model.*
import com.example.karyawanku.data.remote.RetrofitClient

class MasterDataRepository(
    sessionManager: SessionManager
) {

    private val api =
        RetrofitClient.createAuthenticated(sessionManager)


    // ==========================
    // JABATAN
    // ==========================

    // Daftar dan pencarian jabatan
    suspend fun getJabatan(
        search: String? = null
    ): AuthResult<List<JabatanData>> =
        ApiRequest.execute {
            api.getJabatan(search)
        }

    // Detail jabatan
    suspend fun getDetailJabatan(
        id: Int
    ): AuthResult<JabatanData> =
        ApiRequest.execute {
            api.getDetailJabatan(id)
        }

    // Tambah jabatan
    suspend fun tambahJabatan(
        request: JabatanRequest
    ): AuthResult<JabatanData> =
        ApiRequest.execute {
            api.tambahJabatan(request)
        }

    // Ubah jabatan
    suspend fun updateJabatan(
        id: Int,
        request: JabatanRequest
    ): AuthResult<JabatanData> =
        ApiRequest.execute {
            api.updateJabatan(id, request)
        }

    // Hapus jabatan
    suspend fun deleteJabatan(
        id: Int
    ): AuthResult<Unit> =
        ApiRequest.executeUnit {
            api.deleteJabatan(id)
        }


    // ==========================
    // KARYAWAN
    // ==========================

    // Daftar dan pencarian karyawan
    suspend fun getKaryawan(
        search: String? = null
    ): AuthResult<List<KaryawanData>> =
        ApiRequest.execute {
            api.getKaryawan(search)
        }

    // Detail karyawan
    suspend fun getDetailKaryawan(
        id: Int
    ): AuthResult<KaryawanData> =
        ApiRequest.execute {
            api.getDetailKaryawan(id)
        }

    // Tambah karyawan
    suspend fun tambahKaryawan(
        request: KaryawanRequest
    ): AuthResult<KaryawanData> =
        ApiRequest.execute {
            api.tambahKaryawan(request)
        }

    // Ubah data karyawan
    suspend fun updateKaryawan(
        id: Int,
        request: KaryawanRequest
    ): AuthResult<KaryawanData> =
        ApiRequest.execute {
            api.updateKaryawan(id, request)
        }

    // Hapus karyawan
    suspend fun deleteKaryawan(
        id: Int
    ): AuthResult<Unit> =
        ApiRequest.executeUnit {
            api.deleteKaryawan(id)
        }
}