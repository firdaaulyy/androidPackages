package com.example.simulasi.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Filled.Home)
    data object Peta : Screen("peta", "Peta", Icons.Filled.Map)
    data object Panduan : Screen("panduan", "Panduan", Icons.Filled.MenuBook)
    data object Darurat : Screen("darurat", "Darurat", Icons.Filled.NotificationsActive)

    companion object {
        val items = listOf(Home, Peta, Panduan, Darurat)
    }
}

object PanduanDetailRoute {
    const val ROUTE_PATTERN = "panduan_detail/{category}/{title}"

    fun createRoute(category: String, title: String): String {
        return "panduan_detail/${Uri.encode(category)}/${Uri.encode(title)}"
    }
}