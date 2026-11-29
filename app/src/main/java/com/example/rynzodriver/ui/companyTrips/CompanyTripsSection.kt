package com.example.rynzodriver.ui.companyTrips

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rynzodriver.data.dto.company.CompanyTripDto
import com.example.rynzodriver.ui.theme.UberBlack
import com.example.rynzodriver.ui.theme.UberBlue
import com.example.rynzodriver.ui.theme.UberDarkGrey
import com.example.rynzodriver.ui.theme.UberDivider
import com.example.rynzodriver.ui.theme.UberInk
import com.example.rynzodriver.ui.theme.UberSurface
import com.example.rynzodriver.ui.theme.UberWhite

data class CompanyTripUiModel(
    val id: String,
    val routeId: String,
    val vehicleId: String,
    val driverId: String,
    val title: String,
    val vehicleLabel: String,
    val stops: List<String>
)

fun CompanyTripDto.toUiModel(): CompanyTripUiModel {
    val vehicleNumber = vehicle?.vehicleNumber?.trim().orEmpty()
    val vehicleModel = vehicle?.vehicleModel?.trim().orEmpty()

    val vehicleDisplay = listOfNotNull(
        vehicleNumber.ifBlank { null },
        vehicleModel.ifBlank { null }
    ).joinToString(" • ")
        .ifBlank { "Vehicle ${vehicleId?.take(6) ?: "assigned"}" }

    val routeTitle = listOf(
        routeName,
        title,
        name,
        tripType,
        type
    ).firstOrNull { !it.isNullOrBlank() }
        ?: if (isDailyTrip == true) "Daily route" else "Company trip"

    val routeStops = stops.mapNotNull { stop ->
        stop.locationName?.trim()?.takeIf { it.isNotBlank() }
    }.ifEmpty {
        listOfNotNull(
            pickupLocation?.locationName?.trim()?.takeIf { it.isNotBlank() }
                ?: pickupLocation?.name?.trim()?.takeIf { it.isNotBlank() },
            dropoffLocation?.locationName?.trim()?.takeIf { it.isNotBlank() }
                ?: dropoffLocation?.name?.trim()?.takeIf { it.isNotBlank() }
        )
    }.ifEmpty {
        listOf("Stops not available")
    }

    return CompanyTripUiModel(
        id = id,
        routeId = routeId ?: id,
        vehicleId = vehicleId ?: vehicle?.id ?: "",
        driverId = driverId ?: "",
        title = routeTitle,
        vehicleLabel = vehicleDisplay,
        stops = routeStops
    )
}

@Composable
fun CompanyTripsSection(
    trips: List<CompanyTripUiModel>,
    isLoading: Boolean = false,
    error: String? = null,
    modifier: Modifier = Modifier,
    onViewClick: (CompanyTripUiModel) -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Company trips",
                color = UberInk,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            if (!isLoading && trips.isNotEmpty()) {
                Surface(
                    color = UberBlue.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${trips.size}",
                        color = UberBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = UberBlack,
                        trackColor = UberSurface,
                        strokeWidth = 3.dp
                    )
                }
            }

            !error.isNullOrBlank() -> {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = UberWhite,
                    border = BorderStroke(1.dp, UberDivider)
                ) {
                    Text(
                        text = error,
                        color = UberDarkGrey,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            trips.isEmpty() -> {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = UberWhite,
                    border = BorderStroke(1.dp, UberDivider)
                ) {
                    Text(
                        text = "No company trips available",
                        color = UberDarkGrey,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }

            else -> {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    items(trips, key = { it.id }) { trip ->
                        CompanyTripCard(
                            trip = trip,
                            onViewClick = { onViewClick(trip) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompanyTripCard(
    trip: CompanyTripUiModel,
    onViewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(300.dp)
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        color = UberWhite,
        border = BorderStroke(1.dp, UberDivider),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "COMPANY ROUTE",
                color = UberBlue,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = trip.title,
                color = UberInk,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UberSurface, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = "Vehicle",
                    tint = UberInk,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = trip.vehicleLabel,
                    color = UberInk,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(14.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                trip.stops.forEachIndexed { index, stop ->
                    CompanyStopRow(
                        stopName = stop,
                        stopNumber = index + 1,
                        isLast = index == trip.stops.lastIndex
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = UberDivider, thickness = 1.dp)
            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onViewClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UberBlack,
                    contentColor = UberWhite
                )
            ) {
                Text(
                    text = "View trip",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun CompanyStopRow(
    stopName: String,
    stopNumber: Int,
    isLast: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .width(20.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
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

        Spacer(Modifier.width(10.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 14.dp)
        ) {
            Text(
                text = when {
                    stopNumber == 1 -> "PICKUP"
                    isLast -> "FINAL STOP"
                    else -> "STOP $stopNumber"
                },
                color = UberDarkGrey,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stopName,
                color = UberInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
