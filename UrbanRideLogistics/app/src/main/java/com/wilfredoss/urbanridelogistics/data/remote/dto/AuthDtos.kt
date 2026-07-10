package com.wilfredoss.urbanridelogistics.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Objetos de Transferencia de Datos (DTO) para la autenticación.
 */
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class UserDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String
)

data class LoginResponse(
    @SerializedName("message") val message: String,
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: UserDto
)

// El payload que viaja hacia Node.js
data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("role_id") val roleId: Int // Mapeo directo al entero del backend
)

// La respuesta exitosa (Código HTTP 201) de tu controlador
data class RegisterDataResponse(
    @SerializedName("userId") val userId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("role_id") val roleId: Int
)

data class RegisterResponse(
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: RegisterDataResponse?
)
