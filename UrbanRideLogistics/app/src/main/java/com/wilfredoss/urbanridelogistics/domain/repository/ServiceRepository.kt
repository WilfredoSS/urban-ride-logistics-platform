package com.wilfredoss.urbanridelogistics.domain.repository

import com.wilfredoss.urbanridelogistics.data.remote.dto.CreateServiceRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.MessageResponse
import com.wilfredoss.urbanridelogistics.data.remote.dto.PendingServicesListResponse
import com.wilfredoss.urbanridelogistics.data.remote.dto.ServiceResponse
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

interface ServiceRepository {
    suspend fun requestService(token: String, request: CreateServiceRequest): Response<MessageResponse>
    suspend fun fetchPendingServices(token: String): Response<PendingServicesListResponse>
    suspend fun takeService(token: String, serviceId: String): Response<MessageResponse>

    // Operaciones de historial local.
    fun getLocalHistory(): Flow<List<ServiceResponse>>
    suspend fun saveServiceLocally(service: ServiceResponse)
}
