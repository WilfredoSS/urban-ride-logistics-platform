package com.wilfredoss.urbanridelogistics.domain.usecase

import com.wilfredoss.urbanridelogistics.data.remote.dto.PendingServicesListResponse
import com.wilfredoss.urbanridelogistics.data.remote.dto.ServiceResponse
import com.wilfredoss.urbanridelogistics.domain.repository.ServiceRepository
import retrofit2.Response

class GetPendingServicesUseCase(private val repository: ServiceRepository) {
    suspend operator fun invoke(token: String): Response<PendingServicesListResponse> {
        return repository.fetchPendingServices(token)
    }
}