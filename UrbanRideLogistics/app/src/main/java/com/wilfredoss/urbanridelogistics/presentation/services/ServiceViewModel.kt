package com.wilfredoss.urbanridelogistics.presentation.services

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wilfredoss.urbanridelogistics.data.remote.RetrofitClient
import com.wilfredoss.urbanridelogistics.data.remote.dto.CreateServiceRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.ServiceResponse
import com.wilfredoss.urbanridelogistics.data.repository.ServiceRepositoryImpl
import com.wilfredoss.urbanridelogistics.domain.usecase.AcceptServiceUseCase
import com.wilfredoss.urbanridelogistics.domain.usecase.GetPendingServicesUseCase
import com.wilfredoss.urbanridelogistics.domain.usecase.RequestServiceUseCase
import kotlinx.coroutines.launch

data class ServiceState(
    val isLoading: Boolean = false,
    val pendingServices: List<ServiceResponse> = emptyList(),
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class ServiceViewModel : ViewModel() {

    private val repository = ServiceRepositoryImpl(RetrofitClient.serviceApiService)
    private val requestServiceUseCase = RequestServiceUseCase(repository)
    private val getPendingServicesUseCase = GetPendingServicesUseCase(repository)
    private val acceptServiceUseCase = AcceptServiceUseCase(repository)

    private val _state = mutableStateOf(ServiceState())
    val state: State<ServiceState> = _state

    // Flujo del Cliente: Solicitar viaje
    fun requestService(token: String, request: CreateServiceRequest) {
        _state.value = _state.value.copy(isLoading = true, errorMessage = null, successMessage = null)
        viewModelScope.launch {
            try {
                val response = requestServiceUseCase(token, request)
                if (response.isSuccessful) {
                    _state.value = _state.value.copy(isLoading = false, successMessage = "¡Servicio solicitado correctamente en MongoDB!")
                } else {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = "Error del servidor al crear la solicitud.")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Error de red: No se pudo conectar.")
            }
        }
    }

    // Flujo del Conductor: Cargar feed de solicitudes PENDIENTES
    fun loadPendingServices(token: String) {
        _state.value = _state.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val response = getPendingServicesUseCase(token)
                if (response.isSuccessful && response.body() != null) {
                    // Extraemos la lista interna (.services) del objeto contenedor
                    _state.value = _state.value.copy(
                        isLoading = false,
                        pendingServices = response.body()!!.services // <-- Accedemos al array real
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Error de red al sincronizar el feed.")
            }
        }
    }

    // Flujo del Conductor: Aceptar orden de logística
    fun acceptService(token: String, serviceId: String) {
        viewModelScope.launch {
            try {
                val response = acceptServiceUseCase(token, serviceId)
                if (response.isSuccessful) {
                    // Refrescamos la lista de inmediato para remover el viaje tomado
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