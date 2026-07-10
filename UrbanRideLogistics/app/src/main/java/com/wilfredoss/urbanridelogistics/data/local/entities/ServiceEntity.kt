package com.wilfredoss.urbanridelogistics.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wilfredoss.urbanridelogistics.data.remote.dto.ServiceResponse

@Entity(tableName = "services_history")
data class ServiceEntity(
    @PrimaryKey val id: String,
    val clientId: Int,
    val driverId: Int?,
    val originAddress: String,
    val originLat: Double,
    val originLon: Double,
    val destAddress: String,
    val destLat: Double,
    val destLon: Double,
    val status: String,
    val createdAt: String
)

/**
 * Mapeadores (Data Mappers) para transformar datos entre la capa de Red (DTO)
 * y la capa de Persistencia (Entity), manteniendo el desacoplamiento.
 */
fun ServiceResponse.toEntity() = ServiceEntity(
    id = id,
    clientId = clientId,
    driverId = driverId,
    originAddress = origin.address,
    originLat = origin.latitude,
    originLon = origin.longitude,
    destAddress = destination.address,
    destLat = destination.latitude,
    destLon = destination.longitude,
    status = status,
    createdAt = createdAt
)

fun ServiceEntity.toResponse() = com.wilfredoss.urbanridelogistics.data.remote.dto.ServiceResponse(
    id = id,
    clientId = clientId,
    driverId = driverId,
    origin = com.wilfredoss.urbanridelogistics.data.remote.dto.LocationDto(originAddress, originLat, originLon),
    destination = com.wilfredoss.urbanridelogistics.data.remote.dto.LocationDto(destAddress, destLat, destLon),
    status = status,
    createdAt = createdAt
)
