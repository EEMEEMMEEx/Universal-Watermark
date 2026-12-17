package com.universalwatermark.ui.navigation

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.universalwatermark.R
import com.universalwatermark.ui.screen.batch.BatchWatermarkScreen
import com.universalwatermark.ui.screen.dashboard.DashboardScreen
import com.universalwatermark.ui.screen.history.WatermarkHistoryScreen
import com.universalwatermark.ui.screen.settings.ContentSettingsScreen
import com.universalwatermark.ui.screen.settings.SettingsScreen
import com.universalwatermark.ui.screen.settings.StyleSettingsScreen
import com.universalwatermark.ui.screen.settings.SystemSettingsScreen
import com.universalwatermark.ui.screen.settings.WorkflowSettingsScreen
import com.universalwatermark.ui.screen.verify.VerifyPhotoScreen

private data class TopLevelTab(
    val route: String,
    val navTarget: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelTabs = listOf(
    TopLevelTab("dashboard", "dashboard", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    TopLevelTab("batch", "batch", R.string.nav_batch, Icons.Filled.PhotoLibrary, Icons.Outlined.PhotoLibrary),
    TopLevelTab("verify?uri={uri}", "verify", R.string.nav_verify, Icons.Filled.VerifiedUser, Icons.Outlined.VerifiedUser),
    TopLevelTab("history", "history", R.string.nav_history, Icons.Filled.History, Icons.Outlined.History)
)

@Composable
fun WatermarkNavGraph(
    pendingVerifyUri: String? = null,
    onPendingVerifyConsumed: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentVerifyUri = backStackEntry?.arguments?.getString("uri")

    androidx.compose.runtime.LaunchedEffect(pendingVerifyUri) {
        if (!pendingVerifyUri.isNullOrBlank()) {
            val encoded = Uri.encode(pendingVerifyUri)
            navController.navigate("verify?uri=$encoded") {
                launchSingleTop = true
            }
            onPendingVerifyConsumed()
        }
    }

    val showBottomBar = when (currentRoute) {
        "dashboard", "batch", "history" -> true
        "verify?uri={uri}" -> currentVerifyUri.isNullOrBlank()
        else -> false
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    topLevelTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        val label = stringResource(tab.labelRes)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(tab.navTarget) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable("dashboard") {
                DashboardScreen(
                    onNavigateToSettings = { navController.navigate("settings") }
                )
            }
            composable("history") {
                WatermarkHistoryScreen(
                    onNavigateBack = null,
                    onNavigateToSettings = { navController.navigate("settings") },
                    onNavigateToBatch = {
                        navController.navigate("batch") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onVerifyPhoto = { uri ->
                        navController.navigate("verify?uri=${Uri.encode(uri)}")
                    }
                )
            }
            composable("batch") {
                BatchWatermarkScreen(
                    onNavigateBack = null,
                    onNavigateToSettings = { navController.navigate("settings") },
                    onNavigateToHistory = {
                        navController.navigate("history") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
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
            ) { backStack ->
                val encodedUri = backStack.arguments?.getString("uri")
                val decodedUri = encodedUri?.let { Uri.decode(it) }
                VerifyPhotoScreen(
                    initialUri = decodedUri,
                    onNavigateBack = if (!decodedUri.isNullOrBlank()) {
                        { navController.popBackStack() }
                    } else null,
                    onNavigateToSettings = if (decodedUri.isNullOrBlank()) {
                        { navController.navigate("settings") }
                    } else null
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
}
