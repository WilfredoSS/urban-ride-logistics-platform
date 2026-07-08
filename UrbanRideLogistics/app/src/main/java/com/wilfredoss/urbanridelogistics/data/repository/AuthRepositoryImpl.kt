package com.wilfredoss.urbanridelogistics.data.repository

import com.wilfredoss.urbanridelogistics.data.remote.AuthApiService
import com.wilfredoss.urbanridelogistics.data.remote.dto.LoginRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.LoginResponse
import com.wilfredoss.urbanridelogistics.domain.repository.AuthRepository
import retrofit2.Response

class AuthRepositoryImpl(
    private val apiService: AuthApiService
) : AuthRepository {

    override suspend fun loginUser(email: String, password: String): Response<LoginResponse> {
        return apiService.login(LoginRequest(email, password))
    }
}