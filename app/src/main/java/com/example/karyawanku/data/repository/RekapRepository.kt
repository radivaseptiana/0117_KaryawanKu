package com.example.karyawanku.data.repository

import com.example.karyawanku.data.local.SessionManager
import com.example.karyawanku.data.model.RekapData
import com.example.karyawanku.data.model.RekapDetailData
import com.example.karyawanku.data.remote.RetrofitClient

class RekapRepository(
    sessionManager: SessionManager
) {

    private val api =
        RetrofitClient.createAuthenticated(sessionManager)

    // Menampilkan rekap absensi seluruh karyawan
    suspend fun getRekapAbsensi(
        bulan: Int,
        tahun: Int,
        search: String? = null
    ): AuthResult<List<RekapData>> {

        return ApiRequest.execute {
            api.getRekapAbsensi(
                bulan,
                tahun,
                search
            )
        }
    }

    // Menampilkan detail rekap absensi karyawan
    suspend fun getDetailRekapAbsensi(
        karyawanId: Int,
        bulan: Int,
        tahun: Int
    ): AuthResult<RekapDetailData> {

        return ApiRequest.execute {
            api.getDetailRekapAbsensi(
                karyawanId,
                bulan,
                tahun
            )
        }
    }
}