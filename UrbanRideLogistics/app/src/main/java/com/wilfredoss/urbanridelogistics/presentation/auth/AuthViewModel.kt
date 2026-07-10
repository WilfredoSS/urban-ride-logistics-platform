package com.wilfredoss.urbanridelogistics.presentation.auth

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wilfredoss.urbanridelogistics.data.local.SessionManager
import com.wilfredoss.urbanridelogistics.data.remote.RetrofitClient
import com.wilfredoss.urbanridelogistics.data.remote.dto.LoginRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.RegisterRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.UserDto
import com.wilfredoss.urbanridelogistics.data.repository.AuthRepositoryImpl
import com.wilfredoss.urbanridelogistics.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * AuthViewModel gestiona el ciclo de vida de la autenticación y la persistencia de la sesión.
 * Hereda de AndroidViewModel para acceder de forma segura al contexto de la aplicación para SessionManager.
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.getApplicationContext())
    private val _state = mutableStateOf(AuthState())
    val state: State<AuthState> = _state

    init {
        observeSession()
    }

    /**
     * Observa los cambios en la sesión de forma reactiva.
     * Si el token desaparece (por logout o expiración), se actualiza el estado global.
     */
    private fun observeSession() {
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(
                sessionManager.token,
                sessionManager.userRole
            ) { token, role ->
                token to role
            }.collect { (token, role) ->
                if (!token.isNullOrBlank() && !role.isNullOrBlank()) {
                    _state.value = _state.value.copy(
                        isSuccess = true,
                        token = token,
                        user = _state.value.user ?: UserDto(id = 0, name = "Usuario", email = "", role = role)
                    )
                } else if (token.isNullOrBlank() && _state.value.isSuccess) {
                    _state.value = AuthState(isSuccess = false)
                }
            }
        }
    }

    fun login(email: String, password: String) {
        _state.value = AuthState(isLoading = true)
        viewModelScope.launch {
            try {
                val response = RetrofitClient.authApiService.login(LoginRequest(email, password))
                if (response.isSuccessful && response.body() != null) {
                    val authBody = response.body()!!

                    sessionManager.saveSession(
                        token = authBody.token,
                        role = authBody.user.role,
                        name = authBody.user.name
                    )

                    _state.value = AuthState(
                        isSuccess = true,
                        token = authBody.token,
                        user = authBody.user
                    )
                } else {
                    _state.value = AuthState(errorMessage = "Credenciales incorrectas")
                }
            } catch (e: Exception) {
                _state.value = AuthState(errorMessage = "Error de red: ${e.localizedMessage}")
            }
        }
    }

    fun register(name: String, email: String, password: String, roleId: Int) {
        _state.value = AuthState(isLoading = true)
        viewModelScope.launch {
            try {
                val response = RetrofitClient.authApiService.register(
                    RegisterRequest(name, email, password, roleId)
                )
                if (response.isSuccessful && response.body() != null) {
                    _state.value = AuthState(
                        isLoading = false,
                        isRegisterSuccess = true,
                        errorMessage = null
                    )
                } else {
                    _state.value = AuthState(errorMessage = "El correo ya existe o los datos son inválidos")
                }
            } catch (e: Exception) {
                _state.value = AuthState(errorMessage = "Error de red local: ${e.localizedMessage}")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
            _state.value = AuthState(isSuccess = false, token = null, user = null)
        }
    }

    fun clearErrors() {
        _state.value = _state.value.copy(errorMessage = null, isRegisterSuccess = false)
    }
}
