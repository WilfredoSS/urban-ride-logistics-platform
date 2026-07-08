package com.wilfredoss.urbanridelogistics.domain.usecase

import com.wilfredoss.urbanridelogistics.data.remote.dto.CreateServiceRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.MessageResponse
import com.wilfredoss.urbanridelogistics.domain.repository.ServiceRepository
import retrofit2.Response

class RequestServiceUseCase(private val repository: ServiceRepository) {
    suspend operator fun invoke(token: String, request: CreateServiceRequest): Response<MessageResponse> {
        return repository.requestService(token, request)
    }
}