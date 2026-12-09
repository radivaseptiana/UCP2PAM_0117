package com.example.ternakku.data.remote.dto

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterResponse(
    val message: String,
    val data: RegisteredAccountDto
)

data class RegisteredAccountDto(
    val id: String,
    val username: String,
    val email: String
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: LoginUserDto
)

data class LoginUserDto(
    val id: String,
    val username: String
)