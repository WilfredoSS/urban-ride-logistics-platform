package com.wilfredoss.urbanridelogistics.domain.repository

import com.wilfredoss.urbanridelogistics.data.remote.dto.LoginResponse
import retrofit2.Response

/**
 * Contrato para el repositorio de autenticación.
 * Define las operaciones permitidas para la gestión de usuarios.
 */
interface AuthRepository {
    suspend fun loginUser(email: String, password: String): Response<LoginResponse>
}