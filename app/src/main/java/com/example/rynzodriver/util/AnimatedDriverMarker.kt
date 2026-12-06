package com.example.rynzodriver.util

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState

@Composable
fun AnimatedDriverMarker(
    position: LatLng,
    heading: Float,
    title: String = "Your location",
    snippet: String = "Driver"
) {
    val markerState = remember { MarkerState(position = position) }

    LaunchedEffect(position) {
        val from = markerState.position
        val to = position
        if (from == to) return@LaunchedEffect

        Animatable(0f).animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900)
        ) { 
            markerState.position = LatLng(
                from.latitude + (to.latitude - from.latitude) * value,
                from.longitude + (to.longitude - from.longitude) * value
            )
        }
    }

    Marker(
        state = markerState,
        title = title,
        snippet = snippet,
        rotation = heading,
        flat = true,
        anchor = androidx.compose.ui.geometry.Offset(0.5f, 0.5f),
        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)
    )
}
