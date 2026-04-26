package com.example.myapplication.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.ui.components.ModernBottomNav
import com.example.myapplication.ui.screens.*
import com.example.myapplication.viewmodel.MainViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomNav = currentRoute in listOf("map", "rare_diseases", "chat", "admin_dashboard", "profile")

    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                ModernBottomNav(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo("map") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController, 
            startDestination = "login",
            modifier = Modifier.padding(if (showBottomNav) innerPadding else PaddingValues(0.dp))
        ) {
            composable("login") {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = { 
                        navController.navigate("map") {
                            popUpTo("login") { inclusive = true }
                        } 
                    }
                )
            }
            composable("map") {
                MapScreen(
                    viewModel = viewModel,
                    onReportIssue = { lat, lng -> 
                        navController.navigate("report_issue?lat=$lat&lng=$lng")
                    },
                    onViewIssueDetails = { issueId ->
                        navController.navigate("issue_detail/$issueId")
                    }
                )
            }
            composable("rare_diseases") {
                RareDiseasesScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onReportRareDisease = { navController.navigate("report_issue") }
                )
            }
            composable("chat") {
                ChatScreen(viewModel = viewModel)
            }
            composable(
                route = "issue_detail/{issueId}",
                arguments = listOf(navArgument("issueId") { type = NavType.StringType })
            ) { backStackEntry ->
                val issueId = backStackEntry.arguments?.getString("issueId") ?: ""
                IssueDetailScreen(
                    viewModel = viewModel,
                    issueId = issueId,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "report_issue?lat={lat}&lng={lng}",
                arguments = listOf(
                    navArgument("lat") { type = NavType.StringType; defaultValue = "0.0" },
                    navArgument("lng") { type = NavType.StringType; defaultValue = "0.0" }
                )
            ) { backStackEntry ->
                val lat = backStackEntry.arguments?.getString("lat")?.toDoubleOrNull() ?: 0.0
                val lng = backStackEntry.arguments?.getString("lng")?.toDoubleOrNull() ?: 0.0
                
                ReportIssueScreen(
                    viewModel = viewModel,
                    initialLat = lat,
                    initialLng = lng,
                    onIssueReported = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("admin_dashboard") {
                AdminDashboardScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("profile") {
                ProfileScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
