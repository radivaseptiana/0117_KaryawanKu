package com.example.karyawanku.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.karyawanku.data.local.SessionManager
import com.example.karyawanku.data.model.UserData
import com.example.karyawanku.data.repository.AuthRepository
import com.example.karyawanku.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// State untuk tampilan autentikasi
data class AuthUiState(
    val isLoading: Boolean = false,
    val user: UserData? = null,
    val message: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val registrationSuccess: Boolean = false,
    val logoutSuccess: Boolean = false
)

class AuthViewModel(application: Application) :
    AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)
    private val repository = AuthRepository(sessionManager)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Login
    fun login(email: String, password: String) {

        if (_uiState.value.isLoading) return

        if (email.isBlank() || password.isBlank()) {
            _uiState.update {
                it.copy(message = "Email dan password wajib diisi")
            }
            return
        }

        viewModelScope.launch {

            setLoading()

            when (val result = repository.login(
                email.trim(), password
            )) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = result.data.user,
                            message = result.message
                        )
                    }
                }

                is AuthResult.Error -> {
                    showError(result)
                }
            }
        }
    }

    // Registrasi
    fun register(
        nik: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {

        if (_uiState.value.isLoading) return

        if (nik.isBlank() || email.isBlank() ||
            password.isBlank() || confirmPassword.isBlank()
        ) {
            _uiState.update {
                it.copy(message = "Semua data wajib diisi")
            }
            return
        }

        if (password != confirmPassword) {
            _uiState.update {
                it.copy(message = "Konfirmasi password tidak cocok")
            }
            return
        }

        viewModelScope.launch {

            setLoading()

            when (val result = repository.register(
                nik.trim(),
                email.trim(),
                password,
                confirmPassword
            )) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registrationSuccess = true,
                            message = result.message
                        )
                    }
                }

                is AuthResult.Error -> {
                    showError(result)
                }
            }
        }
    }

    // Logout
    fun logout() {

        if (_uiState.value.isLoading) return

        viewModelScope.launch {

            setLoading()

            when (val result = repository.logout()) {
                is AuthResult.Success -> {
                    _uiState.value = AuthUiState(
                        logoutSuccess = true,
                        message = result.message
                    )
                }

                is AuthResult.Error -> {
                    showError(result)
                }
            }
        }
    }

    // Mengaktifkan loading
    private fun setLoading() {
        _uiState.update {
            it.copy(
                isLoading = true,
                message = null,
                fieldErrors = emptyMap(),
                registrationSuccess = false,
                logoutSuccess = false
            )
        }
    }

    // Menampilkan pesan kesalahan
    private fun showError(error: AuthResult.Error) {
        _uiState.update {
            it.copy(
                isLoading = false,
                message = error.message,
                fieldErrors = error.errors.associate {
                        field -> field.field to field.message
                }
            )
        }
    }

    // Membersihkan pesan
    fun clearMessage() {
        _uiState.update {
            it.copy(
                message = null,
                fieldErrors = emptyMap(),
                registrationSuccess = false,
                logoutSuccess = false
            )
        }
    }
}