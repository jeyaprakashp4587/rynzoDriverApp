package com.example.rynzodriver.ui.main

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.rynzodriver.ui.companyTrips.CompanyTripDetailScreen
import com.example.rynzodriver.ui.home.HomeScreen
import com.example.rynzodriver.ui.navigation.BottomBarScreen
import com.example.rynzodriver.ui.navigation.Screen
import com.example.rynzodriver.ui.profile.ProfileScreen
import com.example.rynzodriver.ui.theme.UberBlack
import com.example.rynzodriver.ui.theme.UberBlue
import com.example.rynzodriver.ui.theme.UberDarkGrey
import com.example.rynzodriver.ui.theme.UberDivider
import com.example.rynzodriver.ui.theme.UberGrey
import com.example.rynzodriver.ui.theme.UberWhite
import com.example.rynzodriver.ui.trips.RequestedTripDetailScreen
import com.example.rynzodriver.ui.trips.TripRequestsScreen

@Composable
fun MainContainerScreen() {
    val navController = rememberNavController()
    val screens = listOf(
        BottomBarScreen.Home,
        BottomBarScreen.Orders,
        BottomBarScreen.Profile
    )

    Scaffold(
        containerColor = UberGrey,
        bottomBar = {
            Column {
                HorizontalDivider(color = UberDivider, thickness = 1.dp)
                NavigationBar(
                    containerColor = UberWhite,
                    tonalElevation = 0.dp
                ) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    screens.forEach { screen ->
                        val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                        NavigationBarItem(
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                )
                            },
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            selected = isSelected,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = UberBlack,
                                selectedTextColor = UberBlack,
                                unselectedIconColor = UberDarkGrey,
                                unselectedTextColor = UberDarkGrey,
                                indicatorColor = UberBlue.copy(alpha = 0.12f)
                            ),
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomBarScreen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomBarScreen.Home.route) {
                HomeScreen(navController = navController)
            }
            composable(BottomBarScreen.Orders.route) {
                TripRequestsScreen(navController = navController)
            }
            composable(BottomBarScreen.Profile.route) {
                ProfileScreen()
            }
            composable(Screen.TripRequests.route) {
                TripRequestsScreen(navController = navController)
            }
            composable(
                route = Screen.TripDetail.route,
                arguments = listOf(navArgument("tripId") { type = NavType.StringType })
            ) { backStackEntry ->
                val tripId = backStackEntry.arguments?.getString("tripId") ?: return@composable

                RequestedTripDetailScreen(
                    tripId = tripId,
                    onDismiss = { navController.popBackStack() },
                    onApprove = { navController.popBackStack() },
                    onReject = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.CompanyTripDetail.route,
                arguments = listOf(
                    navArgument("routeId") { type = NavType.StringType },
                    navArgument("vehicleId") { type = NavType.StringType },
                    navArgument("driverId") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                    navArgument("title") { type = NavType.StringType },
                    navArgument("vehicleLabel") { type = NavType.StringType },
                    navArgument("stops") { type = NavType.StringType },
                    navArgument("tripId") {
                        type = NavType.StringType
                        defaultValue = "none"
                    },
                    navArgument("isActive") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { backStackEntry ->
                val routeId = backStackEntry.arguments?.getString("routeId") ?: return@composable
                val vehicleId = backStackEntry.arguments?.getString("vehicleId") ?: return@composable
                val driverId = backStackEntry.arguments?.getString("driverId")?.let { if (it == "none") "" else it } ?: ""
                val title = Uri.decode(backStackEntry.arguments?.getString("title") ?: "Company trip")
                val vehicleLabel = Uri.decode(backStackEntry.arguments?.getString("vehicleLabel") ?: "Vehicle")
                val stopsRaw = Uri.decode(backStackEntry.arguments?.getString("stops") ?: "")
                val stops = if (stopsRaw.isBlank()) emptyList() else stopsRaw.split("||").filter { it.isNotBlank() }
                val tripId = backStackEntry.arguments?.getString("tripId")?.takeUnless { it == "none" }
                val isActive = backStackEntry.arguments?.getBoolean("isActive") ?: false

                CompanyTripDetailScreen(
                    routeId = routeId,
                    vehicleId = vehicleId,
                    driverId = driverId,
                    title = title,
                    vehicleLabel = vehicleLabel,
                    stops = stops,
                    tripId = tripId,
                    isActiveTrip = isActive,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
