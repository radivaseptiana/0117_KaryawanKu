package com.example.karyawanku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.MasterDataUiState

@Composable
fun FormJabatanScreen(
    id: Int? = null,
    uiState: MasterDataUiState,
    onLoad: (Int) -> Unit,
    onSave: (Int?, String, String?) -> Unit,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    val isEdit = id != null

    var namaJabatan by rememberSaveable(id) {
        mutableStateOf("")
    }

    var deskripsi by rememberSaveable(id) {
        mutableStateOf("")
    }

    var initialized by rememberSaveable(id) {
        mutableStateOf(!isEdit)
    }

    // Ambil data untuk form ubah
    LaunchedEffect(id) {

        if (id != null) {
            onLoad(id)
        }
    }

    // Isi data lama
    LaunchedEffect(uiState.detailJabatan?.id, id) {

        val data = uiState.detailJabatan

        if (
            data != null &&
            data.id == id &&
            !initialized
        ) {

            namaJabatan = data.namaJabatan
            deskripsi = data.deskripsi.orEmpty()
            initialized = true
        }
    }

    // Kembali setelah data berhasil disimpan
    LaunchedEffect(uiState.actionSuccess) {
        if (uiState.actionSuccess) {
            onSaved()
        }
    }

    val enabled = !uiState.isLoading &&
            initialized &&
            !uiState.actionSuccess

    AdminFormLayout(
        title = if (isEdit)
            "Ubah Jabatan"
        else
            "Tambah Jabatan",

        isLoading = uiState.isLoading,
        onBack = onBack,
        onNavigate = onNavigate
    ) {

        // Input nama jabatan
        AdminFormField(
            label = "Nama jabatan",
            value = namaJabatan,
            onValueChange = {
                namaJabatan = it.take(50)
            },
            placeholder = "Masukkan nama jabatan",
            enabled = enabled,
            error = uiState.fieldErrors["nama_jabatan"]
        )

        // Input deskripsi
        AdminFormField(
            label = "Deskripsi",
            value = deskripsi,
            onValueChange = {
                deskripsi = it.take(255)
            },
            placeholder = "Deskripsi singkat (opsional)",
            enabled = enabled,
            singleLine = false,
            error = uiState.fieldErrors["deskripsi"]
        )

        // Pesan kesalahan
        if (
            uiState.message != null &&
            !uiState.actionSuccess
        ) {
            Text(
                text = uiState.message.orEmpty(),
                color = ErrorRed,
                fontSize = 13.sp
            )

            if (!initialized && id != null) {
                TextButton(
                    onClick = {
                        onLoad(id)
                    }
                ) {
                    Text("Muat Ulang")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tombol simpan
        Button(
            onClick = {
                onSave(
                    id,
                    namaJabatan,
                    deskripsi
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = enabled,
            shape = RoundedCornerShape(12.dp)
        ) {

            if (uiState.isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = BackgroundWhite,
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    if (isEdit)
                        "Simpan Perubahan"
                    else
                        "Tambah Jabatan"
                )
            }
        }
    }
}

// Layout formulir Admin yang dapat digunakan kembali
@Composable
fun AdminFormLayout(
    title: String,
    isLoading: Boolean,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit,
    selectedIndex: Int = 1,
    content: @Composable ColumnScope.() -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBlue)
            .safeDrawingPadding()
    ) {

        Surface(color = BackgroundWhite) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = onBack,
                    enabled = !isLoading
                ) {
                    Text(
                        text = "‹",
                        fontSize = 30.sp
                    )
                }

                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        HorizontalDivider(color = BorderBlue)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            content = content
        )

        AdminBottomBar(
            selectedIndex = selectedIndex,
            onNavigate = { index ->
                if (!isLoading) {
                    onNavigate(index)
                }
            }
        )
    }
}

// Komponen input formulir Admin
@Composable
fun AdminFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    error: String? = null
) {

    Text(
        text = label,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium
    )

    Spacer(modifier = Modifier.height(6.dp))

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 13.sp
            )
        },
        enabled = enabled,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 4,
        maxLines = if (singleLine) 1 else 6,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        isError = error != null,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = BackgroundWhite,
            unfocusedContainerColor = BackgroundWhite,
            focusedBorderColor = PrimaryBlue,
            unfocusedBorderColor = BorderBlue
        )
    )

    if (error != null) {

        Text(
            text = error,
            fontSize = 12.sp,
            color = ErrorRed
        )
    }

    Spacer(modifier = Modifier.height(16.dp))
}

@Preview(showBackground = true)
@Composable
fun FormJabatanScreenPreview() {

    KaryawankuTheme {

        FormJabatanScreen(
            uiState = MasterDataUiState(),
            onLoad = {},
            onSave = { _, _, _ -> },
            onBack = {},
            onSaved = {},
            onNavigate = {}
        )
    }
}