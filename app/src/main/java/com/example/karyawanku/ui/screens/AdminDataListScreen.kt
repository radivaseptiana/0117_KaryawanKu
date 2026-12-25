package com.example.karyawanku.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.karyawanku.ui.theme.*
import kotlinx.coroutines.delay

// Informasi yang ditampilkan pada kartu data
data class AdminDataListItem(
    val id: Int,
    val title: String,
    val subtitle: String
)

// Komponen daftar data Admin
@Composable
fun AdminDataListScreen(
    title: String,
    searchPlaceholder: String,
    addLabel: String,
    dataList: List<AdminDataListItem>,
    isLoading: Boolean,
    message: String?,
    actionSuccess: Boolean,
    deleteTitle: String,
    deleteMessage: (AdminDataListItem) -> String,
    onSearch: (String?) -> Unit,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit,
    maxSearchLength: Int = 50
) {

    var search by rememberSaveable {
        mutableStateOf("")
    }

    var selectedId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    // Pencarian data
    LaunchedEffect(search) {
        delay(350)

        onSearch(
            search.trim().takeIf {
                it.isNotEmpty()
            }
        )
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
                .padding(20.dp)
        ) {

            // Input pencarian
            OutlinedTextField(
                value = search,
                onValueChange = {
                    search = it.take(maxSearchLength)
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = searchPlaceholder,
                        fontSize = 13.sp
                    )
                },
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BackgroundWhite,
                    unfocusedContainerColor = BackgroundWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = BorderBlue
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tombol tambah
            Button(
                onClick = onAdd,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("+ $addLabel")
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Pesan hasil operasi
            if (message != null) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (actionSuccess)
                            SuccessBackground
                        else
                            ErrorBackground
                    )
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(12.dp),
                        color = if (actionSuccess)
                            SuccessGreen
                        else
                            ErrorRed,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {

                when {

                    isLoading -> {

                        CircularProgressIndicator(
                            modifier = Modifier.align(
                                Alignment.Center
                            )
                        )
                    }

                    dataList.isEmpty() -> {

                        Column(
                            modifier = Modifier.align(
                                Alignment.Center
                            ),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = if (search.isBlank())
                                    "Belum ada data"
                                else
                                    "Data tidak ditemukan",
                                color = TextSecondary
                            )

                            if (message != null && !actionSuccess) {
                                TextButton(
                                    onClick = {
                                        onSearch(
                                            search.trim().takeIf {
                                                it.isNotEmpty()
                                            }
                                        )
                                    }
                                ) {
                                    Text("Muat Ulang")
                                }
                            }
                        }
                    }

                    else -> {

                        LazyColumn(
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            items(
                                items = dataList,
                                key = { it.id }
                            ) { item ->

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        BorderBlue
                                    ),
                                    colors = CardDefaults.cardColors(
                                        containerColor = BackgroundWhite
                                    )
                                ) {

                                    Column(
                                        modifier = Modifier.padding(14.dp)
                                    ) {

                                        Text(
                                            text = item.title,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Spacer(
                                            modifier = Modifier.height(4.dp)
                                        )

                                        Text(
                                            text = item.subtitle,
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement =
                                                Arrangement.End
                                        ) {

                                            TextButton(
                                                onClick = {
                                                    onEdit(item.id)
                                                }
                                            ) {
                                                Text("Ubah")
                                            }

                                            TextButton(
                                                onClick = {
                                                    selectedId = item.id
                                                },
                                                colors =
                                                    ButtonDefaults.textButtonColors(
                                                        contentColor = ErrorRed
                                                    )
                                            ) {
                                                Text("Hapus")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Navigasi bawah Admin
        AdminBottomBar(
            selectedIndex = 1,
            onNavigate = { index ->
                if (!isLoading) {
                    onNavigate(index)
                }
            }
        )
    }

    // Dialog konfirmasi hapus
    val selectedItem = dataList.firstOrNull {
        it.id == selectedId
    }

    if (selectedItem != null) {

        AlertDialog(
            onDismissRequest = {
                selectedId = null
            },

            containerColor = BackgroundWhite,

            title = {
                Text(
                    text = deleteTitle,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Text(deleteMessage(selectedItem))
            },

            confirmButton = {

                Button(
                    onClick = {
                        selectedId = null
                        onDelete(selectedItem.id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorRed,
                        contentColor = BackgroundWhite
                    )
                ) {
                    Text("Hapus")
                }
            },

            dismissButton = {

                OutlinedButton(
                    onClick = {
                        selectedId = null
                    }
                ) {
                    Text("Kembali")
                }
            }
        )
    }
}