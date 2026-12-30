package com.example.karyawanku.data.repository

import com.example.karyawanku.data.model.ApiResponse
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

object ApiRequest {

    // Menangani API yang mengembalikan data
    suspend fun <T : Any> execute(
        request: suspend () -> Response<ApiResponse<T>>
    ): AuthResult<T> {
        return handleRequest(request) { body ->
            body.data
        }
    }

    // Menangani API yang tidak mengembalikan data
    suspend fun executeUnit(
        request: suspend () -> Response<ApiResponse<Any>>
    ): AuthResult<Unit> {
        return handleRequest(request) {
            Unit
        }
    }

    // Menangani respons API
    private suspend fun <T : Any, R : Any> handleRequest(
        request: suspend () -> Response<ApiResponse<T>>,
        transform: (ApiResponse<T>) -> R?
    ): AuthResult<R> {

        return try {
            val response = request()
            val body = response.body()

            if (response.isSuccessful && body?.success == true) {

                val result = transform(body)

                if (result != null) {
                    AuthResult.Success(
                        result,
                        body.message.orEmpty()
                    )
                } else {
                    AuthResult.Error(
                        "Data tidak tersedia"
                    )
                }

            } else {

                val errorBody = runCatching {
                    Gson().fromJson(
                        response.errorBody()?.string(),
                        ApiResponse::class.java
                    )
                }.getOrNull()

                AuthResult.Error(
                    message = errorBody?.message
                        ?: body?.message
                        ?: "Permintaan gagal",
                    errors = errorBody?.errors
                        ?: body?.errors.orEmpty(),
                    statusCode = response.code()
                )
            }

        } catch (error: CancellationException) {
            throw error

        } catch (error: IOException) {
            AuthResult.Error("Periksa koneksi ke server")

        } catch (error: Exception) {
            AuthResult.Error("Terjadi kesalahan pada aplikasi")
        }
    }
}