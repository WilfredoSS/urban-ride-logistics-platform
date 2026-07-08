package com.wilfredoss.urbanridelogistics.domain.repository

import com.wilfredoss.urbanridelogistics.data.remote.dto.LoginResponse
import retrofit2.Response

interface AuthRepository {
    suspend fun loginUser(email: String, password: String): Response<LoginResponse>
}