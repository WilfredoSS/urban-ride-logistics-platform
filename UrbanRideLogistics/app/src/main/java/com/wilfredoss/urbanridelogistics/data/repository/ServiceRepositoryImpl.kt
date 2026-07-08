package com.wilfredoss.urbanridelogistics.data.repository

import com.wilfredoss.urbanridelogistics.data.remote.ServiceApiService
import com.wilfredoss.urbanridelogistics.data.remote.dto.CreateServiceRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.MessageResponse
import com.wilfredoss.urbanridelogistics.data.remote.dto.PendingServicesListResponse
import com.wilfredoss.urbanridelogistics.data.remote.dto.ServiceResponse
import com.wilfredoss.urbanridelogistics.domain.repository.ServiceRepository
import retrofit2.Response

class ServiceRepositoryImpl(
    private val apiService: ServiceApiService
) : ServiceRepository {

    override suspend fun requestService(token: String, request: CreateServiceRequest): Response<MessageResponse> {
        return apiService.createService("Bearer $token", request)
    }

    override suspend fun fetchPendingServices(token: String): Response<PendingServicesListResponse> {
        return apiService.getPendingServices("Bearer $token")
    }

    override suspend fun takeService(token: String, serviceId: String): Response<MessageResponse> {
        return apiService.acceptService("Bearer $token", serviceId)
    }
}