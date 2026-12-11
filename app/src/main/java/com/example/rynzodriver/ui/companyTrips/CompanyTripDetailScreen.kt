package com.example.rynzodriver.ui.companyTrips

import android.content.Context
import android.content.Intent
import com.example.rynzodriver.ui.theme.UberBlack
import com.example.rynzodriver.ui.theme.UberBlue
import com.example.rynzodriver.ui.theme.UberDarkGrey
import com.example.rynzodriver.ui.theme.UberDivider
import com.example.rynzodriver.ui.theme.UberGreen
import com.example.rynzodriver.ui.theme.UberGrey
import com.example.rynzodriver.ui.theme.UberInk
import com.example.rynzodriver.ui.theme.UberRed
import com.example.rynzodriver.ui.theme.UberSurface
import com.example.rynzodriver.ui.theme.UberWhite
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rynzodriver.data.api.ApiService
import com.example.rynzodriver.data.dto.company.CompanyRunStartRequest
import com.example.rynzodriver.data.location.LocationService
import com.example.rynzodriver.data.location.LocationTrackingState
import com.example.rynzodriver.util.AnimatedDriverMarker
import com.example.rynzodriver.util.DEFAULT_MAP_CENTER
import com.example.rynzodriver.util.buildMapRoute
import com.example.rynzodriver.util.uberLightMapStyle
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CompanyTripDetailUiState(
    val isStarting: Boolean = false,
    val startedTripId: String? = null,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class CompanyTripDetailViewModel @Inject constructor(
    private val apiService: ApiService,
    private val dataStoreManager: com.example.rynzodriver.data.local.DataStoreManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompanyTripDetailUiState())
    val uiState: StateFlow<CompanyTripDetailUiState> = _uiState.asStateFlow()

    fun startCompanyRun(routeId: String, vehicleId: String) {
        if (routeId.isBlank() || vehicleId.isBlank()) {
            _uiState.update {
                it.copy(
                    isStarting = false,
                    errorMessage = "Route or vehicle is missing."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isStarting = true, errorMessage = null, successMessage = null) }
            try {
                val response = apiService.startCompanyRun(
                    routeId = routeId,
                    request = CompanyRunStartRequest(vehicleId = vehicleId)
                )

                if (response.isSuccessful) {
                    val data = response.body()?.data
                    val startedTripId = data?.tripId?.takeIf { it.isNotBlank() }

                    if (startedTripId == null) {
                        _uiState.update {
                            it.copy(
                                isStarting = false,
                                errorMessage = "Trip started, but the server did not return tripId"
                            )
                        }
                        return@launch
                    }

                    dataStoreManager.saveActiveTrip(
                        tripId = startedTripId,
                        vehicleId = data?.vehicleId?.takeIf { it.isNotBlank() } ?: vehicleId
                    )

                    _uiState.update {
                        it.copy(
                            isStarting = false,
                            startedTripId = startedTripId,
                            successMessage = response.body()?.message ?: "Trip started successfully"
                        )
                    }
                } else {
                    val errorMessage = response.errorBody()?.string()
                        ?: response.message()
                        ?: "Unable to start company trip."
                    _uiState.update {
                        it.copy(
                            isStarting = false,
                            errorMessage = errorMessage
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isStarting = false,
                        errorMessage = e.message ?: "Something went wrong while starting the trip."
                    )
                }
            }
        }
    }
}

@Composable
fun CompanyTripDetailScreen(
    routeId: String,
    vehicleId: String,
    driverId: String = "",
    title: String = "Company trip",
    vehicleLabel: String = "Vehicle",
    stops: List<String> = emptyList(),
    tripId: String? = null,
    isActiveTrip: Boolean = false,
    onBack: () -> Unit,
    viewModel: CompanyTripDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val routeStops = stops.ifEmpty { listOf("Pickup stop", "Drop-off stop") }
    val mapRoute = remember(routeStops) { buildMapRoute(routeStops, DEFAULT_MAP_CENTER) }
    val points = mapRoute.points
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(points.firstOrNull() ?: DEFAULT_MAP_CENTER, 12f)
    }
    var mapReady by remember { mutableStateOf(false) }
    val locationState by LocationTrackingState.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(isActiveTrip, tripId, uiState.startedTripId, vehicleId) {
        val effectiveTripId = uiState.startedTripId ?: tripId
        if ((isActiveTrip || !uiState.startedTripId.isNullOrBlank()) && !effectiveTripId.isNullOrBlank() && vehicleId.isNotBlank()) {
            if (!LocationService.isRunning) {
                val intent = Intent(context, LocationService::class.java).apply {
                    action = LocationService.ACTION_START
                    putExtra(LocationService.EXTRA_VEHICLE_ID, vehicleId)
                    putExtra(LocationService.EXTRA_TRIP_ID, effectiveTripId)
                }
                context.startService(intent)
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(UberGrey)
    ) {
        val sheetMaxHeight = maxHeight * 0.56f

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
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
            onMapLoaded = { mapReady = true }
        ) {
            if (points.size > 1) {
                Polyline(points = points, color = UberBlack, width = 8f)
            }

            points.forEachIndexed { index, latLng ->
                Marker(
                    state = MarkerState(position = latLng),
                    title = when (index) {
                        0 -> "Pickup"
                        points.lastIndex -> "Drop-off"
                        else -> "Stop ${index + 1}"
                    },
                    snippet = routeStops.getOrNull(index) ?: "Stop",
                    icon = BitmapDescriptorFactory.defaultMarker(
                        when (index) {
                            0 -> BitmapDescriptorFactory.HUE_GREEN
                            points.lastIndex -> BitmapDescriptorFactory.HUE_RED
                            else -> BitmapDescriptorFactory.HUE_AZURE
                        }
                    )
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
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(16.dp)
                .shadow(4.dp, CircleShape)
                .size(42.dp),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = UberWhite,
                contentColor = UberBlack
            )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.size(20.dp)
            )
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

                    Text(
                        text = "COMPANY ROUTE",
                        color = UberBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = title,
                        color = UberInk,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(UberSurface, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = null,
                                tint = UberInk,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = vehicleLabel.ifBlank { vehicleId.ifBlank { "Vehicle" } },
                                color = UberInk,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (driverId.isNotBlank()) {
                            Surface(color = UberWhite, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = "Assigned",
                                    color = UberDarkGrey,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = UberDivider, thickness = 1.dp)
                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "ROUTE STOPS",
                        color = UberDarkGrey,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    routeStops.forEachIndexed { index, stopName ->
                        CompanyDetailStopRow(
                            stopName = stopName,
                            stopNumber = index + 1,
                            isLast = index == routeStops.lastIndex
                        )
                    }

                    uiState.errorMessage?.takeIf { it.isNotBlank() }?.let { errorMessage ->
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            color = UberRed.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage,
                                color = UberRed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    uiState.successMessage?.takeIf { it.isNotBlank() }?.let { successMessage ->
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            color = UberGreen.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = successMessage,
                                color = UberGreen,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }

                HorizontalDivider(color = UberDivider, thickness = 1.dp)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(UberWhite)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = { viewModel.startCompanyRun(routeId, vehicleId) },
                        enabled = !uiState.isStarting && !isActiveTrip,
                        shape = RoundedCornerShape(10.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UberBlack,
                            contentColor = UberWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (uiState.isStarting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = UberWhite,
                                trackColor = UberWhite.copy(alpha = 0.3f)
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            text = if (uiState.isStarting) "Starting trip..." else if (isActiveTrip) "Trip in progress" else "Start company trip",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        LaunchedEffect(points, mapReady) {
            if (!mapReady || points.isEmpty()) return@LaunchedEffect
            if (points.size == 1) {
                cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(points.first(), 15f))
            } else {
                val bounds = LatLngBounds.builder().apply { points.forEach(::include) }.build()
                cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(bounds, 120))
            }
        }
    }
}

@Composable
private fun CompanyDetailStopRow(
    stopName: String,
    stopNumber: Int,
    isLast: Boolean
) {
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
                    .background(
                        color = UberBlack,
                        shape = if (stopNumber == 1) CircleShape else RoundedCornerShape(2.dp)
                    )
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
                text = when {
                    stopNumber == 1 -> "PICKUP"
                    isLast -> "DROP-OFF"
                    else -> "STOP $stopNumber"
                },
                color = UberDarkGrey,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stopName,
                color = UberInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
