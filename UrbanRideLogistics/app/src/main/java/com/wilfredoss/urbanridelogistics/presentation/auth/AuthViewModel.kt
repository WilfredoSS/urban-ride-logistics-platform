package com.wilfredoss.urbanridelogistics.presentation.auth

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wilfredoss.urbanridelogistics.data.remote.RetrofitClient
import com.wilfredoss.urbanridelogistics.data.repository.AuthRepositoryImpl
import com.wilfredoss.urbanridelogistics.domain.usecase.LoginUseCase
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    // Inicialización manual de dependencias para el portafolio (Clean Architecture)
    private val repository = AuthRepositoryImpl(RetrofitClient.authApiService)
    private val loginUseCase = LoginUseCase(repository)

    // Estado privado mutable y estado público expuesto de solo lectura
    private val _state = mutableStateOf(AuthState())
    val state: State<AuthState> = _state

    fun login(email: String, password: String) {
        // Cambiamos el estado a cargando y limpiamos errores previos
        _state.value = _state.value.copy(isLoading = true, errorMessage = null)

        // Lanzamos una coroutine en el hilo de ciclo de vida del ViewModel (segundo plano)
        viewModelScope.launch {
            try {
                val response = loginUseCase(email, password)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    _state.value = _state.value.copy(
                        isLoading = false,
                        token = body.token,
                        user = body.user,
                        isSuccess = true
                    )
                } else {
                    // Capturamos el error si el backend responde con un 401 o 400
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = "Credenciales incorrectas o error en el servidor."
                    )
                }
            } catch (e: Exception) {
                // Capturamos fallos de red (ej. si el backend está apagado o no hay internet)
                _state.value = _state.value.copy(
                    isLoading = false,
                    errorMessage = "No se pudo conectar al servidor. Verifica tu conexión."
                )
            }
        }
    }
}