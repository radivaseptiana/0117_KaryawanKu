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
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

// Kondisi halaman autentikasi
data class AuthUiState(
    val isLoading: Boolean = false,
    val user: UserData? = null,
    val message: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val registrationSuccess: Boolean = false,
    val logoutSuccess: Boolean = false,
    val sessionChecked: Boolean = false
)

class AuthViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)
    private val repository = AuthRepository(sessionManager)

    private val _uiState = MutableStateFlow(AuthUiState())

    val uiState: StateFlow<AuthUiState> =
        _uiState.asStateFlow()

    init {
        // Memantau perubahan sesi pengguna
        viewModelScope.launch {
            sessionManager.tokens.collect { tokens ->

                if (
                    tokens.accessToken.isNullOrBlank() &&
                    _uiState.value.user != null &&
                    !_uiState.value.isLoading
                ) {
                    _uiState.value = AuthUiState(
                        sessionChecked = true,
                        logoutSuccess = true,
                        message = "Sesi berakhir. Silakan login kembali."
                    )
                }
            }
        }
    }

    // Memeriksa sesi pengguna
    fun checkSession() {
        if (_uiState.value.isLoading) return

        _uiState.value = AuthUiState(
            isLoading = true
        )

        viewModelScope.launch {

            when (val result = repository.getCurrentUser()) {

                is AuthResult.Success -> {
                    _uiState.value = AuthUiState(
                        user = result.data,
                        sessionChecked = true
                    )
                }

                is AuthResult.Error -> {
                    _uiState.value = AuthUiState(
                        sessionChecked = true,
                        message = if (result.statusCode == 401)
                            null else result.message
                    )
                }
            }
        }
    }

    // Login
    fun login(
        email: String,
        password: String
    ) {
        if (_uiState.value.isLoading) return

        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(
                message = "Email dan kata sandi wajib diisi"
            )
            return
        }

        setLoading()

        viewModelScope.launch {

            when (val result = repository.login(email, password)) {

                is AuthResult.Success -> {
                    _uiState.value = AuthUiState(
                        user = result.data.user,
                        message = result.message,
                        sessionChecked = true
                    )
                }

                is AuthResult.Error -> {
                    showError(result)
                }
            }
        }
    }

    // Registrasi Karyawan
    fun register(
        nik: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {
        if (_uiState.value.isLoading) return

        if (
            nik.isBlank() ||
            email.isBlank() ||
            password.isBlank() ||
            confirmPassword.isBlank()
        ) {
            _uiState.value = _uiState.value.copy(
                message = "Semua data wajib diisi"
            )
            return
        }

        if (password != confirmPassword) {
            _uiState.value = _uiState.value.copy(
                message = "Konfirmasi kata sandi tidak cocok"
            )
            return
        }

        setLoading()

        viewModelScope.launch {

            when (
                val result = repository.register(
                    nik,
                    email,
                    password,
                    confirmPassword
                )
            ) {

                is AuthResult.Success -> {
                    _uiState.value = AuthUiState(
                        registrationSuccess = true,
                        sessionChecked = true,
                        message = result.message
                    )
                }

                is AuthResult.Error -> {
                    showError(result)
                }
            }
        }
    }

    // Logout pengguna
    fun logout() {
        if (_uiState.value.isLoading) return

        setLoading()

        viewModelScope.launch {

            when (val result = repository.logout()) {

                is AuthResult.Success -> {
                    _uiState.value = AuthUiState(
                        logoutSuccess = true,
                        sessionChecked = true,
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
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            message = null,
            fieldErrors = emptyMap(),
            registrationSuccess = false,
            logoutSuccess = false
        )
    }

    // Menampilkan kesalahan
    private fun showError(
        error: AuthResult.Error
    ) {
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            message = error.message,
            fieldErrors = error.errors.associate {
                it.field to it.message
            }
        )
    }

    // Membersihkan pesan
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            message = null,
            fieldErrors = emptyMap(),
            registrationSuccess = false,
            logoutSuccess = false
        )
    }
}