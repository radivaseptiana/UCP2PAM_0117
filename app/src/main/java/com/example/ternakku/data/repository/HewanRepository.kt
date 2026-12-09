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

