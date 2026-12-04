package com.davenieljessondjiwandana.vp_alp_android.data.dto

import kotlinx.serialization.Serializable

// Body POST /api/auth/register
@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    val kabkotaDefault: String? = null,
)

// Body POST /api/auth/login
@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

@Serializable
data class LoginResponse(
    val accessToken: String,
)

// Respons register dan GET /api/auth/me
@Serializable
data class UserDto(
    val id: String,
    val nama: String,
    val email: String,
    val kabkotaDefault: String?,
)

// Bentuk error seragam dari backend: { "error": "pesan" }
@Serializable
data class ErrorResponseDto(
    val error: String,
)
