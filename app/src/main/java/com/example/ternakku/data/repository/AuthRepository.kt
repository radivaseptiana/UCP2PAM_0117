package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenStore
import com.example.ternakku.data.remote.AuthApi
import com.example.ternakku.data.remote.dto.LoginRequest
import com.example.ternakku.data.remote.dto.LoginUserDto
import com.example.ternakku.data.remote.dto.RegisterRequest
import com.example.ternakku.data.remote.dto.RegisterResponse
import org.json.JSONObject
import retrofit2.Response

class AuthRepository(private val authApi: AuthApi) {

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): RegisterResponse {
        val request = RegisterRequest(
            username = username.trim(),
            email = email.trim(),
            password = password
        )
        return authApi.register(request).requireBody("Registrasi gagal.")
    }

    suspend fun login(email: String, password: String): LoginUserDto {
        val request = LoginRequest(email = email.trim(), password = password)
        val result = authApi.login(request).requireBody("Login gagal.")

        val token = result.token
        check(!token.isNullOrBlank()) { "Token login tidak tersedia." }

        TokenStore.save(token)
        return result.user
    }

    fun logout() {
        TokenStore.clear()
    }
}

