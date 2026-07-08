package com.wilfredoss.urbanridelogistics.presentation.auth

import com.wilfredoss.urbanridelogistics.data.remote.dto.UserDto

data class AuthState(
    val isLoading: Boolean = false,
    val token: String? = null,
    val user: UserDto? = null,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)