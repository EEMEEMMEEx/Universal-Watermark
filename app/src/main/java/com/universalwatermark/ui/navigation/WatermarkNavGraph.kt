package com.universalwatermark.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.universalwatermark.ui.screen.batch.BatchWatermarkScreen
import com.universalwatermark.ui.screen.dashboard.DashboardScreen
import com.universalwatermark.ui.screen.history.WatermarkHistoryScreen
import com.universalwatermark.ui.screen.settings.SettingsScreen
import com.universalwatermark.ui.screen.settings.WorkflowSettingsScreen
import com.universalwatermark.ui.screen.settings.StyleSettingsScreen
import com.universalwatermark.ui.screen.settings.ContentSettingsScreen
import com.universalwatermark.ui.screen.settings.SystemSettingsScreen
import com.universalwatermark.ui.screen.verify.VerifyPhotoScreen

@Composable
fun WatermarkNavGraph() {
    val navController = rememberNavController()
    
    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") {
            DashboardScreen(
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToHistory = { navController.navigate("history") },
                onNavigateToBatch = { navController.navigate("batch") },
                onNavigateToVerify = { navController.navigate("verify") }
            )
        }
        composable("history") {
            WatermarkHistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onVerifyPhoto = { uri ->
                    navController.navigate("verify?uri=${Uri.encode(uri)}")
                }
            )
        }
        composable("batch") {
            BatchWatermarkScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHistory = {
                    navController.navigate("history") {
                        popUpTo("dashboard")
                    }
                }
            )
        }
        composable(
            route = "verify?uri={uri}",
            arguments = listOf(
                navArgument("uri") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val encodedUri = backStackEntry.arguments?.getString("uri")
            VerifyPhotoScreen(
                initialUri = encodedUri?.let { Uri.decode(it) },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToWorkflow = { navController.navigate("settings_workflow") },
                onNavigateToStyle = { navController.navigate("settings_style") },
                onNavigateToContent = { navController.navigate("settings_content") },
                onNavigateToSystem = { navController.navigate("settings_system") }
            )
        }
        composable("settings_workflow") {
            WorkflowSettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("settings_style") {
            StyleSettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("settings_content") {
            ContentSettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("settings_system") {
            SystemSettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
