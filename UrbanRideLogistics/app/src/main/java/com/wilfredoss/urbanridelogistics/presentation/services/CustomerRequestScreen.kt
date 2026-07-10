package com.wilfredoss.urbanridelogistics.presentation.services

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.wilfredoss.urbanridelogistics.data.remote.dto.CreateServiceRequest
import com.wilfredoss.urbanridelogistics.data.remote.dto.LocationDto
import com.wilfredoss.urbanridelogistics.presentation.components.OsmMapView
import org.osmdroid.util.GeoPoint

/**
 * Pantalla principal para clientes.
 * Permite la selección de trayectos mediante un mapa interactivo y la solicitud de servicios.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerRequestScreen(
    token: String,
    viewModel: ServiceViewModel = viewModel(),
    onLogout: () -> Unit
) {
    val state by viewModel.state
    val context = LocalContext.current
    
    var originPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var destinationPoint by remember { mutableStateOf<GeoPoint?>(null) }
    
    var originAddress by remember { mutableStateOf("") }
    var destinationAddress by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            getCurrentLocation(context) { point ->
                originPoint = point
                originAddress = "Mi ubicación actual"
            }
        }
    }

    // Verificación y solicitud de permisos de ubicación al inicio.
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            getCurrentLocation(context) { point ->
                originPoint = point
                originAddress = "Mi ubicación actual"
            }
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Solicitar Servicio", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar Sesión")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.5f)
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            ) {
                OsmMapView(
                    origin = originPoint,
                    destination = destinationPoint,
                    onPointSelected = { point ->
                        if (originPoint == null) {
                            originPoint = point
                            originAddress = "Punto de Origen Seleccionado"
                        } else if (destinationPoint == null) {
                            destinationPoint = point
                            destinationAddress = "Punto de Destino Seleccionado"
                        }
                    }
                )

                SmallFloatingActionButton(
                    onClick = {
                        originPoint = null
                        destinationPoint = null
                        originAddress = ""
                        destinationAddress = ""
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.5f)
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Detalles del Trayecto",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = originAddress,
                        onValueChange = { originAddress = it },
                        label = { Text("Origen") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = Color.Blue) },
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = destinationAddress,
                        onValueChange = { destinationAddress = it },
                        label = { Text("Destino") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Red) },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    } else {
                        Button(
                            onClick = {
                                val request = CreateServiceRequest(
                                    origin = LocationDto(
                                        originAddress,
                                        originPoint?.latitude ?: 0.0,
                                        originPoint?.longitude ?: 0.0
                                    ),
                                    destination = LocationDto(
                                        destinationAddress,
                                        destinationPoint?.latitude ?: 0.0,
                                        destinationPoint?.longitude ?: 0.0
                                    )
                                )
                                viewModel.requestService(token, request)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            enabled = originPoint != null && destinationPoint != null && originAddress.isNotBlank() && destinationAddress.isNotBlank(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Confirmar Pedido", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    // Mensajes de estado
                    state.successMessage?.let {
                        Text(it, color = Color(0xFF2E7D32), style = MaterialTheme.typography.bodySmall)
                    }
                    state.errorMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun getCurrentLocation(context: Context, onLocationReceived: (GeoPoint) -> Unit) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
        location?.let {
            onLocationReceived(GeoPoint(it.latitude, it.longitude))
        }
    }
}
