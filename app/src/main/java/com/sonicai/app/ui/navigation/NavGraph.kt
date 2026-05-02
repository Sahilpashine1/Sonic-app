package com.sonicai.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sonicai.app.ui.screens.*
import com.sonicai.app.ui.theme.*

/** Route constants for type-safe navigation */
object Routes {
    const val DASHBOARD = "dashboard"
    const val BLUETOOTH = "bluetooth"
    const val PLAYER = "player"
    const val EQUALIZER = "equalizer"
    const val SETTINGS = "settings"
}

/** Nav bar item data class */
data class NavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val navItems = listOf(
    NavItem(Routes.DASHBOARD, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavItem(Routes.BLUETOOTH, "Bluetooth", Icons.Filled.Bluetooth, Icons.Outlined.Bluetooth),
    NavItem(Routes.PLAYER, "Player", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle),
    NavItem(Routes.EQUALIZER, "EQ", Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq)
)

/**
 * SonicAINavGraph — main navigation graph for the app.
 * Wraps all screens inside a Scaffold with a custom glassmorphism bottom navigation bar.
 */
@Composable
fun SonicAINavGraph() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            SonicAIBottomBar(navController = navController)
        },
        containerColor = BackgroundDeep
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 10 }
            },
            exitTransition = {
                fadeOut(tween(180))
            },
            popEnterTransition = {
                fadeIn(tween(220))
            },
            popExitTransition = {
                fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 10 }
            }
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    onNavigateToBluetooth = { navController.navigate(Routes.BLUETOOTH) },
                    onNavigateToPlayer = { navController.navigate(Routes.PLAYER) },
                    onNavigateToEqualizer = { navController.navigate(Routes.EQUALIZER) },
                    onNavigateToSettings = { navController.navigate(Routes.SETTINGS) }
                )
            }
            composable(Routes.BLUETOOTH) {
                BluetoothScreen()
            }
            composable(Routes.PLAYER) {
                PlayerScreen()
            }
            composable(Routes.EQUALIZER) {
                EqualizerScreen()
            }
            composable(Routes.SETTINGS) {
                SettingsScreen()
            }
        }
    }
}

/**
 * Premium glassmorphism bottom navigation bar.
 * Shows only the 4 main tabs; Settings is accessed from Dashboard.
 */
@Composable
private fun SonicAIBottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Hide bottom bar on settings screen
    val showBottomBar = currentDestination?.route != Routes.SETTINGS

    if (!showBottomBar) return

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        BackgroundSurface.copy(alpha = 0.95f),
                        BackgroundCard.copy(alpha = 0.95f)
                    )
                )
            )
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            contentColor = TextSecondary,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            navItems.forEach { item ->
                val isSelected = currentDestination?.hierarchy?.any { it.route == item.route } == true

                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    selected = isSelected,
                    onClick = {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NeonCyan,
                        selectedTextColor = NeonCyan,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextTertiary,
                        indicatorColor = NeonCyan.copy(alpha = 0.12f)
                    )
                )
            }
        }
    }
}
