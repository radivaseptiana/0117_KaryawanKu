package com.example.karyawanku.data.remote

import com.example.karyawanku.data.local.SessionManager
import com.example.karyawanku.data.model.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:3000/api/"

    private val refreshLock = Any()

    private fun clientBuilder(): OkHttpClient.Builder {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
    }

    private fun createService(
        client: OkHttpClient
    ): ApiService {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // API tanpa access token
    val apiService: ApiService by lazy {
        createService(clientBuilder().build())
    }

    // API yang membutuhkan access token
    fun createAuthenticated(
        sessionManager: SessionManager
    ): ApiService {

        val client = clientBuilder()

            // Menambahkan Bearer Token otomatis
            .addInterceptor { chain ->

                val tokens = runBlocking {
                    sessionManager.getTokens()
                }

                val request = chain.request().newBuilder()

                if (!tokens.accessToken.isNullOrBlank()) {
                    request.header(
                        "Authorization",
                        "Bearer ${tokens.accessToken}"
                    )
                }

                chain.proceed(request.build())
            }

            // Memperbarui token ketika menerima HTTP 401
            .authenticator { _, response ->

                synchronized(refreshLock) {

                    runBlocking {

                        val tokens = sessionManager.getTokens()
                        val accessToken = tokens.accessToken
                        val refreshToken = tokens.refreshToken

                        val failedToken = response.request
                            .header("Authorization")

                        if (
                            accessToken.isNullOrBlank() ||
                            refreshToken.isNullOrBlank() ||
                            failedToken == null
                        ) {
                            return@runBlocking null
                        }

                        // Mencegah retry berkali-kali
                        val jumlahPercobaan = generateSequence(
                            response
                        ) {
                            it.priorResponse
                        }.count {
                            it.code == 401
                        }

                        if (jumlahPercobaan > 1) {

                            if (
                                failedToken == "Bearer $accessToken"
                            ) {
                                sessionManager.clearSession()
                            }

                            return@runBlocking null
                        }

                        // Jika token sudah diperbarui request lain
                        if (failedToken != "Bearer $accessToken") {
                            return@runBlocking response.request
                                .newBuilder()
                                .header(
                                    "Authorization",
                                    "Bearer $accessToken"
                                )
                                .build()
                        }

                        // Meminta token baru dari backend
                        val refreshResponse =
                            apiService.refreshToken(
                                RefreshTokenRequest(refreshToken)
                            )

                        val body = refreshResponse.body()
                        val newTokens = body?.data

                        // Memastikan sesi belum berubah
                        if (sessionManager.getTokens() != tokens) {
                            return@runBlocking null
                        }

                        if (
                            refreshResponse.isSuccessful &&
                            body?.success == true &&
                            newTokens != null
                        ) {

                            // Menyimpan token baru
                            sessionManager.saveTokens(
                                newTokens.accessToken,
                                newTokens.refreshToken
                            )

                            // Mengulangi request sebelumnya
                            response.request.newBuilder()
                                .header(
                                    "Authorization",
                                    "Bearer ${newTokens.accessToken}"
                                )
                                .build()

                        } else {

                            // Menghapus sesi jika token sudah tidak valid
                            if (
                                refreshResponse.code() in
                                listOf(400, 401, 403, 422)
                            ) {
                                sessionManager.clearSession()
                            }

                            null
                        }
                    }
                }
            }
            .build()

        return createService(client)
    }
}