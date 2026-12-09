package com.example.ternakku.data.remote

import com.example.ternakku.data.remote.dto.DeleteHewanResponse
import com.example.ternakku.data.remote.dto.HewanListResponse
import com.example.ternakku.data.remote.dto.HewanRequest
import com.example.ternakku.data.remote.dto.HewanResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface HewanApi {

    @GET("hewan")
    suspend fun getAll(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getById(@Path("id") id: Int): Response<HewanResponse>

    @POST("hewan")
    suspend fun create(@Body request: HewanRequest): Response<HewanResponse>

    @PUT("hewan/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanResponse>

    @DELETE("hewan/{id}")
    suspend fun delete(@Path("id") id: Int): Response<DeleteHewanResponse>
}