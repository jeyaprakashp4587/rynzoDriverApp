package com.example.rynzodriver.ui.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.rynzodriver.ui.navigation.Screen
import com.example.rynzodriver.ui.theme.UberBlack
import com.example.rynzodriver.ui.theme.UberDarkGrey
import com.example.rynzodriver.ui.theme.UberDivider
import com.example.rynzodriver.ui.theme.UberGrey
import com.example.rynzodriver.ui.theme.UberInk
import com.example.rynzodriver.ui.theme.UberSurface
import com.example.rynzodriver.ui.theme.UberWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripRequestsScreen(
    navController: NavController,
    viewModel: TripRequestsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = UberGrey,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Trip requests",
                            color = UberInk,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = UberWhite)
                )
                HorizontalDivider(color = UberDivider, thickness = 1.dp)
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(UberGrey)
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = UberBlack,
                        trackColor = UberSurface,
                        strokeWidth = 3.dp
                    )
                }

                uiState.error != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.error.orEmpty(),
                            color = UberInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.fetchTripRequests() },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UberBlack,
                                contentColor = UberWhite
                            )
                        ) {
                            Text("Retry", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                uiState.trips.isEmpty() -> {
                    Text(
                        text = "No trip requests available",
                        color = UberDarkGrey,
                        fontSize = 15.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text(
                                text = "Available trips",
                                color = UberDarkGrey,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }

                        items(uiState.trips, key = { it.id }) { trip ->
                            RequestedTripsCard(
                                trip = trip,
                                modifier = Modifier.fillMaxWidth(),
                                onViewClick = {
                                    navController.navigate(Screen.TripDetail.createRoute(trip.id))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
