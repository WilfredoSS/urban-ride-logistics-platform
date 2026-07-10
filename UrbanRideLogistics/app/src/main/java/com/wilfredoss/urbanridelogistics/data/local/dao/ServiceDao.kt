package com.wilfredoss.urbanridelogistics.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.wilfredoss.urbanridelogistics.data.local.entities.ServiceEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) para la tabla de historial de servicios.
 * Define las consultas locales para persistir los viajes aceptados.
 */
@Dao
interface ServiceDao {
    @Query("SELECT * FROM services_history ORDER BY createdAt DESC")
    fun getAllServices(): Flow<List<ServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceEntity)

    @Query("DELETE FROM services_history")
    suspend fun clearHistory()
}
