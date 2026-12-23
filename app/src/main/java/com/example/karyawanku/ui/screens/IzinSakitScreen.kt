package com.example.karyawanku.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.AbsensiUiState

@Composable
fun IzinSakitScreen(
    tanggal: String,
    uiState: AbsensiUiState,
    onSubmit: (String, String) -> Unit,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onNavigate: (Int) -> Unit
) {

    var status by rememberSaveable {
        mutableStateOf("izin")
    }

    var keterangan by rememberSaveable {
        mutableStateOf("")
    }

    // Kembali ke dashboard jika berhasil disimpan
    LaunchedEffect(uiState.actionSuccess) {
        if (uiState.actionSuccess) {
            onSaved()
        }
    }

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
                    text = "Izin atau Sakit",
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

            Text(
                text = "Catat izin atau sakit",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = tanggal,
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Pilihan jenis ketidakhadiran
            Text(
                text = "Jenis ketidakhadiran",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                FilterChip(
                    selected = status == "izin",
                    onClick = {
                        status = "izin"
                    },
                    label = {
                        Text("Izin")
                    },
                    enabled = !uiState.isLoading,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = BackgroundWhite,
                        selectedContainerColor = LightBlue,
                        selectedLabelColor = PrimaryBlue
                    )
                )

                FilterChip(
                    selected = status == "sakit",
                    onClick = {
                        status = "sakit"
                    },
                    label = {
                        Text("Sakit")
                    },
                    enabled = !uiState.isLoading,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = BackgroundWhite,
                        selectedContainerColor = LightBlue,
                        selectedLabelColor = PrimaryBlue
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Input keterangan
            Text(
                text = "Keterangan",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = keterangan,
                onValueChange = {
                    if (it.length <= 255) {
                        keterangan = it
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 110.dp),
                placeholder = {
                    Text(
                        text = "Jelaskan alasan izin atau kondisi sakit",
                        fontSize = 13.sp
                    )
                },
                minLines = 4,
                maxLines = 6,
                enabled = !uiState.isLoading,
                isError = uiState.fieldErrors
                    .containsKey("keterangan"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BackgroundWhite,
                    unfocusedContainerColor = BackgroundWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = BorderBlue
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${keterangan.length}/255 karakter",
                fontSize = 12.sp,
                color = TextSecondary
            )

            // Pesan kesalahan
            if (
                uiState.message != null &&
                !uiState.actionSuccess
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = uiState.message.orEmpty(),
                    fontSize = 13.sp,
                    color = ErrorRed
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Tombol simpan
            Button(
                onClick = {
                    onSubmit(status, keterangan.trim())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !uiState.isLoading &&
                        keterangan.isNotBlank(),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = BackgroundWhite,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Simpan Keterangan")
                }
            }
        }

        // Navigasi bawah
        KaryawanBottomBar(
            selectedIndex = 0,
            onNavigate = { index ->
                if (!uiState.isLoading) {
                    onNavigate(index)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun IzinSakitScreenPreview() {
    KaryawankuTheme {
        IzinSakitScreen(
            tanggal = "Rabu, 23 Desember 2026",
            uiState = AbsensiUiState(),
            onSubmit = { _, _ -> },
            onBack = {},
            onSaved = {},
            onNavigate = {}
        )
    }
}