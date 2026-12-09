package com.qingcheng.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/** The three primary destinations reachable from the bottom navigation bar. */
enum class AppDestination(val label: String, val icon: ImageVector) {
    TODAY("今日", Icons.Filled.Home),
    TRENDS("趋势", Icons.Filled.ShowChart),
    DIET("饮食", Icons.Filled.RestaurantMenu),
    SETTINGS("设置", Icons.Filled.Settings),
}
