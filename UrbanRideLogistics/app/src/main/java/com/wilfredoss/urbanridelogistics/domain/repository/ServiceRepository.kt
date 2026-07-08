package com.wilfredoss.urbanridelogistics.domain.repository

import com.wilfredoss.urbanridelogistics.data.remote.dto.CreateServiceRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.MessageResponse
import com.wilfredoss.urbanridelogistics.data.remote.dto.PendingServicesListResponse
import com.wilfredoss.urbanridelogistics.data.remote.dto.ServiceResponse
import retrofit2.Response

interface ServiceRepository {
    suspend fun requestService(token: String, request: CreateServiceRequest): Response<MessageResponse>
    suspend fun fetchPendingServices(token: String): Response<PendingServicesListResponse>
    suspend fun takeService(token: String, serviceId: String): Response<MessageResponse>
}