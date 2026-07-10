package com.wilfredoss.urbanridelogistics.data.remote

import com.wilfredoss.urbanridelogistics.data.remote.dto.LoginRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.LoginResponse
import com.wilfredoss.urbanridelogistics.data.remote.dto.RegisterRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("api/v1/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // Nuevo: Endpoint para persistir usuarios en MySQL mediante Express
    @POST("api/v1/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>
}
