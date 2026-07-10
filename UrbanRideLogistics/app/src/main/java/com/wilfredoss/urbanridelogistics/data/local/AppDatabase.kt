package com.wilfredoss.urbanridelogistics.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.wilfredoss.urbanridelogistics.data.local.dao.ServiceDao
import com.wilfredoss.urbanridelogistics.data.local.entities.ServiceEntity

/**
 * AppDatabase es el punto de acceso principal a la persistencia local con Room.
 * Implementa el patrón Singleton para asegurar una única instancia de la base de datos.
 */
@Database(entities = [ServiceEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract val serviceDao: ServiceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "urban_ride_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
