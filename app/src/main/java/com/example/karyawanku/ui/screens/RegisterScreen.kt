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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.AuthUiState

@Composable
fun RegisterScreen(
    uiState: AuthUiState,
    onRegister: (String, String, String, String) -> Unit,
    onBackToLogin: () -> Unit
) {
    var nik by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBlue)
            .safeDrawingPadding()
    ) {

        // Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = BackgroundWhite
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToLogin,
                    enabled = !uiState.isLoading
                ) {
                    Text(
                        text = "‹",
                        fontSize = 30.sp,
                        color = TextDark
                    )
                }

                Text(
                    text = "Daftar Karyawan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        HorizontalDivider(color = BorderBlue)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            Text(
                text = "Buat akun Karyawan",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Gunakan NIK yang sudah terdaftar di perusahaan.",
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Input NIK
            RegisterInput(
                label = "NIK",
                placeholder = "Masukkan NIK",
                value = nik,
                onValueChange = {
                    nik = it.filter { char -> char.isDigit() }.take(20)
                },
                keyboardType = KeyboardType.Number,
                error = uiState.fieldErrors["nik"],
                enabled = !uiState.isLoading
            )

            // Input email
            RegisterInput(
                label = "Email",
                placeholder = "contoh@perusahaan.id",
                value = email,
                onValueChange = { email = it },
                keyboardType = KeyboardType.Email,
                error = uiState.fieldErrors["email"],
                enabled = !uiState.isLoading
            )

            // Input kata sandi
            RegisterInput(
                label = "Kata sandi",
                placeholder = "Minimal 8 karakter, huruf dan angka",
                value = password,
                onValueChange = { password = it },
                keyboardType = KeyboardType.Password,
                isPassword = true,
                error = uiState.fieldErrors["password"],
                enabled = !uiState.isLoading
            )

            // Konfirmasi kata sandi
            RegisterInput(
                label = "Konfirmasi kata sandi",
                placeholder = "Ulangi kata sandi",
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                keyboardType = KeyboardType.Password,
                isPassword = true,
                error = uiState.fieldErrors["confirmPassword"],
                enabled = !uiState.isLoading
            )

            // Pesan hasil registrasi
            if (uiState.message != null) {
                Text(
                    text = uiState.message.orEmpty(),
                    fontSize = 12.sp,
                    color = if (uiState.registrationSuccess)
                        SuccessGreen else ErrorRed
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Tombol daftar
            Button(
                onClick = {
                    onRegister(
                        nik,
                        email.trim(),
                        password,
                        confirmPassword
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !uiState.isLoading &&
                        !uiState.registrationSuccess,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = BackgroundWhite,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Daftar")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onBackToLogin,
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                ),
                enabled = !uiState.isLoading
            ) {
                Text("Kembali ke Login")
            }
        }
    }
}

// Komponen input registrasi
@Composable
private fun RegisterInput(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    error: String? = null,
    enabled: Boolean = true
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
                fontSize = 12.sp
            )
        },
        singleLine = true,
        enabled = enabled,
        isError = error != null,
        visualTransformation = if (isPassword)
            PasswordVisualTransformation()
        else
            VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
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
            color = ErrorRed,
            fontSize = 12.sp
        )
    }

    Spacer(modifier = Modifier.height(16.dp))
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    KaryawankuTheme {
        RegisterScreen(
            uiState = AuthUiState(),
            onRegister = { _, _, _, _ -> },
            onBackToLogin = {}
        )
    }
}