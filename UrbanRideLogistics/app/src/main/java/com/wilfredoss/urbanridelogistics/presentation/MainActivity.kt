package com.wilfredoss.urbanridelogistics.presentation

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wilfredoss.urbanridelogistics.presentation.auth.AuthViewModel
import com.wilfredoss.urbanridelogistics.presentation.auth.LoginScreen
import com.wilfredoss.urbanridelogistics.presentation.services.CustomerRequestScreen
import com.wilfredoss.urbanridelogistics.presentation.services.DriverDashboardScreen
import com.wilfredoss.urbanridelogistics.ui.theme.UrbanRideLogisticsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UrbanRideLogisticsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val authViewModel: AuthViewModel = viewModel()
                    val authState by authViewModel.state

                    // Control de flujo de pantallas basado en estados
                    if (!authState.isSuccess) {
                        // 1. Si no se ha autenticado, forzar pantalla de login
                        LoginScreen(viewModel = authViewModel, onLoginSuccess = { })
                    } else {
                        val token = authState.token ?: ""
                        val userRole = authState.user?.role ?: ""

                        // 2. Enrutamiento dinámico basado en el rol inyectado desde el JWT
                        when (userRole) {
                            "CLIENTE" -> {
                                CustomerRequestScreen(token = token)
                            }
                            "CONDUCTOR" -> {
                                DriverDashboardScreen(token = token)
                            }
                            else -> {
                                // Fallback por seguridad
                                LoginScreen(viewModel = authViewModel, onLoginSuccess = { })
                            }
                        }
                    }
                }
            }
        }
    }
}