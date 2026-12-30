package com.example.karyawanku.data.repository

import com.example.karyawanku.data.local.SessionManager
import com.example.karyawanku.data.model.*
import com.example.karyawanku.data.remote.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

// Hasil proses autentikasi
sealed interface AuthResult<out T> {

    data class Success<T>(
        val data: T,
        val message: String
    ) : AuthResult<T>

    data class Error(
        val message: String,
        val errors: List<FieldError> = emptyList(),
        val statusCode: Int? = null
    ) : AuthResult<Nothing>
}

class AuthRepository(
    private val sessionManager: SessionManager
) {

    private val api = RetrofitClient.apiService

    private val authenticatedApi =
        RetrofitClient.createAuthenticated(sessionManager)

    // Login Admin dan Karyawan
    suspend fun login(
        email: String,
        password: String
    ): AuthResult<LoginData> {

        return execute(
            request = {
                api.login(LoginRequest(email, password))
            },
            onSuccess = { data ->
                sessionManager.saveTokens(
                    data.accessToken,
                    data.refreshToken
                )
            }
        )
    }

    // Registrasi Karyawan
    suspend fun register(
        nik: String,
        email: String,
        password: String,
        confirmPassword: String
    ): AuthResult<UserData> {

        return execute(
            request = {
                api.register(
                    RegisterRequest(
                        nik,
                        email,
                        password,
                        confirmPassword
                    )
                )
            }
        )
    }

    // Memeriksa sesi pengguna yang tersimpan
    suspend fun getCurrentUser(): AuthResult<UserData> {
        try {
            val tokens = sessionManager.getTokens()

            if (
                tokens.accessToken.isNullOrBlank() ||
                tokens.refreshToken.isNullOrBlank()
            ) {
                return AuthResult.Error(
                    message = "Silakan login terlebih dahulu",
                    statusCode = 401
                )
            }

            val result = execute(
                request = {
                    authenticatedApi.getMe()
                }
            )

            // Menangani kegagalan pemeriksaan sesi sementara
            if (
                result is AuthResult.Error &&
                result.statusCode == 401 &&
                !sessionManager.getTokens().refreshToken.isNullOrBlank()
            ) {
                return AuthResult.Error(
                    message = "Sesi belum dapat diperiksa. Silakan coba lagi."
                )
            }

            return result

        } catch (error: CancellationException) {
            throw error

        } catch (error: IOException) {
            return AuthResult.Error(
                message = "Periksa koneksi ke server"
            )

        } catch (error: Exception) {
            return AuthResult.Error(
                message = "Gagal memeriksa sesi pengguna"
            )
        }
    }

    // Logout pengguna
    suspend fun logout(): AuthResult<Unit> {
        return try {
            val refreshToken = sessionManager.getTokens().refreshToken

            if (refreshToken != null) {
                val response = api.logout(
                    RefreshTokenRequest(refreshToken)
                )

                if (
                    response.code() != 401 &&
                    (!response.isSuccessful ||
                            response.body()?.success != true)
                ) {
                    return readError(response)
                }
            }

            sessionManager.clearSession()

            AuthResult.Success(
                Unit,
                "Logout berhasil"
            )

        } catch (error: CancellationException) {
            throw error

        } catch (error: IOException) {
            AuthResult.Error("Periksa koneksi ke server")

        } catch (error: Exception) {
            AuthResult.Error("Terjadi kesalahan pada aplikasi")
        }
    }

    // Menangani response API
    private suspend fun <T : Any> execute(
        request: suspend () -> Response<ApiResponse<T>>,
        onSuccess: suspend (T) -> Unit = {}
    ): AuthResult<T> {

        return try {
            val response = request()
            val body = response.body()
            val data = body?.data

            if (
                response.isSuccessful &&
                body?.success == true &&
                data != null
            ) {
                onSuccess(data)
                AuthResult.Success(data, body.message.orEmpty())

            } else {
                readError(response)
            }

        } catch (error: CancellationException) {
            throw error

        } catch (error: IOException) {
            AuthResult.Error("Periksa koneksi ke server")

        } catch (error: Exception) {
            AuthResult.Error("Terjadi kesalahan pada aplikasi")
        }
    }

    // Membaca pesan error dari backend
    private fun readError(response: Response<*>): AuthResult.Error {

        val errorBody = runCatching {
            Gson().fromJson(
                response.errorBody()?.string(),
                ApiResponse::class.java
            )
        }.getOrNull()

        return AuthResult.Error(
            message = errorBody?.message ?: "Permintaan gagal",
            errors = errorBody?.errors.orEmpty(),
            statusCode = response.code()
        )
    }
}