package com.workforce.mobile

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.GroupWork
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.GroupWork
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.workforce.mobile.ui.components.WorkforceBottomNavigationBar
import com.workforce.mobile.ui.components.WorkforceNavItem

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    object Jobs : BottomNavItem("jobs", "İşlerim", Icons.AutoMirrored.Filled.Assignment, Icons.AutoMirrored.Outlined.Assignment)
    object Pool : BottomNavItem("pool", "Havuz", Icons.Filled.GroupWork, Icons.Outlined.GroupWork)
    object Notifications : BottomNavItem("notifications", "Bildirimler", Icons.Filled.Notifications, Icons.Outlined.Notifications)
    object Profile : BottomNavItem("profile", "Profil", Icons.Filled.Person, Icons.Outlined.Person)

    fun toNavItem() = WorkforceNavItem(route, title, selectedIcon, unselectedIcon)
}

@Composable
fun MainScreen(
    onNavigateToJobDetail: (String) -> Unit,
    onLogout: () -> Unit = {},
) {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem.Jobs,
        BottomNavItem.Pool,
        BottomNavItem.Notifications,
        BottomNavItem.Profile,
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            WorkforceBottomNavigationBar(
                items = items.map { it.toNavItem() },
                currentRoute = currentRoute,
                onItemSelected = { item ->
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Jobs.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(BottomNavItem.Jobs.route) {
                JobsScreen(onNavigateToJobDetail = onNavigateToJobDetail)
            }
            composable(BottomNavItem.Pool.route) {
                PoolScreen()
            }
            composable(BottomNavItem.Notifications.route) {
                NotificationsScreen(onNavigateToJobDetail = onNavigateToJobDetail)
            }
            composable(BottomNavItem.Profile.route) {
                ProfileScreen(onLogout = onLogout)
            }
        }
    }
}
