package com.example.karyawanku.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.karyawanku.data.model.JenisCutiData
import com.example.karyawanku.ui.theme.KaryawankuTheme
import com.example.karyawanku.ui.viewmodel.CutiUiState

@Composable
fun DaftarJenisCutiScreen(
    uiState: CutiUiState,
    onSearch: (String?) -> Unit,
    onTambah: () -> Unit,
    onUbah: (Int) -> Unit,
    onHapus: (Int) -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit
) {
    AdminDataListScreen(
        title = "Jenis Cuti",
        searchPlaceholder = "Cari nama jenis cuti",
        addLabel = "Tambah Jenis Cuti",

        dataList = uiState.jenisCuti.map { jenis ->
            AdminDataListItem(
                id = jenis.id,
                title = jenis.namaJenis,
                subtitle = "Maksimal ${jenis.maksHari} hari per pengajuan"
            )
        },

        isLoading = uiState.isLoading,
        message = uiState.message,
        actionSuccess = uiState.actionSuccess,

        deleteTitle = "Hapus jenis cuti?",

        deleteMessage = { jenis ->
            "Apakah Anda yakin ingin menghapus ${jenis.title}? " +
                    "Jenis cuti yang masih digunakan tidak dapat dihapus."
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
private fun DaftarJenisCutiPreview() {
    KaryawankuTheme {
        DaftarJenisCutiScreen(
            uiState = CutiUiState(
                jenisCuti = listOf(
                    JenisCutiData(1, "Cuti Tahunan", 12),
                    JenisCutiData(2, "Cuti Pribadi", 3)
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