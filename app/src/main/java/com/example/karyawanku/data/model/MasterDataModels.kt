package com.example.karyawanku.data.model

import com.google.gson.annotations.SerializedName

// Data jabatan
data class JabatanData(
    val id: Int,

    @SerializedName("nama_jabatan")
    val namaJabatan: String,

    val deskripsi: String? = null
)

// Tambah dan ubah jabatan
data class JabatanRequest(
    @SerializedName("nama_jabatan")
    val namaJabatan: String,

    val deskripsi: String? = null
)

// Data karyawan
data class KaryawanData(
    val id: Int,
    val nik: String,
    val nama: String,

    @SerializedName("jabatan_id")
    val jabatanId: Int,

    @SerializedName("nama_jabatan")
    val namaJabatan: String? = null,

    @SerializedName("jenis_kelamin")
    val jenisKelamin: String,

    @SerializedName("no_hp")
    val noHp: String? = null,

    val alamat: String? = null,

    @SerializedName("tanggal_masuk")
    val tanggalMasuk: String,

    @SerializedName("user_id")
    val userId: Int? = null,

    val email: String? = null
)

// Tambah dan ubah data karyawan
data class KaryawanRequest(
    val nik: String,
    val nama: String,

    @SerializedName("jabatan_id")
    val jabatanId: Int,

    @SerializedName("jenis_kelamin")
    val jenisKelamin: String,

    @SerializedName("no_hp")
    val noHp: String? = null,

    val alamat: String? = null,

    @SerializedName("tanggal_masuk")
    val tanggalMasuk: String
)