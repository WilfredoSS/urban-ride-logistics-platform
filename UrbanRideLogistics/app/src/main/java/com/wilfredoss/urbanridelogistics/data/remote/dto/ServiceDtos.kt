package com.wilfredoss.urbanridelogistics.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Objetos de Transferencia de Datos (DTO) para los servicios de logística.
 * Mapean la respuesta JSON del servidor a objetos Kotlin.
 */
data class PendingServicesListResponse(
    @SerializedName("services") val services: List<ServiceResponse>
)

data class LocationDto(
    @SerializedName("address") val address: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)

data class CreateServiceRequest(
    @SerializedName("origin") val origin: LocationDto,
    @SerializedName("destination") val destination: LocationDto
)

data class ServiceResponse(
    @SerializedName("id") val id: String,
    @SerializedName("clientId") val clientId: Int,
    @SerializedName("driverId") val driverId: Int?,
    @SerializedName("origin") val origin: LocationDto,
    @SerializedName("destination") val destination: LocationDto,
    @SerializedName("status") val status: String,
    @SerializedName("createdAt") val createdAt: String
)

data class MessageResponse(
    @SerializedName("message") val message: String,
    @SerializedName("service") val service: ServiceResponse?
)