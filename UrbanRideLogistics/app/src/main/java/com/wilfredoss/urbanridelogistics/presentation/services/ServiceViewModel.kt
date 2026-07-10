package com.wilfredoss.urbanridelogistics.presentation.services

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wilfredoss.urbanridelogistics.data.local.AppDatabase
import com.wilfredoss.urbanridelogistics.data.remote.RetrofitClient
import com.wilfredoss.urbanridelogistics.data.remote.dto.CreateServiceRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.ServiceResponse
import com.wilfredoss.urbanridelogistics.data.repository.ServiceRepositoryImpl
import com.wilfredoss.urbanridelogistics.domain.usecase.AcceptServiceUseCase
import com.wilfredoss.urbanridelogistics.domain.usecase.GetPendingServicesUseCase
import com.wilfredoss.urbanridelogistics.domain.usecase.RequestServiceUseCase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Representa el estado de los servicios logísticos en la UI.
 */
data class ServiceState(
    val isLoading: Boolean = false,
    val pendingServices: List<ServiceResponse> = emptyList(),
    val serviceHistory: List<ServiceResponse> = emptyList(),
    val successMessage: String? = null,
    val errorMessage: String? = null
)

/**
 * ServiceViewModel centraliza las operaciones de logística para Clientes y Conductores.
 * Coordina las llamadas a la API remota y la persistencia local en Room para el historial.
 */
class ServiceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = ServiceRepositoryImpl(RetrofitClient.serviceApiService, database.serviceDao)
    
    private val requestServiceUseCase = RequestServiceUseCase(repository)
    private val getPendingServicesUseCase = GetPendingServicesUseCase(repository)
    private val acceptServiceUseCase = AcceptServiceUseCase(repository)

    private val _state = mutableStateOf(ServiceState())
    val state: State<ServiceState> = _state

    init {
        loadLocalHistory()
    }

    private fun loadLocalHistory() {
        viewModelScope.launch {
            // Observamos la base de datos local como Fuente Única de Verdad (SSOT) para el historial.
            repository.getLocalHistory().collectLatest { history ->
                _state.value = _state.value.copy(serviceHistory = history)
            }
        }
    }

    fun requestService(token: String, request: CreateServiceRequest) {
        _state.value = _state.value.copy(isLoading = true, errorMessage = null, successMessage = null)
        viewModelScope.launch {
            try {
                val response = requestServiceUseCase(token, request)
                if (response.isSuccessful) {
                    _state.value = _state.value.copy(isLoading = false, successMessage = "¡Servicio solicitado correctamente!")
                } else {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = "Error del servidor al crear la solicitud.")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Error de red: No se pudo conectar.")
            }
        }
    }

    fun loadPendingServices(token: String) {
        _state.value = _state.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val response = getPendingServicesUseCase(token)
                if (response.isSuccessful && response.body() != null) {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        pendingServices = response.body()!!.services
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Error de red al sincronizar el feed.")
            }
        }
    }

    fun acceptService(token: String, serviceId: String) {
        viewModelScope.launch {
            try {
                val response = acceptServiceUseCase(token, serviceId)
                if (response.isSuccessful && response.body() != null) {
                    val acceptedService = response.body()?.service
                    acceptedService?.let { 
                        repository.saveServiceLocally(it)
                    }
                    loadPendingServices(token)
                } else {
                    _state.value = _state.value.copy(errorMessage = "No se pudo aceptar el servicio (posiblemente tomado por otro conductor).")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(errorMessage = "Error de red al aceptar servicio.")
            }
        }
    }
}
