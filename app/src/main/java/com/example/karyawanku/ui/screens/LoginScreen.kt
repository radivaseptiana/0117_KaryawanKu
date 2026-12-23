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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.karyawanku.ui.theme.*
import com.example.karyawanku.ui.viewmodel.AuthUiState

@Composable
fun LoginScreen(
    uiState: AuthUiState,
    onLogin: (String, String) -> Unit,
    onRegisterClick: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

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
            Text(
                text = "KaryawanKu",
                modifier = Modifier.padding(16.dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        }

        HorizontalDivider(color = BorderBlue)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            // Logo kecil
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        LightBlue,
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓",
                    color = PrimaryBlue,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Masuk",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            Text(
                text = "Masuk dengan akun Karyawan atau Admin.",
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Input email
            Text(
                text = "Email",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("contoh@perusahaan.id")
                },
                singleLine = true,
                enabled = !uiState.isLoading,
                isError = uiState.fieldErrors.containsKey("email"),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BackgroundWhite,
                    unfocusedContainerColor = BackgroundWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = BorderBlue
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Input kata sandi
            Text(
                text = "Kata sandi",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Masukkan kata sandi")
                },
                singleLine = true,
                enabled = !uiState.isLoading,
                isError = uiState.fieldErrors.containsKey("password"),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BackgroundWhite,
                    unfocusedContainerColor = BackgroundWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = BorderBlue
                )
            )

            // Pesan kesalahan
            if (uiState.message != null && uiState.user == null) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = uiState.message.orEmpty(),
                    color = ErrorRed,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tombol masuk
            Button(
                onClick = {
                    onLogin(email.trim(), password)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = BackgroundWhite,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Masuk")
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Belum punya akun Karyawan?",
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                ),
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Tombol registrasi
            OutlinedButton(
                onClick = onRegisterClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = BackgroundWhite,
                    contentColor = PrimaryBlue
                )
            ) {
                Text("Daftar dengan NIK")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    KaryawankuTheme {
        LoginScreen(
            uiState = AuthUiState(),
            onLogin = { _, _ -> },
            onRegisterClick = {}
        )
    }
}