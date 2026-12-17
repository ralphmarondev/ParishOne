package com.ralphmarondev.registry.dto

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val id: Long,
    val accessToken: String,
    val refreshToken: String,
    val username: String,
    val role: String
)

data class RegisterRequest(
    val username: String,
    val password: String,
    val roleId: Long
)

data class RegisterResponse(
    val id: Long,
    val username: String,
    val role: String
)

data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)

data class ChangePasswordResponse(
    val message: String
)