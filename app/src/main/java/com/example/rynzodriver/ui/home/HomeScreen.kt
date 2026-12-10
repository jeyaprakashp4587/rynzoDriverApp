package com.example.rynzodriver.ui.home

import android.content.Context
import android.content.Intent
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.rynzodriver.data.location.LocationService
import com.example.rynzodriver.data.location.LocationTrackingState
import com.example.rynzodriver.data.location.requestLocationSettingsResolution
import com.example.rynzodriver.ui.companyTrips.CompanyTripsSection
import com.example.rynzodriver.ui.navigation.Screen
import com.example.rynzodriver.ui.permissions.PermissionHandler
import com.example.rynzodriver.ui.theme.UberBlue
import com.example.rynzodriver.ui.theme.UberDarkGrey
import com.example.rynzodriver.ui.theme.UberDivider
import com.example.rynzodriver.ui.theme.UberGrey
import com.example.rynzodriver.ui.theme.UberInk
import com.example.rynzodriver.ui.theme.UberSurface
import com.example.rynzodriver.ui.theme.UberWhite
import com.example.rynzodriver.ui.trips.RequestedTripsSection
import com.example.rynzodriver.util.hasLocationPermission

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    PermissionHandler()

    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val locationState by LocationTrackingState.state.collectAsState()
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val locationSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { }

    LaunchedEffect(uiState.navigationEvent) {
        uiState.navigationEvent?.let { event ->
            when (event) {
                is HomeNavigationEvent.NavigateToCompanyTrip -> {
                    navController.navigate(
                        Screen.CompanyTripDetail.createRoute(
                            trip = event.trip,
                            tripId = uiState.activeTripId ?: event.trip.id,
                            isActive = true
                        )
                    )
                    viewModel.consumeNavigationEvent()
                }
                is HomeNavigationEvent.NavigateToGenericTrip -> {
                    navController.navigate(Screen.TripDetail.createRoute(event.tripId))
                    viewModel.consumeNavigationEvent()
                }
            }
        }
    }

    LaunchedEffect(
        uiState.isOnDuty,
        uiState.selectedVehicleId,
        uiState.activeTripId
    ) {
        if (uiState.isOnDuty) {
            val selectedVehicleId = uiState.selectedVehicleId
            if (selectedVehicleId.isNullOrBlank()) {
                viewModel.setOnDuty(false)
                stopLocationTracking(context)
                return@LaunchedEffect
            }

            if (!context.hasLocationPermission()) {
                viewModel.setOnDuty(false)
                stopLocationTracking(context)
                return@LaunchedEffect
            }

            val locationManager = context.getSystemService(LocationManager::class.java)
            val gpsEnabled = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
            val networkEnabled = locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
            if (!gpsEnabled && !networkEnabled) {
                viewModel.setOnDuty(false)
                stopLocationTracking(context)
                context.requestLocationSettingsResolution(locationSettingsLauncher)
                return@LaunchedEffect
            }
            startLocationTracking(context, selectedVehicleId, uiState.activeTripId)
        } else {
            stopLocationTracking(context)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(UberGrey)
                .verticalScroll(rememberScrollState())
        ) {
            TopSection(
                viewModel = viewModel,
                currentLocation = locationState.currentLocation,
                userName = "John Doe",
                onSelectVehicleClick = {
                    if (uiState.isTripActive) return@TopSection
                    viewModel.fetchDriverVehicles()
                    viewModel.openVehicleSheet()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            RequestedTripsSection(
                modifier = Modifier.fillMaxWidth(),
                onViewClick = { trip ->
                    navController.navigate(Screen.TripDetail.createRoute(trip.id))
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            CompanyTripsSection(
                trips = uiState.companyTrips,
                isLoading = uiState.isCompanyTripsLoading,
                error = uiState.companyTripsError,
                modifier = Modifier.fillMaxWidth(),
                onViewClick = { trip ->
                    navController.navigate(Screen.CompanyTripDetail.createRoute(trip))
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        if (uiState.isVehicleSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.dismissVehicleSheet() },
                sheetState = bottomSheetState,
                containerColor = UberWhite,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Select vehicle",
                        color = UberInk,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Choose the vehicle for your shift",
                        color = UberDarkGrey,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (uiState.vehicles.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No vehicles assigned to this driver",
                                color = UberDarkGrey,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        uiState.vehicles.forEach { vehicle ->
                            val isSelected = uiState.selectedVehicleId == vehicle.id
                            val vehicleLabel = listOfNotNull(
                                vehicle.vehicleModel,
                                vehicle.vehicleNumber
                            ).firstOrNull { it.isNotBlank() }
                                ?: "Vehicle ${vehicle.id.take(4)}"

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .clickable(enabled = !uiState.isTripActive) {
                                        viewModel.selectVehicle(vehicle)
                                    },
                                color = if (isSelected) UberBlue.copy(alpha = 0.08f) else UberWhite,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) UberBlue else UberDivider
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .background(
                                                    color = if (isSelected) UberBlue.copy(alpha = 0.14f) else UberSurface,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DirectionsCar,
                                                contentDescription = null,
                                                tint = if (isSelected) UberBlue else UberInk,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = vehicleLabel,
                                                color = UberInk,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            vehicle.vehicleNumber?.takeIf { it.isNotBlank() && it != vehicleLabel }?.let { number ->
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = number,
                                                    color = UberDarkGrey,
                                                    fontSize = 12.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = UberBlue,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }

        uiState.activeCompanyTrip?.let { activeTrip ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 92.dp, start = 16.dp)
                    .clickable {
                        navController.navigate(
                            Screen.CompanyTripDetail.createRoute(
                                trip = activeTrip,
                                tripId = uiState.activeTripId ?: activeTrip.id,
                                isActive = true
                            )
                        )
                    },
                shape = RoundedCornerShape(16.dp),
                color = UberInk,
                shadowElevation = 16.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(UberBlue, CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.width(170.dp)) {
                        Text(
                            text = "TRIP IN PROGRESS",
                            color = UberWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = activeTrip.title.ifBlank { "Company trip" },
                            color = UberWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun startLocationTracking(context: Context, vehicleId: String, tripId: String? = null) {
    val intent = Intent(context, LocationService::class.java)
    intent.action = LocationService.ACTION_START
    intent.putExtra(LocationService.EXTRA_VEHICLE_ID, vehicleId)
    tripId?.let { intent.putExtra(LocationService.EXTRA_TRIP_ID, it) }
    context.startService(intent)
}

private fun stopLocationTracking(context: Context) {
    val intent = Intent(context, LocationService::class.java)
    intent.action = LocationService.ACTION_STOP
    context.startService(intent)
}
