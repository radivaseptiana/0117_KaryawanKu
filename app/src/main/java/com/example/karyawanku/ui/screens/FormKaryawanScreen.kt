package com.example.karyawanku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.karyawanku.data.model.JabatanData
import com.example.karyawanku.data.model.KaryawanRequest
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.MasterDataUiState

@Composable
fun FormKaryawanScreen(
    id: Int? = null,
    uiState: MasterDataUiState,
    onLoad: (Int?) -> Unit,
    onSave: (Int?, KaryawanRequest) -> Unit,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    val isEdit = id != null

    var nik by rememberSaveable(id) {
        mutableStateOf("")
    }

    var nama by rememberSaveable(id) {
        mutableStateOf("")
    }

    var jenisKelamin by rememberSaveable(id) {
        mutableStateOf("")
    }

    var jabatanId by rememberSaveable(id) {
        mutableIntStateOf(0)
    }

    var noHp by rememberSaveable(id) {
        mutableStateOf("")
    }

    var alamat by rememberSaveable(id) {
        mutableStateOf("")
    }

    var tanggalMasuk by rememberSaveable(id) {
        mutableStateOf("")
    }

    var initialized by rememberSaveable(id) {
        mutableStateOf(!isEdit)
    }

    // Mengambil data jabatan dan karyawan
    LaunchedEffect(id) {
        onLoad(id)
    }

    // Mengisi data lama saat mode ubah
    LaunchedEffect(uiState.detailKaryawan?.id, id) {

        val data = uiState.detailKaryawan

        if (
            data != null &&
            data.id == id &&
            !initialized
        ) {

            nik = data.nik
            nama = data.nama
            jenisKelamin = data.jenisKelamin
            jabatanId = data.jabatanId
            noHp = data.noHp.orEmpty()
            alamat = data.alamat.orEmpty()
            tanggalMasuk = data.tanggalMasuk.take(10)

            initialized = true
        }
    }

    // Kembali setelah berhasil disimpan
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
            "Ubah Karyawan"
        else
            "Tambah Karyawan",

        isLoading = uiState.isLoading,
        onBack = onBack,
        onNavigate = onNavigate
    ) {

        // NIK
        AdminFormField(
            label = "NIK",
            value = nik,
            onValueChange = {
                nik = it.filter { char ->
                    char in '0'..'9'
                }.take(20)
            },
            placeholder = "5 sampai 20 digit",
            keyboardType = KeyboardType.Number,
            enabled = enabled,
            error = uiState.fieldErrors["nik"]
        )

        // Nama lengkap
        AdminFormField(
            label = "Nama lengkap",
            value = nama,
            onValueChange = {
                nama = it.take(100)
            },
            placeholder = "Masukkan nama lengkap",
            enabled = enabled,
            error = uiState.fieldErrors["nama"]
        )

        // Jenis kelamin
        AdminDropdownField(
            label = "Jenis kelamin",
            placeholder = "Pilih jenis kelamin",
            selected = jenisKelamin,

            options = listOf(
                "L" to "Laki-laki",
                "P" to "Perempuan"
            ),

            onSelect = {
                jenisKelamin = it
            },

            enabled = enabled,
            error = uiState.fieldErrors["jenis_kelamin"]
        )

        // Pilihan jabatan dari database
        AdminDropdownField(
            label = "Jabatan",
            placeholder = "Pilih jabatan",
            selected = jabatanId.toString(),

            options = uiState.daftarJabatan.map { jabatan ->
                jabatan.id.toString() to jabatan.namaJabatan
            },

            onSelect = {
                jabatanId = it.toIntOrNull() ?: 0
            },

            enabled = enabled &&
                    uiState.daftarJabatan.isNotEmpty(),

            error = uiState.fieldErrors["jabatan_id"]
        )

        if (
            uiState.daftarJabatan.isEmpty() &&
            !uiState.isLoading &&
            uiState.message == null
        ) {

            Text(
                text = "Tambahkan jabatan terlebih dahulu",
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Nomor HP
        AdminFormField(
            label = "Nomor HP",
            value = noHp,
            onValueChange = {
                noHp = it.filter { char ->
                    char in '0'..'9'
                }.take(15)
            },
            placeholder = "Opsional",
            keyboardType = KeyboardType.Phone,
            enabled = enabled,
            error = uiState.fieldErrors["no_hp"]
        )

        // Alamat
        AdminFormField(
            label = "Alamat",
            value = alamat,
            onValueChange = {
                alamat = it
            },
            placeholder = "Opsional",
            enabled = enabled,
            error = uiState.fieldErrors["alamat"]
        )

        // Tanggal masuk
        TanggalPickerField(
            label = "Tanggal masuk",
            value = tanggalMasuk,
            onDateSelected = {
                tanggalMasuk = it
            },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        // Pesan kesalahan
        if (
            uiState.message != null &&
            !uiState.actionSuccess
        ) {

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = uiState.message.orEmpty(),
                color = ErrorRed,
                fontSize = 13.sp
            )

            if (
                uiState.daftarJabatan.isEmpty() ||
                !initialized
            ) {

                TextButton(
                    onClick = {
                        onLoad(id)
                    }
                ) {
                    Text("Muat Ulang")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Tombol simpan
        Button(
            onClick = {

                val request = KaryawanRequest(
                    nik = nik,
                    nama = nama,
                    jabatanId = jabatanId,
                    jenisKelamin = jenisKelamin,
                    noHp = noHp,
                    alamat = alamat,
                    tanggalMasuk = tanggalMasuk
                )

                onSave(id, request)
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),

            enabled = enabled &&
                    uiState.daftarJabatan.isNotEmpty(),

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
                        "Tambah Karyawan"
                )
            }
        }
    }
}

// Komponen dropdown untuk formulir Admin
@Composable
fun AdminDropdownField(
    label: String,
    placeholder: String,
    selected: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    enabled: Boolean = true,
    error: String? = null
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Text(
        text = label,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium
    )

    Spacer(modifier = Modifier.height(6.dp))

    Box {

        OutlinedButton(
            onClick = {
                expanded = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                1.dp,
                if (error != null)
                    ErrorRed else BorderBlue
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = BackgroundWhite,
                contentColor = TextDark
            )
        ) {

            Text(
                text = options.firstOrNull {
                    it.first == selected
                }?.second ?: placeholder,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Text("⌄")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {

            options.forEach { option ->

                DropdownMenuItem(
                    text = {
                        Text(option.second)
                    },
                    onClick = {
                        onSelect(option.first)
                        expanded = false
                    }
                )
            }
        }
    }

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
fun FormKaryawanScreenPreview() {

    KaryawankuTheme {

        FormKaryawanScreen(
            uiState = MasterDataUiState(
                daftarJabatan = listOf(
                    JabatanData(
                        id = 1,
                        namaJabatan = "Staf Administrasi"
                    )
                )
            ),

            onLoad = {},
            onSave = { _, _ -> },
            onBack = {},
            onSaved = {},
            onNavigate = {}
        )
    }
}