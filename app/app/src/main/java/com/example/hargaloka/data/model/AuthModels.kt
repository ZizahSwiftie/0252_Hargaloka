package com.example.hargaloka.data.model

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    val refreshToken: String
)

data class UserDto(
    val id: Int,
    val name: String,
    val email: String,
    val created_at: String? = null
)

data class RegisterResponse(
    val message: String,
    val user: UserDto? = null
)

data class LoginResponse(
    val message: String,
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)

data class MeResponse(
    val user: UserDto
)

data class BasicMessageResponse(
    val message: String
)