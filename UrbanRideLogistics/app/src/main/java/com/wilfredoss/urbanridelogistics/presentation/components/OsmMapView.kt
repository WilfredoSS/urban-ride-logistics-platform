package com.wilfredoss.urbanridelogistics.presentation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

/**
 * Componente de mapa basado en OpenStreetMap (osmdroid).
 * Permite la visualización de marcadores y la selección interactiva de puntos geográficos.
 */
@Composable
fun OsmMapView(
    modifier: Modifier = Modifier,
    origin: GeoPoint? = null,
    destination: GeoPoint? = null,
    onPointSelected: (GeoPoint) -> Unit = {},
    zoomLevel: Double = 15.0,
    centerPoint: GeoPoint? = null
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(zoomLevel)
                
                val startPoint = centerPoint ?: origin ?: GeoPoint(8.9242, -67.4284)
                controller.setCenter(startPoint)

                val receiver = object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                        onPointSelected(p)
                        return true
                    }
                    override fun longPressHelper(p: GeoPoint): Boolean = false
                }
                overlays.add(MapEventsOverlay(receiver))
            }
        },
        update = { mapView ->
            // Limpiamos marcadores previos para evitar duplicados durante la recomposición.
            mapView.overlays.removeIf { it is Marker }
            
            origin?.let {
                val marker = Marker(mapView).apply {
                    position = it
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = "Origen"
                    isDraggable = true
                    setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                        override fun onMarkerDrag(marker: Marker?) {}
                        override fun onMarkerDragEnd(marker: Marker?) {
                            marker?.position?.let { pos -> onPointSelected(pos) }
                        }
                        override fun onMarkerDragStart(marker: Marker?) {}
                    })
                }
                mapView.overlays.add(marker)
            }

            destination?.let {
                val marker = Marker(mapView).apply {
                    position = it
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = "Destino"
                }
                mapView.overlays.add(marker)
            }
            
            mapView.invalidate()
        }
    )
}
