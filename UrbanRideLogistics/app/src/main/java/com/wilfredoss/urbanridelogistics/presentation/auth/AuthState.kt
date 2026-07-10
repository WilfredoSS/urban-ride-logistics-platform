package com.wilfredoss.urbanridelogistics.presentation.auth

import com.wilfredoss.urbanridelogistics.data.remote.dto.UserDto

/**
 * Representa el estado de la autenticación en la interfaz de usuario.
 */
data class AuthState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val token: String? = null,
    val user: UserDto? = null,
    val errorMessage: String? = null,
    val isRegisterSuccess: Boolean = false // Flag de control para navegación post-registro
)
