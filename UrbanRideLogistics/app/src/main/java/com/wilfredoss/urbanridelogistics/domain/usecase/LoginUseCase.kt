package com.wilfredoss.urbanridelogistics.domain.usecase

import com.wilfredoss.urbanridelogistics.data.remote.dto.LoginResponse
import com.wilfredoss.urbanridelogistics.domain.repository.AuthRepository
import retrofit2.Response

class LoginUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Response<LoginResponse> {
        return repository.loginUser(email, password)
    }
}