package com.example.karyawanku.data.repository

import com.example.karyawanku.data.local.SessionManager
import com.example.karyawanku.data.model.*
import com.example.karyawanku.data.remote.RetrofitClient

class AbsensiRepository(
    sessionManager: SessionManager
) {

    private val api =
        RetrofitClient.createAuthenticated(sessionManager)

    // Status absensi hari ini
    suspend fun getStatusHariIni(): AuthResult<AbsensiData> {

        return ApiRequest.execute {
            api.getStatusHariIni()
        }
    }

    // Absen masuk
    suspend fun absenMasuk(): AuthResult<AbsensiData> {

        return ApiRequest.execute {
            api.absenMasuk()
        }
    }

    // Absen pulang
    suspend fun absenPulang(): AuthResult<AbsensiData> {

        return ApiRequest.execute {
            api.absenPulang()
        }
    }

    // Izin atau sakit
    suspend fun absenIzin(
        status: String,
        keterangan: String
    ): AuthResult<AbsensiData> {

        return ApiRequest.execute {
            api.absenIzin(
                IzinRequest(status, keterangan)
            )
        }
    }

    // Riwayat absensi Karyawan
    suspend fun getRiwayatAbsensi(
        bulan: Int? = null,
        tahun: Int? = null
    ): AuthResult<List<AbsensiData>> {

        return ApiRequest.execute {
            api.getRiwayatAbsensi(bulan, tahun)
        }
    }

    // Daftar absensi seluruh Karyawan
    suspend fun getAllAbsensi(
        tanggal: String? = null,
        search: String? = null
    ): AuthResult<List<AbsensiData>> {

        return ApiRequest.execute {
            api.getAllAbsensi(tanggal, search)
        }
    }

    // Koreksi absensi oleh Admin
    suspend fun updateAbsensi(
        id: Int,
        status: String,
        keterangan: String?
    ): AuthResult<AbsensiData> {

        return ApiRequest.execute {
            api.updateAbsensi(
                id,
                UpdateAbsensiRequest(
                    status,
                    keterangan
                )
            )
        }
    }

    // Menghapus absensi oleh Admin
    suspend fun deleteAbsensi(
        id: Int
    ): AuthResult<Unit> {

        return ApiRequest.executeUnit {
            api.deleteAbsensi(id)
        }
    }
}