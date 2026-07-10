package com.wilfredoss.urbanridelogistics.data.repository

import com.wilfredoss.urbanridelogistics.data.local.dao.ServiceDao
import com.wilfredoss.urbanridelogistics.data.local.entities.toEntity
import com.wilfredoss.urbanridelogistics.data.local.entities.toResponse
import com.wilfredoss.urbanridelogistics.data.remote.ServiceApiService
import com.wilfredoss.urbanridelogistics.data.remote.dto.CreateServiceRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.MessageResponse
import com.wilfredoss.urbanridelogistics.data.remote.dto.PendingServicesListResponse
import com.wilfredoss.urbanridelogistics.data.remote.dto.ServiceResponse
import com.wilfredoss.urbanridelogistics.domain.repository.ServiceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.Response

/**
 * Implementación del repositorio de servicios.
 * Coordina la obtención de datos desde la API remota y la persistencia local opcional.
 */
class ServiceRepositoryImpl(
    private val apiService: ServiceApiService,
    private val serviceDao: ServiceDao? = null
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

    override fun getLocalHistory(): Flow<List<ServiceResponse>> {
        return serviceDao?.getAllServices()?.map { list ->
            list.map { it.toResponse() }
        } ?: kotlinx.coroutines.flow.flowOf(emptyList())
    }

    override suspend fun saveServiceLocally(service: ServiceResponse) {
        serviceDao?.insertService(service.toEntity())
    }
}
