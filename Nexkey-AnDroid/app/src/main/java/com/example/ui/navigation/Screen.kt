package com.example.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddPc : Screen("add_pc")
    object Settings : Screen("settings")
    object Security : Screen("security")
    object Simulator : Screen("simulator")
}
