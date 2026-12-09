package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenStore
import com.example.ternakku.data.remote.HewanApi
import com.example.ternakku.data.remote.dto.HewanDto
import com.example.ternakku.data.remote.dto.HewanRequest
import retrofit2.Response

class HewanRepository(private val hewanApi: HewanApi) {

    suspend fun getAll(): List<HewanDto> {
        return hewanApi.getAll()
            .requireHewanBody("Gagal memuat daftar hewan.")
            .data
    }

    suspend fun getById(id: Int): HewanDto {
        return hewanApi.getById(id)
            .requireHewanBody("Gagal memuat detail hewan.")
            .data
    }

    suspend fun create(request: HewanRequest): HewanDto {
        return hewanApi.create(request)
            .requireHewanBody("Gagal menambahkan hewan.")
            .data
    }

    suspend fun update(id: Int, request: HewanRequest): HewanDto {
        return hewanApi.update(id, request)
            .requireHewanBody("Gagal mengubah data hewan.")
            .data
    }

    suspend fun delete(id: Int): String {
        return hewanApi.delete(id)
            .requireHewanBody("Gagal menghapus hewan.")
            .message
    }

    private fun <T : Any> Response<T>.requireHewanBody(
        fallbackMessage: String
    ): T {
        if (code() == 401 || code() == 403) {
            val activeToken = TokenStore.token.value
            val requestHeader = raw().request.header("Authorization")

            if (activeToken != null && requestHeader == "Bearer $activeToken") {
                TokenStore.clearIfCurrent(activeToken)
            }
        }

        return requireBody(fallbackMessage)
    }
}
