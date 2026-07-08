package com.wilfredoss.urbanridelogistics.domain.usecase

import com.wilfredoss.urbanridelogistics.data.remote.dto.MessageResponse
import com.wilfredoss.urbanridelogistics.domain.repository.ServiceRepository
import retrofit2.Response

class AcceptServiceUseCase(private val repository: ServiceRepository) {
    suspend operator fun invoke(token: String, serviceId: String): Response<MessageResponse> {
        return repository.takeService(token, serviceId)
    }
}