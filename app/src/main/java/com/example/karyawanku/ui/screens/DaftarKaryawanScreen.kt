package com.example.karyawanku.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.karyawanku.data.model.KaryawanData
import com.example.karyawanku.ui.theme.KaryawankuTheme
import com.example.karyawanku.ui.viewmodel.MasterDataUiState

@Composable
fun DaftarKaryawanScreen(
    uiState: MasterDataUiState,
    onSearch: (String?) -> Unit,
    onTambah: () -> Unit,
    onUbah: (Int) -> Unit,
    onHapus: (Int) -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    AdminDataListScreen(
        title = "Data Karyawan",

        searchPlaceholder = "Cari nama atau NIK",

        addLabel = "Tambah Karyawan",

        dataList = uiState.daftarKaryawan.map { karyawan ->

            AdminDataListItem(
                id = karyawan.id,
                title = karyawan.nama,
                subtitle = "${karyawan.nik} | " +
                        (karyawan.namaJabatan ?: "Jabatan belum tersedia")
            )
        },

        isLoading = uiState.isLoading,
        message = uiState.message,
        actionSuccess = uiState.actionSuccess,

        deleteTitle = "Hapus data karyawan?",

        deleteMessage = { item ->
            "Data ${item.title} akan dihapus. " +
                    "Penghapusan dapat ditolak jika data sudah " +
                    "terkait dengan absensi atau pengajuan cuti."
        },

        onSearch = onSearch,
        onAdd = onTambah,
        onEdit = onUbah,
        onDelete = onHapus,
        onBack = onBack,
        onNavigate = onNavigate
    )
}

@Preview(showBackground = true)
@Composable
fun DaftarKaryawanPreview() {

    KaryawankuTheme {

        DaftarKaryawanScreen(
            uiState = MasterDataUiState(
                daftarKaryawan = listOf(
                    KaryawanData(
                        id = 1,
                        nik = "10001",
                        nama = "Alya Putri",
                        jabatanId = 1,
                        namaJabatan = "Staf Administrasi",
                        jenisKelamin = "P",
                        noHp = "081234567890",
                        alamat = "Yogyakarta",
                        tanggalMasuk = "2026-01-01"
                    )
                )
            ),
            onSearch = {},
            onTambah = {},
            onUbah = {},
            onHapus = {},
            onBack = {},
            onNavigate = {}
        )
    }
}