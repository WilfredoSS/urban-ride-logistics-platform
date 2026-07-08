package com.wilfredoss.urbanridelogistics.presentation.services

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wilfredoss.urbanridelogistics.data.remote.dto.CreateServiceRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.LocationDto

@Composable
fun CustomerRequestScreen(
    token: String,
    viewModel: ServiceViewModel = viewModel()
) {
    val state by viewModel.state

    // Estados locales para simular las entradas del mapa/direcciones
    var originAddress by remember { mutableStateOf("Plaza Bolívar") }
    var destinationAddress by remember { mutableStateOf("Centro de Calabozo") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Solicitar Nuevo Servicio",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = originAddress,
            onValueChange = { originAddress = it },
            label = { Text("Dirección de Origen") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = destinationAddress,
            onValueChange = { destinationAddress = it },
            label = { Text("Dirección de Destino") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (state.isLoading) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    // Construimos la petición simulando coordenadas geográficas fijas para desarrollo
                    val request = CreateServiceRequest(
                        origin = LocationDto(originAddress, 8.9242, -67.4284),
                        destination = LocationDto(destinationAddress, 8.9300, -67.4200)
                    )
                    viewModel.requestService(token, request)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = originAddress.isNotBlank() && destinationAddress.isNotBlank()
            ) {
                Text("Confirmar y Enviar")
            }
        }

        // Feedback de éxito
        state.successMessage?.let { success ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = success, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyLarge)
        }

        // Feedback de error
        state.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = error, color = MaterialTheme.colorScheme.error)
        }
    }
}