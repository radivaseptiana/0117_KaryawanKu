package com.example.karyawanku.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.karyawanku.data.model.JenisCutiData
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.CutiUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
fun FormCutiScreen(
    id: Int? = null,
    uiState: CutiUiState,
    onLoad: (Int?) -> Unit,
    onSave: (Int?, Int, String, String, String) -> Unit,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    val isEdit = id != null

    var jenisCutiId by rememberSaveable(id) {
        mutableIntStateOf(0)
    }

    var tanggalMulai by rememberSaveable(id) {
        mutableStateOf("")
    }

    var tanggalSelesai by rememberSaveable(id) {
        mutableStateOf("")
    }

    var alasan by rememberSaveable(id) {
        mutableStateOf("")
    }

    var initialized by rememberSaveable(id) {
        mutableStateOf(!isEdit)
    }

    // Mengambil data formulir
    LaunchedEffect(id) {
        onLoad(id)
    }

    // Mengisi formulir jika sedang mengubah cuti
    LaunchedEffect(uiState.detailCuti?.id, id) {

        val detail = uiState.detailCuti

        if (
            isEdit &&
            detail != null &&
            detail.id == id &&
            !initialized
        ) {
            jenisCutiId = detail.jenisCutiId
            tanggalMulai = detail.tanggalMulai
            tanggalSelesai = detail.tanggalSelesai
            alasan = detail.alasan
            initialized = true
        }
    }

    // Kembali setelah berhasil menyimpan
    LaunchedEffect(uiState.actionSuccess) {
        if (uiState.actionSuccess) {
            onSaved()
        }
    }

    val jenisTerpilih = uiState.jenisCuti.firstOrNull {
        it.id == jenisCutiId
    }

    val jumlahHari = hitungJumlahHari(
        tanggalMulai,
        tanggalSelesai
    )

    val enabled = !uiState.isLoading &&
            initialized &&
            !uiState.actionSuccess

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBlue)
            .safeDrawingPadding()
    ) {

        // Header
        Surface(color = BackgroundWhite) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = onBack,
                    enabled = !uiState.isLoading
                ) {
                    Text(
                        text = "‹",
                        fontSize = 30.sp
                    )
                }

                Text(
                    text = if (isEdit)
                        "Ubah Pengajuan"
                    else
                        "Ajukan Cuti",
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
                .padding(20.dp)
        ) {

            // Pilih jenis cuti
            JenisCutiDropdown(
                daftarJenis = uiState.jenisCuti,
                selectedId = jenisCutiId,
                onSelect = {
                    jenisCutiId = it
                },
                enabled = enabled
            )

            if (jenisTerpilih != null) {

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Maksimal ${jenisTerpilih.maksHari} hari per pengajuan",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Pilih tanggal cuti
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                TanggalPickerField(
                    label = "Tanggal mulai",
                    value = tanggalMulai,
                    onDateSelected = {
                        tanggalMulai = it
                    },
                    enabled = enabled,
                    modifier = Modifier.weight(1f)
                )

                TanggalPickerField(
                    label = "Tanggal selesai",
                    value = tanggalSelesai,
                    onDateSelected = {
                        tanggalSelesai = it
                    },
                    enabled = enabled,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Alasan cuti
            Text(
                text = "Alasan",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = alasan,
                onValueChange = {
                    alasan = it
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Tuliskan alasan pengajuan cuti",
                        fontSize = 13.sp
                    )
                },
                minLines = 4,
                maxLines = 6,
                enabled = enabled,
                isError = uiState.fieldErrors
                    .containsKey("alasan"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BackgroundWhite,
                    unfocusedContainerColor = BackgroundWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = BorderBlue
                )
            )

            // Menampilkan jumlah hari cuti
            if (jumlahHari != null) {

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Jumlah cuti: $jumlahHari hari",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }

            // Pesan kesalahan dari backend
            if (
                uiState.message != null &&
                !uiState.actionSuccess
            ) {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = uiState.message.orEmpty(),
                    color = ErrorRed,
                    fontSize = 13.sp
                )

                if (
                    uiState.jenisCuti.isEmpty() ||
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
                    onSave(
                        id,
                        jenisCutiId,
                        tanggalMulai,
                        tanggalSelesai,
                        alasan.trim()
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = enabled &&
                        uiState.jenisCuti.isNotEmpty(),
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
                            "Kirim Pengajuan"
                    )
                }
            }
        }

        // Navigasi bawah
        KaryawanBottomBar(
            selectedIndex = 2,
            onNavigate = { index ->
                if (!uiState.isLoading) {
                    onNavigate(index)
                }
            }
        )
    }
}

// Komponen dropdown jenis cuti
@Composable
private fun JenisCutiDropdown(
    daftarJenis: List<JenisCutiData>,
    selectedId: Int,
    onSelect: (Int) -> Unit,
    enabled: Boolean
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Column {

        Text(
            text = "Jenis cuti",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box {

            OutlinedButton(
                onClick = {
                    expanded = true
                },
                enabled = enabled && daftarJenis.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderBlue),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = BackgroundWhite,
                    contentColor = TextDark
                )
            ) {

                Text(
                    text = daftarJenis.firstOrNull {
                        it.id == selectedId
                    }?.namaJenis ?: "Pilih jenis cuti"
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

                daftarJenis.forEach { jenis ->

                    DropdownMenuItem(
                        text = {
                            Text(jenis.namaJenis)
                        },
                        onClick = {
                            onSelect(jenis.id)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

// Komponen pemilihan tanggal
@Composable
fun TanggalPickerField(
    label: String,
    value: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    val context = LocalContext.current

    Column(modifier = modifier) {

        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {

                val kalender = Calendar.getInstance(
                    TimeZone.getTimeZone("Asia/Jakarta")
                )

                if (value.isNotBlank()) {

                    runCatching {
                        val bagian = value.split("-")

                        kalender.set(
                            bagian[0].toInt(),
                            bagian[1].toInt() - 1,
                            bagian[2].toInt()
                        )
                    }
                }

                DatePickerDialog(
                    context,
                    { _, year, month, day ->

                        val tanggal = String.format(
                            Locale.US,
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            day
                        )

                        onDateSelected(tanggal)
                    },
                    kalender.get(Calendar.YEAR),
                    kalender.get(Calendar.MONTH),
                    kalender.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderBlue),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = BackgroundWhite,
                contentColor = TextDark
            ),
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {

            Text(
                text = if (value.isBlank())
                    "Pilih tanggal"
                else
                    formatTanggalCuti(value),
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Text("▣")
        }
    }
}

// Menghitung jumlah hari cuti
private fun hitungJumlahHari(
    tanggalMulai: String,
    tanggalSelesai: String
): Long? {

    if (
        tanggalMulai.isBlank() ||
        tanggalSelesai.isBlank()
    ) return null

    return runCatching {

        val format = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }

        val mulai = format.parse(tanggalMulai)
            ?: return@runCatching null

        val selesai = format.parse(tanggalSelesai)
            ?: return@runCatching null

        val jumlahHari =
            (selesai.time - mulai.time) / 86400000L + 1

        jumlahHari.takeIf {
            it > 0
        }

    }.getOrNull()
}

@Preview(showBackground = true)
@Composable
fun FormCutiScreenPreview() {
    KaryawankuTheme {
        FormCutiScreen(
            uiState = CutiUiState(
                jenisCuti = listOf(
                    JenisCutiData(
                        id = 1,
                        namaJenis = "Cuti Tahunan",
                        maksHari = 15
                    )
                )
            ),
            onLoad = {},
            onSave = { _, _, _, _, _ -> },
            onBack = {},
            onSaved = {},
            onNavigate = {}
        )
    }
}