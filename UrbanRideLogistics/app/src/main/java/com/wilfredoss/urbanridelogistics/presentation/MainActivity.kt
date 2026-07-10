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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wilfredoss.urbanridelogistics.data.remote.RetrofitClient
import com.wilfredoss.urbanridelogistics.presentation.auth.AuthViewModel
import com.wilfredoss.urbanridelogistics.presentation.auth.LoginScreen
import com.wilfredoss.urbanridelogistics.presentation.auth.RegisterScreen
import com.wilfredoss.urbanridelogistics.presentation.services.CustomerRequestScreen
import com.wilfredoss.urbanridelogistics.presentation.services.DriverDashboardScreen
import com.wilfredoss.urbanridelogistics.ui.theme.UrbanRideLogisticsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicialización de componentes globales.
        RetrofitClient.init(applicationContext)
        org.osmdroid.config.Configuration.getInstance().userAgentValue = packageName

        setContent {
            UrbanRideLogisticsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val authViewModel: AuthViewModel = viewModel()
                    val authState by authViewModel.state
                    var currentAuthScreen by remember { mutableStateOf("login") }

                    if (!authState.isSuccess) {
                        // Estado no autenticado: Alternancia entre Login y Registro.
                        when (currentAuthScreen) {
                            "login" -> LoginScreen(
                                viewModel = authViewModel,
                                onLoginSuccess = { },
                                onNavigateToRegister = { currentAuthScreen = "register" }
                            )
                            "register" -> RegisterScreen(
                                viewModel = authViewModel,
                                onNavigateToLogin = { currentAuthScreen = "login" }
                            )
                        }
                    } else {
                        val token = authState.token ?: ""
                        val userRole = authState.user?.role ?: ""

                        // Enrutamiento basado en roles tras una autenticación exitosa.
                        when (userRole.uppercase()) {
                            "CLIENTE" -> {
                                CustomerRequestScreen(
                                    token = token,
                                    onLogout = { authViewModel.logout() }
                                )
                            }
                            "CONDUCTOR", "DRIVER" -> {
                                DriverDashboardScreen(
                                    token = token,
                                    authViewModel = authViewModel
                                )
                            }
                            else -> {
                                CustomerRequestScreen(
                                    token = token,
                                    onLogout = { authViewModel.logout() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}