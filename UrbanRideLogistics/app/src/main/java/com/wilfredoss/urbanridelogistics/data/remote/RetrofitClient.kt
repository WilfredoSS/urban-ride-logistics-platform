package com.wilfredoss.urbanridelogistics.data.remote

import android.content.Context
import com.wilfredoss.urbanridelogistics.data.local.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton que gestiona la instancia de Retrofit y los servicios de red.
 * Configura la base URL y los interceptores de logging.
 */
object RetrofitClient {

    private const val BASE_URL = "http://192.168.1.189:3001/"
    private var sessionManager: SessionManager? = null

    /**
     * Inicializa el cliente con el SessionManager para permitir el cierre
     * automático de sesión ante errores de autenticación (401).
     */
    fun init(context: Context) {
        sessionManager = SessionManager(context)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val authInterceptor = okhttp3.Interceptor { chain ->
        val response = chain.proceed(chain.request())
        if (response.code == 401) {
            // Si el servidor responde 401 (Unauthorized), invalidamos la sesión local.
            CoroutineScope(Dispatchers.IO).launch {
                sessionManager?.clearSession()
            }
        }
        response
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(authInterceptor)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApiService: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }

    val serviceApiService: ServiceApiService by lazy {
        retrofit.create(ServiceApiService::class.java)
    }
}