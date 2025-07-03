package com.example.class_companion.navigation

sealed class BottomNavScreen(val route: String, val label: String, val icon: Int) {
    object Home : BottomNavScreen("home", "Home", android.R.drawable.ic_menu_view)
    object Schedule : BottomNavScreen("schedule", "Schedule", android.R.drawable.ic_menu_today)
    object Assignments : BottomNavScreen("assignments", "Assignments", android.R.drawable.ic_menu_agenda)

    companion object {
        val all = listOf(Home, Schedule, Assignments)
    }
}
