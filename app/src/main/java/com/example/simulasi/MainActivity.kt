package com.example.simulasi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.simulasi.navigation.PanduanDetailRoute
import com.example.simulasi.navigation.Screen
import com.example.simulasi.ui.darurat.DaruratScreen
import com.example.simulasi.ui.home.HomeScreen
import com.example.simulasi.ui.panduan.PanduanDetailScreen
import com.example.simulasi.ui.panduan.PanduanScreen
import com.example.simulasi.ui.peta.PetaScreen
import com.example.simulasi.ui.theme.SimulasiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SimulasiTheme {
                DesaSigapApp()
            }
        }
    }
}

@Composable
fun DesaSigapApp() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { DesaSigapBottomBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Peta.route) { PetaScreen() }
            composable(Screen.Panduan.route) { PanduanScreen(navController) }
            composable(Screen.Darurat.route) { DaruratScreen() }

            composable(
                route = PanduanDetailRoute.ROUTE_PATTERN,
                arguments = listOf(
                    navArgument("category") { type = NavType.StringType },
                    navArgument("title") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val category = android.net.Uri.decode(backStackEntry.arguments?.getString("category") ?: "")
                val title = android.net.Uri.decode(backStackEntry.arguments?.getString("title") ?: "")
                PanduanDetailScreen(navController = navController, category = category, title = title)
            }
        }
    }
}

@Composable
fun DesaSigapBottomBar(navController: androidx.navigation.NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        Screen.items.forEach { screen ->
            val currentRoute = currentDestination?.route
            val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true ||
                    (screen == Screen.Panduan && currentRoute == PanduanDetailRoute.ROUTE_PATTERN)
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(imageVector = screen.icon, contentDescription = screen.label) },
                label = { Text(screen.label) }
            )
        }
    }
}