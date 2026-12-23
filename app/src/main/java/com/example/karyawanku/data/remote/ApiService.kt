package com.example.karyawanku.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET

interface ApiService {

    @GET("health")
    suspend fun health(): Response<ResponseBody>

}