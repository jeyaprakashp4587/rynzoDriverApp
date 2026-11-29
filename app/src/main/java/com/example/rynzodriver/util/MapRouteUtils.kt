package com.example.rynzodriver.util

import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions

val DEFAULT_MAP_CENTER = LatLng(13.0827, 80.2707)

private const val UBER_LIGHT_MAP_STYLE_JSON = """
[
  {"elementType":"geometry","stylers":[{"color":"#f5f5f5"}]},
  {"elementType":"labels.icon","stylers":[{"visibility":"off"}]},
  {"elementType":"labels.text.fill","stylers":[{"color":"#616161"}]},
  {"elementType":"labels.text.stroke","stylers":[{"color":"#f5f5f5"}]},
  {"featureType":"poi","stylers":[{"visibility":"off"}]},
  {"featureType":"transit","stylers":[{"visibility":"off"}]},
  {"featureType":"road","elementType":"geometry","stylers":[{"color":"#ffffff"}]},
  {"featureType":"road","elementType":"geometry.stroke","stylers":[{"color":"#e8e8e8"}]},
  {"featureType":"road.arterial","elementType":"labels.text.fill","stylers":[{"color":"#757575"}]},
  {"featureType":"road.highway","elementType":"geometry","stylers":[{"color":"#fff3c4"}]},
  {"featureType":"road.highway","elementType":"geometry.stroke","stylers":[{"color":"#f2e2a0"}]},
  {"featureType":"water","elementType":"geometry","stylers":[{"color":"#d4e8f7"}]},
  {"featureType":"landscape.natural","elementType":"geometry","stylers":[{"color":"#eef2ee"}]}
]
"""

fun uberLightMapStyle(): MapStyleOptions = MapStyleOptions(UBER_LIGHT_MAP_STYLE_JSON)

data class MapRoute(
    val points: List<LatLng>,
    val fallbackStops: List<String> = emptyList()
)

fun buildRoutePoints(
    stops: List<String>,
    center: LatLng = DEFAULT_MAP_CENTER
): List<LatLng> {
    val safeStops = if (stops.isEmpty()) {
        listOf("Pickup stop", "Drop-off stop")
    } else {
        stops
    }

    return safeStops.mapIndexed { index, _ ->
        val offset = index * 0.0035
        val lat = center.latitude + offset
        val lon = center.longitude + (if (index % 2 == 0) 0.003 else -0.003) * (index + 1)
        LatLng(lat, lon)
    }
}

fun buildMapRoute(
    stops: List<String>,
    center: LatLng = DEFAULT_MAP_CENTER
): MapRoute {
    val safeStops = if (stops.isEmpty()) {
        listOf("Pickup stop", "Drop-off stop")
    } else {
        stops
    }

    return MapRoute(
        points = buildRoutePoints(safeStops, center),
        fallbackStops = safeStops
    )
}
