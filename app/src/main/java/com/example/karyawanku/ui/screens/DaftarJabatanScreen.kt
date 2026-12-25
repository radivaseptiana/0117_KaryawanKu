package com.example.karyawanku.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.karyawanku.data.model.JabatanData
import com.example.karyawanku.ui.theme.KaryawankuTheme
import com.example.karyawanku.ui.viewmodel.MasterDataUiState

@Composable
fun DaftarJabatanScreen(
    uiState: MasterDataUiState,
    onSearch: (String?) -> Unit,
    onTambah: () -> Unit,
    onUbah: (Int) -> Unit,
    onHapus: (Int) -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    AdminDataListScreen(
        title = "Data Jabatan",
        searchPlaceholder = "Cari nama jabatan",
        addLabel = "Tambah Jabatan",

        dataList = uiState.daftarJabatan.map { jabatan ->

            AdminDataListItem(
                id = jabatan.id,
                title = jabatan.namaJabatan,
                subtitle = jabatan.deskripsi ?: "-"
            )
        },

        isLoading = uiState.isLoading,
        message = uiState.message,
        actionSuccess = uiState.actionSuccess,

        deleteTitle = "Hapus jabatan?",

        deleteMessage = { item ->
            "Jabatan ${item.title} akan dihapus. " +
                    "Jabatan yang masih digunakan karyawan " +
                    "tidak dapat dihapus."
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
fun DaftarJabatanPreview() {

    KaryawankuTheme {

        DaftarJabatanScreen(
            uiState = MasterDataUiState(
                daftarJabatan = listOf(
                    JabatanData(
                        id = 1,
                        namaJabatan = "Staf Administrasi",
                        deskripsi = "Administrasi dan pengarsipan"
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