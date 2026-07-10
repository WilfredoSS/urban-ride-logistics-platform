package com.wilfredoss.urbanridelogistics.data.remote

import com.wilfredoss.urbanridelogistics.data.remote.dto.CreateServiceRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.MessageResponse
import com.wilfredoss.urbanridelogistics.data.remote.dto.PendingServicesListResponse
import com.wilfredoss.urbanridelogistics.data.remote.dto.ServiceResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Interfaz de Retrofit para los servicios de logística.
 * Define los endpoints para la gestión de solicitudes y asignaciones.
 */
interface ServiceApiService {

    @POST("api/v1/services/request")
    suspend fun createService(
        @Header("Authorization") token: String,
        @Body request: CreateServiceRequest
    ): Response<MessageResponse>

    @GET("api/v1/services/pending")
    suspend fun getPendingServices(
        @Header("Authorization") token: String
    ): Response<PendingServicesListResponse>

    @PATCH("api/v1/services/{serviceId}/accept")
    suspend fun acceptService(
        @Header("Authorization") token: String,
        @Path("serviceId") serviceId: String
    ): Response<MessageResponse>
}