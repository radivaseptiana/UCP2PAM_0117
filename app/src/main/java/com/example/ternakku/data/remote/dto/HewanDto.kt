package com.example.ternakku.data.remote.dto

import com.google.gson.annotations.SerializedName

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val harga: Int,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val status: String = "tersedia"
)

data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    val harga: Int,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val status: String?
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<HewanDto>
)

data class HewanResponse(
    val success: Boolean,
    val message: String,
    val data: HewanDto
)

data class DeleteHewanResponse(
    val success: Boolean,
    val message: String
)