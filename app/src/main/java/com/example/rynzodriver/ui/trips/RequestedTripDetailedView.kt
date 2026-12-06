package com.example.rynzodriver.ui.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.rynzodriver.domain.model.trips.Stop
import com.example.rynzodriver.domain.model.trips.StopType
import com.example.rynzodriver.domain.model.trips.TripDetail
import com.example.rynzodriver.data.location.LocationTrackingState
import com.example.rynzodriver.ui.theme.UberBlack
import com.example.rynzodriver.ui.theme.UberBlue
import com.example.rynzodriver.ui.theme.UberDarkGrey
import com.example.rynzodriver.ui.theme.UberDivider
import com.example.rynzodriver.ui.theme.UberInk
import com.example.rynzodriver.ui.theme.UberSurface
import com.example.rynzodriver.ui.theme.UberWhite
import com.example.rynzodriver.util.AnimatedDriverMarker
import com.example.rynzodriver.util.DEFAULT_MAP_CENTER
import com.example.rynzodriver.util.uberLightMapStyle
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun RequestedTripDetailScreen(
    tripId: String,
    viewModel: TripRequestsViewModel = hiltViewModel(),
    onDismiss: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(tripId) {
        viewModel.fetchTripDetails(tripId)
    }

    val tripDetail = uiState.selectedTripDetail
    val isLoading = uiState.isDetailLoading
    val error = uiState.detailError
    val isApproving = uiState.isAccepting

    if (tripDetail == null && !isLoading && error == null) return

    val handleApprove = {
        viewModel.acceptTripRequest(tripId, onSuccess = onApprove)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UberWhite)
    ) {
        when {
            isLoading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = UberBlack,
                trackColor = UberSurface,
                strokeWidth = 3.dp
            )

            error != null -> ErrorState(
                message = error,
                onDismiss = onDismiss,
                modifier = Modifier.align(Alignment.Center)
            )

            tripDetail != null -> TripContent(
                trip = tripDetail,
                onDismiss = onDismiss,
                onApprove = handleApprove,
                onReject = onReject,
                isApproving = isApproving
            )
        }
    }
}

@Composable
private fun ErrorState(message: String, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            color = UberInk,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(10.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = UberBlack, contentColor = UberWhite)
        ) {
            Text("Close", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TripContent(
    trip: TripDetail,
    onDismiss: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    isApproving: Boolean = false
) {
    if (trip.stops.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(UberWhite),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No route data available",
                color = UberDarkGrey,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
        return
    }

    val points = remember(trip) { trip.stops.map { LatLng(it.latitude, it.longitude) } }
    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(points.firstOrNull() ?: DEFAULT_MAP_CENTER, 13f)
    }
    var mapLoaded by remember { mutableStateOf(false) }
    val locationState by LocationTrackingState.state.collectAsState()

    LaunchedEffect(mapLoaded, points) {
        if (!mapLoaded || points.isEmpty()) return@LaunchedEffect
        if (points.size == 1) {
            camera.animate(CameraUpdateFactory.newLatLngZoom(points.first(), 15f))
        } else {
            val bounds = LatLngBounds.builder().apply { points.forEach(::include) }.build()
            camera.animate(CameraUpdateFactory.newLatLngBounds(bounds, 100))
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val sheetMaxHeight = maxHeight * 0.56f

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camera,
            contentPadding = PaddingValues(top = 88.dp, bottom = sheetMaxHeight),
            properties = MapProperties(
                isMyLocationEnabled = false,
                mapStyleOptions = uberLightMapStyle()
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                compassEnabled = false,
                mapToolbarEnabled = false,
                myLocationButtonEnabled = false
            ),
            onMapLoaded = { mapLoaded = true }
        ) {
            if (points.size > 1) {
                Polyline(
                    points = points,
                    color = UberBlack,
                    width = 8f
                )
            }
            trip.stops.forEachIndexed { index, stop ->
                val markerColor = if (stop.type == StopType.PICKUP) {
                    BitmapDescriptorFactory.HUE_GREEN
                } else {
                    BitmapDescriptorFactory.HUE_RED
                }
                Marker(
                    state = MarkerState(position = points[index]),
                    title = stop.locationName,
                    snippet = if (stop.type == StopType.PICKUP) "Pickup" else "Drop-off",
                    icon = BitmapDescriptorFactory.defaultMarker(markerColor)
                )
            }

            if (locationState.hasLocation) {
                AnimatedDriverMarker(
                    position = locationState.currentLatLng,
                    heading = locationState.heading
                )
            }
        }

        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(16.dp)
                .shadow(4.dp, CircleShape)
                .size(42.dp),
            colors = IconButtonDefaults.iconButtonColors(containerColor = UberWhite, contentColor = UberBlack)
        ) {
            Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(20.dp))
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = sheetMaxHeight),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = UberWhite,
            shadowElevation = 14.dp
        ) {
            Column {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 10.dp, bottom = 14.dp)
                            .align(Alignment.CenterHorizontally)
                            .width(38.dp)
                            .height(4.dp)
                            .background(UberDivider, RoundedCornerShape(50))
                    )

                    TripHeader(trip = trip)

                    Spacer(Modifier.height(18.dp))

                    RouteSection(stops = trip.stops)

                    Spacer(Modifier.height(16.dp))

                    HorizontalDivider(color = UberDivider, thickness = 1.dp)

                    CustomerRow(trip = trip)

                    Spacer(Modifier.height(4.dp))
                }

                HorizontalDivider(color = UberDivider, thickness = 1.dp)
                ActionBar(
                    onApprove = onApprove,
                    onReject = onReject,
                    isApproving = isApproving
                )
            }
        }
    }
}

@Composable
private fun TripHeader(trip: TripDetail) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "TRIP REQUEST",
                color = UberBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = trip.tripType
                    ?.replace("_", " ")
                    ?.lowercase()
                    ?.replaceFirstChar { it.titlecase() }
                    ?: "Trip",
                color = UberInk,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(12.dp))
        Surface(color = UberSurface, shape = RoundedCornerShape(50)) {
            Text(
                text = trip.status
                    .replace("_", " ")
                    .lowercase()
                    .replaceFirstChar { it.titlecase() },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                color = UberInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun CustomerRow(trip: TripDetail) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = UberSurface, shape = CircleShape, modifier = Modifier.size(42.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = UberInk,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = trip.customerName ?: "Customer",
                color = UberInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = trip.customerPhone ?: "No contact",
                color = UberDarkGrey,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RouteSection(stops: List<Stop>) {
    var expanded by remember { mutableStateOf(false) }
    val collapsible = stops.size > 2
    val visibleStops = if (collapsible && !expanded) stops.take(2) else stops

    Column(modifier = Modifier.fillMaxWidth()) {
        visibleStops.forEachIndexed { index, stop ->
            StopRow(stop = stop, isLast = index == visibleStops.lastIndex)
        }

        if (collapsible) {
            TextButton(
                onClick = { expanded = !expanded },
                contentPadding = PaddingValues(start = 32.dp, top = 4.dp, bottom = 4.dp, end = 8.dp)
            ) {
                Text(
                    text = if (expanded) "Show less" else "${stops.size - 2} more stops",
                    color = UberBlue,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = UberBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun StopRow(stop: Stop, isLast: Boolean) {
    val isPickup = stop.type == StopType.PICKUP

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(20.dp)
                .fillMaxHeight()
        ) {
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(UberBlack, if (isPickup) CircleShape else RoundedCornerShape(2.dp))
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .padding(vertical = 2.dp)
                        .width(1.5.dp)
                        .weight(1f)
                        .background(UberBlack.copy(alpha = 0.22f))
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 16.dp)
        ) {
            Text(
                text = if (isPickup) "PICKUP" else "DROP-OFF",
                color = UberDarkGrey,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stop.locationName,
                color = UberInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ActionBar(
    onApprove: () -> Unit,
    onReject: () -> Unit,
    isApproving: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(UberWhite)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onReject,
            enabled = !isApproving,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            shape = RoundedCornerShape(10.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = UberSurface, contentColor = UberInk)
        ) {
            Text("Reject", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        Button(
            onClick = onApprove,
            enabled = !isApproving,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            shape = RoundedCornerShape(10.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = UberBlack, contentColor = UberWhite)
        ) {
            if (isApproving) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = UberWhite,
                        trackColor = UberWhite.copy(alpha = 0.35f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Approving...", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Text("Approve", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
