package com.wilfredoss.urbanridelogistics.domain.usecase

import com.wilfredoss.urbanridelogistics.data.remote.dto.MessageResponse
import com.wilfredoss.urbanridelogistics.domain.repository.ServiceRepository
import retrofit2.Response

/**
 * Caso de uso para que un conductor acepte una solicitud de servicio pendiente.
 */
class AcceptServiceUseCase(private val repository: ServiceRepository) {
    suspend operator fun invoke(token: String, serviceId: String): Response<MessageResponse> {
        return repository.takeService(token, serviceId)
    }
}