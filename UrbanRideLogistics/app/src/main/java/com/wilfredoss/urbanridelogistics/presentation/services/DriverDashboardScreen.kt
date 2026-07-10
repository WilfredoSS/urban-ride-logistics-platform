package com.wilfredoss.urbanridelogistics.presentation.services

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wilfredoss.urbanridelogistics.data.remote.dto.ServiceResponse
import com.wilfredoss.urbanridelogistics.presentation.auth.AuthViewModel
import com.wilfredoss.urbanridelogistics.presentation.components.OsmMapView
import org.osmdroid.util.GeoPoint

/**
 * Panel principal para conductores.
 * Gestiona el feed de servicios pendientes y el historial local de viajes aceptados.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverDashboardScreen(
    token: String,
    viewModel: ServiceViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.state
    var selectedTab by remember { mutableIntStateOf(0) }
    var serviceToShowOnMap by remember { mutableStateOf<ServiceResponse?>(null) }

    // Sincronización automática de servicios pendientes al iniciar.
    LaunchedEffect(Unit) {
        viewModel.loadPendingServices(token)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel del Conductor", fontWeight = FontWeight.Bold) },
                actions = {
                    Button(
                        onClick = { authViewModel.logout() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Salir", style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.PendingActions, contentDescription = null) },
                    label = { Text("Pendientes") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("Historial") }
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (selectedTab == 0) {
                PendingServicesList(
                    state = state,
                    token = token,
                    viewModel = viewModel,
                    onShowMap = { serviceToShowOnMap = it }
                )
            } else {
                HistoryServicesList(
                    history = state.serviceHistory,
                    onShowMap = { serviceToShowOnMap = it }
                )
            }

            // Diálogo modal para la visualización de rutas en el mapa.
            serviceToShowOnMap?.let { service ->
                Dialog(onDismissRequest = { serviceToShowOnMap = null }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(450.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column {
                            Box(modifier = Modifier.weight(1f)) {
                                OsmMapView(
                                    origin = GeoPoint(service.origin.latitude, service.origin.longitude),
                                    destination = GeoPoint(service.destination.latitude, service.destination.longitude)
                                )
                            }
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Ruta del Servicio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("De: ${service.origin.address}", style = MaterialTheme.typography.bodySmall)
                                Text("A: ${service.destination.address}", style = MaterialTheme.typography.bodySmall)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(onClick = { serviceToShowOnMap = null }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Cerrar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PendingServicesList(
    state: ServiceState,
    token: String,
    viewModel: ServiceViewModel,
    onShowMap: (ServiceResponse) -> Unit
) {
    if (state.isLoading && state.pendingServices.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }

    if (state.pendingServices.isEmpty() && !state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "No hay servicios disponibles.", style = MaterialTheme.typography.bodyLarge)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(state.pendingServices) { service ->
            ServiceCard(
                service = service,
                onAccept = { viewModel.acceptService(token, service.id) },
                onShowMap = { onShowMap(service) },
                showAcceptButton = true
            )
        }
    }
}

@Composable
fun HistoryServicesList(
    history: List<ServiceResponse>,
    onShowMap: (ServiceResponse) -> Unit
) {
    if (history.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Aún no has aceptado servicios.", style = MaterialTheme.typography.bodyLarge)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(history) { service ->
            ServiceCard(
                service = service,
                onAccept = {},
                onShowMap = { onShowMap(service) },
                showAcceptButton = false
            )
        }
    }
}

@Composable
fun ServiceCard(
    service: ServiceResponse,
    onAccept: () -> Unit,
    onShowMap: () -> Unit,
    showAcceptButton: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📦 Órden: ${service.id.takeLast(6).uppercase()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onShowMap) {
                    Icon(Icons.Default.Map, contentDescription = "Ver en Mapa", tint = MaterialTheme.colorScheme.primary)
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp)
            
            Text(text = "📍 Origen: ${service.origin.address}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "🏁 Destino: ${service.destination.address}", style = MaterialTheme.typography.bodyMedium)
            
            if (showAcceptButton) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onAccept,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Aceptar Viaje")
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Completado",
                    color = Color(0xFF2E7D32),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}
